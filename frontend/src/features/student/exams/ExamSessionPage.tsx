import { useEffect, useMemo, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import {
  getExamSessionDetail,
  saveExamAnswer,
  submitExam,
  type ExamSessionDetailResponse
} from '../../../shared/api/exams';
import { ErrorState } from '../../../shared/components/ErrorState';
import { LoadingBlock } from '../../../shared/components/LoadingBlock';
import { StatCard } from '../../../shared/components/StatCard';
import { storeExamResult } from './ExamResultPage';

type DraftAnswers = Record<number, string>;
type SaveState = Record<number, 'idle' | 'saving' | 'saved' | 'error'>;

function formatRemainingTime(totalSeconds: number) {
  const safeSeconds = Math.max(totalSeconds, 0);
  const minutes = Math.floor(safeSeconds / 60);
  const seconds = safeSeconds % 60;
  return `${minutes}:${seconds.toString().padStart(2, '0')}`;
}

export function ExamSessionPage() {
  const navigate = useNavigate();
  const { sessionId } = useParams();
  const [detail, setDetail] = useState<ExamSessionDetailResponse | null>(null);
  const [draftAnswers, setDraftAnswers] = useState<DraftAnswers>({});
  const [saveStates, setSaveStates] = useState<SaveState>({});
  const [remainingSeconds, setRemainingSeconds] = useState<number>(0);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
    if (!sessionId) {
      return;
    }

    let active = true;

    async function loadDetail() {
      try {
        setIsLoading(true);
        setErrorMessage(null);
        const nextDetail = await getExamSessionDetail(Number(sessionId));

        if (!active) {
          return;
        }

        setDetail(nextDetail);
        setRemainingSeconds(nextDetail.remainingSeconds);
        setDraftAnswers(
          Object.fromEntries(
            nextDetail.questions.map((question) => [question.questionId, question.savedAnswer ?? ''])
          )
        );
      } catch (error) {
        if (active) {
          setErrorMessage(error instanceof Error ? error.message : 'Unable to load exam session.');
        }
      } finally {
        if (active) {
          setIsLoading(false);
        }
      }
    }

    void loadDetail();

    return () => {
      active = false;
    };
  }, [sessionId]);

  useEffect(() => {
    if (remainingSeconds <= 0) {
      return;
    }

    const timer = window.setInterval(() => {
      setRemainingSeconds((current) => Math.max(current - 1, 0));
    }, 1000);

    return () => {
      window.clearInterval(timer);
    };
  }, [remainingSeconds]);

  const answeredCount = useMemo(
    () => Object.values(draftAnswers).filter((value) => value.trim().length > 0).length,
    [draftAnswers]
  );

  async function handleSave(questionId: number) {
    if (!sessionId) {
      return;
    }

    setSaveStates((current) => ({ ...current, [questionId]: 'saving' }));
    setErrorMessage(null);

    try {
      await saveExamAnswer(Number(sessionId), {
        questionId,
        answerContent: draftAnswers[questionId] ?? ''
      });
      setSaveStates((current) => ({ ...current, [questionId]: 'saved' }));
    } catch (error) {
      setSaveStates((current) => ({ ...current, [questionId]: 'error' }));
      setErrorMessage(error instanceof Error ? error.message : 'Unable to save answer.');
    }
  }

  async function handleSubmit() {
    if (!sessionId) {
      return;
    }

    try {
      setIsSubmitting(true);
      setErrorMessage(null);
      const submission = await submitExam(Number(sessionId));
      storeExamResult(submission);
      navigate(`/student/results/${submission.sessionId}`, {
        state: { submission }
      });
    } catch (error) {
      setErrorMessage(error instanceof Error ? error.message : 'Unable to submit exam.');
    } finally {
      setIsSubmitting(false);
    }
  }

  if (isLoading) {
    return <LoadingBlock label="Loading exam session" lines={5} />;
  }

  if (errorMessage && !detail) {
    return <ErrorState title="Unable to load exam session" description={errorMessage} />;
  }

  if (!detail) {
    return null;
  }

  return (
    <section className="workspace-stack">
      <div>
        <p className="eyebrow">Exam in progress</p>
        <h2 className="section-title">{detail.examTitle}</h2>
        <p className="section-copy">
          Work through each question, save your answer, and submit when you are ready.
        </p>
      </div>

      <section className="stats-grid">
        <StatCard label="Time left" value={formatRemainingTime(remainingSeconds)} tone="warning" />
        <StatCard label="Answered" value={`${answeredCount}/${detail.questionCount}`} />
        <StatCard label="Status" value={detail.status} />
      </section>

      {errorMessage ? (
        <ErrorState title="Action needed" description={errorMessage} />
      ) : null}

      <div className="workspace-stack">
        {detail.questions.map((question) => (
          <article key={question.questionId} className="panel-card">
            <div className="question-header">
              <div>
                <p className="eyebrow">Question {question.displayOrder}</p>
                <h3 className="panel-title">{question.stem}</h3>
              </div>
              <div className="question-meta">
                <span>{question.type}</span>
                <span>{question.difficulty ?? 'N/A'}</span>
                <span>{question.score} pts</span>
              </div>
            </div>

            <div className="option-list">
              {question.options.map((option) => (
                <label key={option.optionLabel} className="option-card">
                  <input
                    type="radio"
                    name={`question-${question.questionId}`}
                    checked={(draftAnswers[question.questionId] ?? '') === option.optionLabel}
                    onChange={() =>
                      setDraftAnswers((current) => ({
                        ...current,
                        [question.questionId]: option.optionLabel
                      }))
                    }
                  />
                  <span>
                    <strong>{option.optionLabel}.</strong> {option.optionContent}
                  </span>
                </label>
              ))}
            </div>

            <div className="question-actions">
              <button
                type="button"
                className="secondary-button"
                onClick={() => handleSave(question.questionId)}
                disabled={saveStates[question.questionId] === 'saving' || detail.submitLocked}
              >
                {saveStates[question.questionId] === 'saving' ? 'Saving...' : 'Save answer'}
              </button>
              <span className="save-indicator">
                {saveStates[question.questionId] === 'saved' ? 'Saved' : null}
                {saveStates[question.questionId] === 'error' ? 'Save failed' : null}
              </span>
            </div>
          </article>
        ))}
      </div>

      <button
        type="button"
        className="primary-button"
        onClick={handleSubmit}
        disabled={isSubmitting || detail.submitLocked}
      >
        {isSubmitting ? 'Submitting...' : 'Submit exam'}
      </button>
    </section>
  );
}
