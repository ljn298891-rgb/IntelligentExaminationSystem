import { useState } from 'react';
import { createPaperTemplate } from '../../../shared/api/admin';

export function PaperTemplatePage() {
  const [form, setForm] = useState({
    name: 'Adaptive Practice Template',
    courseId: '1',
    targetDifficulty: '0.50',
    totalScore: '100',
    durationMinutes: '90',
    status: 'ACTIVE',
    questionType: 'SINGLE_CHOICE',
    questionCount: '20',
    scorePerQuestion: '5',
    requiredKnowledgeIds: '1,2'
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
      const result = await createPaperTemplate({
        name: form.name.trim(),
        courseId: Number(form.courseId),
        targetDifficulty: Number(form.targetDifficulty),
        totalScore: Number(form.totalScore),
        durationMinutes: Number(form.durationMinutes),
        status: form.status,
        rules: [
          {
            questionType: form.questionType,
            questionCount: Number(form.questionCount),
            scorePerQuestion: Number(form.scorePerQuestion),
            requiredKnowledgeIds: form.requiredKnowledgeIds
              .split(',')
              .map((value) => Number(value.trim()))
              .filter((value) => !Number.isNaN(value))
          }
        ]
      });
      setStatus(`Template created${typeof result.id === 'number' ? ` (#${result.id})` : ''}.`);
    } catch (error) {
      setErrorMessage(error instanceof Error ? error.message : 'Failed to create template.');
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <section className="workspace-stack">
      <div>
        <p className="eyebrow">Template assembly</p>
        <h2 className="section-title">Define a reusable paper template</h2>
        <p className="section-copy">
          Templates bridge the question bank and the generation engine. This page captures one rule set that the current backend can execute.
        </p>
      </div>
      <form className="form-card" onSubmit={handleSubmit}>
        <div className="form-grid">
          <label className="form-field">
            <span>Name</span>
            <input value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
          </label>
          <label className="form-field">
            <span>Course ID</span>
            <input value={form.courseId} onChange={(e) => setForm({ ...form, courseId: e.target.value })} />
          </label>
          <label className="form-field">
            <span>Target difficulty</span>
            <input value={form.targetDifficulty} onChange={(e) => setForm({ ...form, targetDifficulty: e.target.value })} />
          </label>
          <label className="form-field">
            <span>Total score</span>
            <input value={form.totalScore} onChange={(e) => setForm({ ...form, totalScore: e.target.value })} />
          </label>
          <label className="form-field">
            <span>Duration (minutes)</span>
            <input value={form.durationMinutes} onChange={(e) => setForm({ ...form, durationMinutes: e.target.value })} />
          </label>
          <label className="form-field">
            <span>Status</span>
            <select value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value })}>
              <option value="ACTIVE">Active</option>
              <option value="DRAFT">Draft</option>
            </select>
          </label>
        </div>

        <div className="subpanel">
          <p className="subpanel__title">Rule block</p>
          <div className="form-grid">
            <label className="form-field">
              <span>Question type</span>
              <select value={form.questionType} onChange={(e) => setForm({ ...form, questionType: e.target.value })}>
                <option value="SINGLE_CHOICE">Single choice</option>
                <option value="MULTIPLE_CHOICE">Multiple choice</option>
              </select>
            </label>
            <label className="form-field">
              <span>Question count</span>
              <input value={form.questionCount} onChange={(e) => setForm({ ...form, questionCount: e.target.value })} />
            </label>
            <label className="form-field">
              <span>Score per question</span>
              <input value={form.scorePerQuestion} onChange={(e) => setForm({ ...form, scorePerQuestion: e.target.value })} />
            </label>
            <label className="form-field">
              <span>Required knowledge IDs</span>
              <input value={form.requiredKnowledgeIds} onChange={(e) => setForm({ ...form, requiredKnowledgeIds: e.target.value })} />
            </label>
          </div>
        </div>

        {errorMessage ? <p role="alert" className="feedback feedback--error">{errorMessage}</p> : null}
        {status ? <p className="feedback feedback--success">{status}</p> : null}
        <button type="submit" className="primary-button" disabled={isSubmitting}>
          {isSubmitting ? 'Saving...' : 'Create template'}
        </button>
      </form>
    </section>
  );
}
