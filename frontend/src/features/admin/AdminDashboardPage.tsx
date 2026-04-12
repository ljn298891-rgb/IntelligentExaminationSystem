import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getAdminDashboardSummary, type AdminDashboardSummaryResponse } from '../../shared/api/admin';
import { ErrorState } from '../../shared/components/ErrorState';
import { LoadingBlock } from '../../shared/components/LoadingBlock';
import { StatCard } from '../../shared/components/StatCard';

export function AdminDashboardPage() {
  const [summary, setSummary] = useState<AdminDashboardSummaryResponse | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    let active = true;

    async function loadSummary() {
      try {
        setIsLoading(true);
        setErrorMessage(null);
        const nextSummary = await getAdminDashboardSummary();

        if (active) {
          setSummary(nextSummary);
        }
      } catch (error) {
        if (active) {
          setErrorMessage(error instanceof Error ? error.message : 'Unable to load dashboard.');
        }
      } finally {
        if (active) {
          setIsLoading(false);
        }
      }
    }

    void loadSummary();

    return () => {
      active = false;
    };
  }, []);

  if (isLoading) {
    return <LoadingBlock label="Loading admin dashboard" lines={4} />;
  }

  if (errorMessage) {
    return (
      <ErrorState
        title="Unable to load the admin dashboard"
        description={errorMessage}
        retryLabel="Retry"
        onRetry={() => window.location.reload()}
      />
    );
  }

  if (!summary) {
    return null;
  }

  return (
    <div className="workspace-stack">
      <section className="hero-banner hero-banner--admin">
        <div>
          <p className="eyebrow">Operations overview</p>
          <h2 className="section-title">Build, assemble, and publish with one workspace</h2>
          <p className="section-copy">
            This admin console is designed around the current backend flow: configure content,
            prepare templates, generate papers, and move into exam operations.
          </p>
        </div>
        <div className="hero-banner__actions">
          <Link className="primary-link" to="/admin/questions">
            Create question
          </Link>
          <Link className="secondary-link" to="/admin/paper-generation">
            Generate paper
          </Link>
        </div>
      </section>

      <section className="stats-grid">
        <StatCard label="Knowledge points" value={summary.knowledgePointCount} />
        <StatCard label="Questions" value={summary.questionCount} tone="positive" />
        <StatCard label="Templates" value={summary.templateCount} />
        <StatCard label="Generated papers" value={summary.generatedPaperCount} tone="warning" />
        <StatCard label="Published exams" value={summary.examCount} />
      </section>

      <section className="panel-grid">
        <article className="panel-card">
          <p className="eyebrow">Latest learner signal</p>
          <h3 className="panel-title">Most recent analytics snapshot</h3>
          {summary.latestLearnerProfile ? (
            <dl className="metric-list">
              <div>
                <dt>Student</dt>
                <dd>{summary.latestLearnerProfile.studentId ?? 'N/A'}</dd>
              </div>
              <div>
                <dt>Latest score</dt>
                <dd>{summary.latestLearnerProfile.latestScore ?? 'N/A'}</dd>
              </div>
              <div>
                <dt>Overall mastery</dt>
                <dd>{summary.latestLearnerProfile.overallMastery ?? 'N/A'}</dd>
              </div>
              <div>
                <dt>Weak knowledge points</dt>
                <dd>{summary.latestLearnerProfile.weakKnowledgeCount ?? 'N/A'}</dd>
              </div>
            </dl>
          ) : (
            <p className="section-copy">
              Learner analytics will appear here after students submit exams and Phase 4 analysis runs.
            </p>
          )}
        </article>

        <article className="panel-card">
          <p className="eyebrow">Workflow map</p>
          <h3 className="panel-title">Admin operating rhythm</h3>
          <ol className="workflow-list">
            <li>Configure knowledge points for the course structure.</li>
            <li>Create questions with calibrated difficulty and linked knowledge IDs.</li>
            <li>Build paper templates that define score distribution rules.</li>
            <li>Generate candidate papers and move on to publishing flows.</li>
          </ol>
        </article>
      </section>
    </div>
  );
}
