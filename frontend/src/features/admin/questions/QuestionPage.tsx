import { useState } from 'react';
import { createQuestion } from '../../../shared/api/admin';

export function QuestionPage() {
  const [form, setForm] = useState({
    courseId: '1',
    type: 'SINGLE_CHOICE',
    stem: '',
    difficulty: '0.30',
    score: '5',
    discrimination: '0.50',
    status: 'PUBLISHED',
    knowledgeIds: '1'
  });
  const [status, setStatus] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setStatus(null);
    setErrorMessage(null);
    setIsSubmitting(true);

    try {
      const result = await createQuestion({
        courseId: Number(form.courseId),
        type: form.type,
        stem: form.stem.trim(),
        difficulty: Number(form.difficulty),
        score: Number(form.score),
        discrimination: Number(form.discrimination),
        status: form.status,
        knowledgeIds: form.knowledgeIds
          .split(',')
          .map((value) => Number(value.trim()))
          .filter((value) => !Number.isNaN(value))
      });
      setStatus(`Question created${typeof result.id === 'number' ? ` (#${result.id})` : ''}.`);
      setForm((current) => ({ ...current, stem: '' }));
    } catch (error) {
      setErrorMessage(error instanceof Error ? error.message : 'Failed to create question.');
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <section className="workspace-stack">
      <div>
        <p className="eyebrow">Question bank</p>
        <h2 className="section-title">Author a question record</h2>
        <p className="section-copy">
          This entry form writes directly into the backend question service, including linked knowledge IDs.
        </p>
      </div>
      <form className="form-card" onSubmit={handleSubmit}>
        <div className="form-grid">
          <label className="form-field">
            <span>Course ID</span>
            <input value={form.courseId} onChange={(e) => setForm({ ...form, courseId: e.target.value })} />
          </label>
          <label className="form-field">
            <span>Type</span>
            <select value={form.type} onChange={(e) => setForm({ ...form, type: e.target.value })}>
              <option value="SINGLE_CHOICE">Single choice</option>
              <option value="MULTIPLE_CHOICE">Multiple choice</option>
              <option value="SHORT_ANSWER">Short answer</option>
            </select>
          </label>
          <label className="form-field">
            <span>Difficulty</span>
            <input value={form.difficulty} onChange={(e) => setForm({ ...form, difficulty: e.target.value })} />
          </label>
          <label className="form-field">
            <span>Score</span>
            <input value={form.score} onChange={(e) => setForm({ ...form, score: e.target.value })} />
          </label>
          <label className="form-field">
            <span>Discrimination</span>
            <input value={form.discrimination} onChange={(e) => setForm({ ...form, discrimination: e.target.value })} />
          </label>
          <label className="form-field">
            <span>Status</span>
            <select value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value })}>
              <option value="PUBLISHED">Published</option>
              <option value="DRAFT">Draft</option>
            </select>
          </label>
        </div>
        <label className="form-field">
          <span>Knowledge IDs (comma separated)</span>
          <input value={form.knowledgeIds} onChange={(e) => setForm({ ...form, knowledgeIds: e.target.value })} />
        </label>
        <label className="form-field">
          <span>Stem</span>
          <textarea rows={6} value={form.stem} onChange={(e) => setForm({ ...form, stem: e.target.value })} required />
        </label>
        {errorMessage ? <p role="alert" className="feedback feedback--error">{errorMessage}</p> : null}
        {status ? <p className="feedback feedback--success">{status}</p> : null}
        <button type="submit" className="primary-button" disabled={isSubmitting}>
          {isSubmitting ? 'Saving...' : 'Create question'}
        </button>
      </form>
    </section>
  );
}
