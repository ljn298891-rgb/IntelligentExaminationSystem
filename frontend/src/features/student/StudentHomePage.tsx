import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getStudentDashboardSummary, type StudentDashboardSummaryResponse } from '../../shared/api/student';
import { useAuth } from '../../shared/auth/useAuth';
import { ErrorState } from '../../shared/components/ErrorState';
import { LoadingBlock } from '../../shared/components/LoadingBlock';
import { StatCard } from '../../shared/components/StatCard';

export function StudentHomePage() {
  const { session } = useAuth();
  const [summary, setSummary] = useState<StudentDashboardSummaryResponse | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    if (!session) {
      return;
    }

    let active = true;

    async function loadSummary() {
      try {
        setIsLoading(true);
        setErrorMessage(null);
        const nextSummary = await getStudentDashboardSummary(session.userId);

        if (active) {
          setSummary(nextSummary);
        }
      } catch (error) {
        if (active) {
          setErrorMessage(error instanceof Error ? error.message : 'Unable to load student dashboard.');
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
  }, [session]);

  if (isLoading) {
    return <LoadingBlock label="Loading student dashboard" lines={4} />;
  }

  if (errorMessage) {
    return (
      <ErrorState
        title="Unable to load the student dashboard"
        description={errorMessage}
      />
    );
  }

  if (!summary) {
    return null;
  }

  return (
    <div className="workspace-stack">
      <section className="hero-banner">
        <div>
          <p className="eyebrow">Learning overview</p>
          <h2 className="section-title">Stay ready for your next exam session</h2>
          <p className="section-copy">
            Track available exams, watch your latest results, and continue into the next attempt when you are ready.
          </p>
        </div>
        <div className="hero-banner__actions">
          <Link className="primary-link" to="/student/exams">
            View available exams
          </Link>
        </div>
      </section>

      <section className="stats-grid">
        <StatCard label="Available exams" value={summary.availableExamCount} />
        <StatCard label="Latest score" value={summary.latestResult?.latestScore ?? 'N/A'} tone="positive" />
        <StatCard label="Overall mastery" value={summary.latestResult?.overallMastery ?? 'N/A'} />
        <StatCard label="Recommendations" value={summary.latestRecommendation?.recommendationCount ?? 0} tone="warning" />
      </section>
    </div>
  );
}
