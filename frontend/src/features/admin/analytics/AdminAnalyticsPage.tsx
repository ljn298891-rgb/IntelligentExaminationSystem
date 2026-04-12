import { useState } from 'react';
import { getLatestLearnerRecommendations, getLearnerMastery, getLearnerProfile } from '../../../shared/api/analytics';
import { ErrorState } from '../../../shared/components/ErrorState';

export function AdminAnalyticsPage() {
  const [studentId, setStudentId] = useState('7');
  const [result, setResult] = useState<{
    profile: Awaited<ReturnType<typeof getLearnerProfile>>;
    mastery: Awaited<ReturnType<typeof getLearnerMastery>>;
    recommendations: Awaited<ReturnType<typeof getLatestLearnerRecommendations>>;
  } | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(false);

  async function handleLoad(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setErrorMessage(null);
    setIsLoading(true);

    try {
      const id = Number(studentId);
      const [profile, mastery, recommendations] = await Promise.all([
        getLearnerProfile(id),
        getLearnerMastery(id),
        getLatestLearnerRecommendations(id)
      ]);
      setResult({ profile, mastery, recommendations });
    } catch (error) {
      setResult(null);
      setErrorMessage(error instanceof Error ? error.message : 'Unable to load learner analytics.');
    } finally {
      setIsLoading(false);
    }
  }

  return (
    <section className="workspace-stack">
      <div>
        <p className="eyebrow">Analytics review</p>
        <h2 className="section-title">Inspect a learner analytics snapshot</h2>
        <p className="section-copy">
          Enter a student ID to review current profile metrics, weak knowledge points, and the latest recommendation batch.
        </p>
      </div>

      <form className="form-card" onSubmit={handleLoad}>
        <label className="form-field">
          <span>Student ID</span>
          <input value={studentId} onChange={(event) => setStudentId(event.target.value)} />
        </label>
        <button type="submit" className="primary-button" disabled={isLoading}>
          {isLoading ? 'Loading...' : 'Load analytics'}
        </button>
      </form>

      {errorMessage ? <ErrorState title="Unable to load analytics" description={errorMessage} /> : null}

      {result ? (
        <div className="panel-grid">
          <article className="panel-card">
            <h3 className="panel-title">Profile summary</h3>
            <dl className="metric-list">
              <div><dt>Student</dt><dd>{result.profile.studentId}</dd></div>
              <div><dt>Latest score</dt><dd>{result.profile.latestScore ?? 'N/A'}</dd></div>
              <div><dt>Mastery</dt><dd>{result.profile.overallMastery ?? 'N/A'}</dd></div>
              <div><dt>Weak points</dt><dd>{result.profile.weakKnowledgeCount ?? 0}</dd></div>
            </dl>
          </article>
          <article className="panel-card">
            <h3 className="panel-title">Weak knowledge points</h3>
            <div className="list-stack">
              {result.mastery.filter((item) => item.weak).map((item) => (
                <div key={item.knowledgeId} className="list-row">
                  <strong>{item.knowledgeName}</strong>
                  <span className="pill">Mastery {item.masteryScore}</span>
                </div>
              ))}
            </div>
          </article>
          <article className="panel-card">
            <h3 className="panel-title">Latest recommendations</h3>
            <div className="list-stack">
              {result.recommendations.recommendations.map((item) => (
                <div key={`${item.knowledgeId}-${item.strategyVersion}`} className="list-row">
                  <strong>Knowledge #{item.knowledgeId}</strong>
                  <span className="pill">{item.questionIds.join(', ')}</span>
                </div>
              ))}
            </div>
          </article>
        </div>
      ) : null}
    </section>
  );
}
