import { useMemo } from 'react';
import { useLocation, useNavigate, useParams } from 'react-router-dom';
import type { SubmitExamResponse } from '../../../shared/api/exams';
import { EmptyState } from '../../../shared/components/EmptyState';
import { StatCard } from '../../../shared/components/StatCard';

const RESULT_STORAGE_PREFIX = 'ies.exam-result.';

type ResultLocationState = {
  submission?: SubmitExamResponse;
};

function readStoredResult(sessionId: string | undefined) {
  if (!sessionId || typeof window === 'undefined') {
    return null;
  }

  const raw = window.sessionStorage.getItem(`${RESULT_STORAGE_PREFIX}${sessionId}`);
  if (!raw) {
    return null;
  }

  try {
    return JSON.parse(raw) as SubmitExamResponse;
  } catch {
    return null;
  }
}

export function storeExamResult(submission: SubmitExamResponse) {
  if (typeof window === 'undefined') {
    return;
  }

  window.sessionStorage.setItem(
    `${RESULT_STORAGE_PREFIX}${submission.sessionId}`,
    JSON.stringify(submission)
  );
}

export function ExamResultPage() {
  const { state } = useLocation() as { state?: ResultLocationState };
  const navigate = useNavigate();
  const { sessionId } = useParams();

  const submission = useMemo(
    () => state?.submission ?? readStoredResult(sessionId),
    [sessionId, state]
  );

  if (!submission) {
    return (
      <EmptyState
        title="No submission result loaded"
        description="Complete an exam submission first, or return to the exam list to launch a new session."
        actionLabel="Back to exams"
        onAction={() => navigate('/student/exams')}
      />
    );
  }

  return (
    <section className="workspace-stack">
      <div>
        <p className="eyebrow">Submission complete</p>
        <h2 className="section-title">Your exam result is ready</h2>
        <p className="section-copy">
          This summary reflects the current backend scoring flow and links your submission to the latest analytics snapshot.
        </p>
      </div>

      <section className="stats-grid">
        <StatCard label="Total score" value={submission.totalScore} tone="positive" />
        <StatCard label="Objective score" value={submission.objectiveScore} />
        <StatCard label="Subjective score" value={submission.subjectiveScore} />
        <StatCard label="Analytics snapshot" value={submission.analysisSnapshotId ?? 'Pending'} tone="warning" />
      </section>

      <article className="panel-card">
        <h3 className="panel-title">Submission details</h3>
        <dl className="metric-list">
          <div>
            <dt>Session ID</dt>
            <dd>{submission.sessionId}</dd>
          </div>
          <div>
            <dt>Exam ID</dt>
            <dd>{submission.examId}</dd>
          </div>
          <div>
            <dt>Status</dt>
            <dd>{submission.status}</dd>
          </div>
          <div>
            <dt>Submitted at</dt>
            <dd>{submission.submittedAt}</dd>
          </div>
        </dl>
      </article>
    </section>
  );
}
