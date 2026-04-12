import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { getExamDetail, startExamSession } from '../../../shared/api/exams';
import { useAuth } from '../../../shared/auth/useAuth';
import { ErrorState } from '../../../shared/components/ErrorState';
import { LoadingBlock } from '../../../shared/components/LoadingBlock';
import { StatCard } from '../../../shared/components/StatCard';

export function ExamStartPage() {
  const navigate = useNavigate();
  const { examId } = useParams();
  const { session } = useAuth();
  const [detail, setDetail] = useState<Awaited<ReturnType<typeof getExamDetail>> | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [isStarting, setIsStarting] = useState(false);

  useEffect(() => {
    if (!examId) {
      return;
    }

    let active = true;

    async function loadDetail() {
      try {
        setIsLoading(true);
        setErrorMessage(null);
        const nextDetail = await getExamDetail(Number(examId));

        if (active) {
          setDetail(nextDetail);
        }
      } catch (error) {
        if (active) {
          setErrorMessage(error instanceof Error ? error.message : 'Unable to load exam detail.');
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
  }, [examId]);

  async function handleStart() {
    if (!session || !examId) {
      return;
    }

    try {
      setIsStarting(true);
      const response = await startExamSession({
        examId: Number(examId),
        studentId: session.userId
      });
      navigate(`/student/sessions/${response.sessionId}`);
    } catch (error) {
      setErrorMessage(error instanceof Error ? error.message : 'Unable to start exam.');
    } finally {
      setIsStarting(false);
    }
  }

  if (isLoading) {
    return <LoadingBlock label="Loading exam overview" lines={3} />;
  }

  if (errorMessage) {
    return <ErrorState title="Unable to prepare the exam" description={errorMessage} />;
  }

  if (!detail) {
    return null;
  }

  return (
    <section className="workspace-stack">
      <div>
        <p className="eyebrow">Start exam</p>
        <h2 className="section-title">{detail.title}</h2>
        <p className="section-copy">
          Review the exam basics below, then launch your session when you are ready.
        </p>
      </div>
      <section className="stats-grid">
        <StatCard label="Duration" value={`${detail.durationMinutes ?? 'N/A'} min`} />
        <StatCard label="Questions" value={detail.questionCount ?? 'N/A'} />
        <StatCard label="Generated paper" value={detail.generatedPaperId ?? 'N/A'} tone="warning" />
      </section>
      <button type="button" className="primary-button" disabled={isStarting} onClick={handleStart}>
        {isStarting ? 'Starting...' : 'Start exam session'}
      </button>
    </section>
  );
}
