import { useEffect, useState } from 'react';
import { getAnalysisSnapshots, getLearnerMastery, getLearnerProfile } from '../../../shared/api/analytics';
import { useAuth } from '../../../shared/auth/useAuth';
import { ErrorState } from '../../../shared/components/ErrorState';
import { LoadingBlock } from '../../../shared/components/LoadingBlock';
import { StatCard } from '../../../shared/components/StatCard';

export function StudentProfilePage() {
  const { session } = useAuth();
  const [profile, setProfile] = useState<Awaited<ReturnType<typeof getLearnerProfile>> | null>(null);
  const [mastery, setMastery] = useState<Awaited<ReturnType<typeof getLearnerMastery>>>([]);
  const [snapshots, setSnapshots] = useState<Awaited<ReturnType<typeof getAnalysisSnapshots>>>([]);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    if (!session) {
      return;
    }

    let active = true;

    async function loadProfile() {
      try {
        setIsLoading(true);
        setErrorMessage(null);
        const [profileData, masteryData, snapshotData] = await Promise.all([
          getLearnerProfile(session.userId),
          getLearnerMastery(session.userId),
          getAnalysisSnapshots(session.userId)
        ]);

        if (!active) {
          return;
        }

        setProfile(profileData);
        setMastery(masteryData);
        setSnapshots(snapshotData);
      } catch (error) {
        if (active) {
          setErrorMessage(error instanceof Error ? error.message : 'Unable to load learner profile.');
        }
      } finally {
        if (active) {
          setIsLoading(false);
        }
      }
    }

    void loadProfile();

    return () => {
      active = false;
    };
  }, [session]);

  if (isLoading) {
    return <LoadingBlock label="Loading learner profile" lines={4} />;
  }

  if (errorMessage) {
    return <ErrorState title="Unable to load learner profile" description={errorMessage} />;
  }

  if (!profile) {
    return null;
  }

  return (
    <section className="workspace-stack">
      <div>
        <p className="eyebrow">Learner profile</p>
        <h2 className="section-title">Your mastery snapshot</h2>
        <p className="section-copy">
          Review your latest score trends, overall mastery, and the knowledge points that need the most attention.
        </p>
      </div>

      <section className="stats-grid">
        <StatCard label="Latest score" value={profile.latestScore ?? 'N/A'} tone="positive" />
        <StatCard label="Average score" value={profile.avgScore ?? 'N/A'} />
        <StatCard label="Overall mastery" value={profile.overallMastery ?? 'N/A'} />
        <StatCard label="Weak knowledge points" value={profile.weakKnowledgeCount ?? 0} tone="warning" />
      </section>

      <div className="panel-grid">
        <article className="panel-card">
          <h3 className="panel-title">Knowledge mastery</h3>
          <div className="list-stack">
            {mastery.map((item) => (
              <div key={item.knowledgeId} className="list-row">
                <div>
                  <strong>{item.knowledgeName}</strong>
                  <p className="section-copy">Attempts: {item.attemptCount}</p>
                </div>
                <div className="pill-group">
                  <span className="pill">{item.masteryScore}</span>
                  {item.weak ? <span className="pill pill--warning">Weak</span> : null}
                </div>
              </div>
            ))}
          </div>
        </article>

        <article className="panel-card">
          <h3 className="panel-title">Analysis history</h3>
          <div className="list-stack">
            {snapshots.map((snapshot) => (
              <div key={snapshot.snapshotId} className="list-row">
                <div>
                  <strong>Snapshot #{snapshot.snapshotId}</strong>
                  <p className="section-copy">{snapshot.generatedAt ?? 'No timestamp'}</p>
                </div>
                <div className="pill-group">
                  <span className="pill">Score {snapshot.totalScore}</span>
                  <span className="pill">Mastery {snapshot.overallMastery}</span>
                </div>
              </div>
            ))}
          </div>
        </article>
      </div>
    </section>
  );
}
