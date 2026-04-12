import { useEffect, useState } from 'react';
import { getLatestLearnerRecommendations } from '../../../shared/api/analytics';
import { useAuth } from '../../../shared/auth/useAuth';
import { EmptyState } from '../../../shared/components/EmptyState';
import { ErrorState } from '../../../shared/components/ErrorState';
import { LoadingBlock } from '../../../shared/components/LoadingBlock';

export function StudentRecommendationsPage() {
  const { session } = useAuth();
  const [recommendations, setRecommendations] = useState<Awaited<ReturnType<typeof getLatestLearnerRecommendations>> | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    if (!session) {
      return;
    }

    let active = true;

    async function loadRecommendations() {
      try {
        setIsLoading(true);
        setErrorMessage(null);
        const data = await getLatestLearnerRecommendations(session.userId);

        if (active) {
          setRecommendations(data);
        }
      } catch (error) {
        if (active) {
          setErrorMessage(error instanceof Error ? error.message : 'Unable to load recommendations.');
        }
      } finally {
        if (active) {
          setIsLoading(false);
        }
      }
    }

    void loadRecommendations();

    return () => {
      active = false;
    };
  }, [session]);

  if (isLoading) {
    return <LoadingBlock label="Loading recommendations" lines={3} />;
  }

  if (errorMessage) {
    return <ErrorState title="Unable to load recommendations" description={errorMessage} />;
  }

  if (!recommendations || recommendations.recommendations.length === 0) {
    return (
      <EmptyState
        title="No recommendations yet"
        description="Complete and submit an exam first so the learner analytics engine can generate targeted practice suggestions."
      />
    );
  }

  return (
    <section className="workspace-stack">
      <div>
        <p className="eyebrow">Recommended practice</p>
        <h2 className="section-title">Targeted follow-up questions</h2>
        <p className="section-copy">
          These recommendations come from your latest learner analytics snapshot and point back to concrete question IDs in the bank.
        </p>
      </div>

      <div className="panel-grid">
        {recommendations.recommendations.map((item) => (
          <article key={`${item.knowledgeId}-${item.strategyVersion}`} className="panel-card">
            <h3 className="panel-title">Knowledge #{item.knowledgeId}</h3>
            <p className="section-copy">{item.reasonText}</p>
            <div className="pill-group">
              <span className="pill">{item.strategyCode}</span>
              <span className="pill">{item.difficultyPolicy}</span>
            </div>
            <p className="section-copy">Question IDs: {item.questionIds.join(', ') || 'N/A'}</p>
          </article>
        ))}
      </div>
    </section>
  );
}
