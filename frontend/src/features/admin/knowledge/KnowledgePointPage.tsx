import { useState } from 'react';
import { createKnowledgePoint } from '../../../shared/api/admin';

export function KnowledgePointPage() {
  const [form, setForm] = useState({
    courseId: '1',
    parentId: '',
    code: '',
    name: '',
    level: '1'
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
      const result = await createKnowledgePoint({
        courseId: Number(form.courseId),
        parentId: form.parentId ? Number(form.parentId) : null,
        code: form.code.trim(),
        name: form.name.trim(),
        level: Number(form.level)
      });
      setStatus(`Knowledge point created${typeof result.id === 'number' ? ` (#${result.id})` : ''}.`);
      setForm((current) => ({ ...current, code: '', name: '', parentId: '' }));
    } catch (error) {
      setErrorMessage(error instanceof Error ? error.message : 'Failed to create knowledge point.');
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <section className="workspace-stack">
      <div>
        <p className="eyebrow">Knowledge setup</p>
        <h2 className="section-title">Create course knowledge points</h2>
        <p className="section-copy">
          Use this page to seed the course hierarchy that later powers question tagging and analytics.
        </p>
      </div>
      <form className="form-card" onSubmit={handleSubmit}>
        <label className="form-field">
          <span>Course ID</span>
          <input aria-label="Course ID" value={form.courseId} onChange={(e) => setForm({ ...form, courseId: e.target.value })} />
        </label>
        <label className="form-field">
          <span>Parent knowledge ID</span>
          <input aria-label="Parent knowledge ID" value={form.parentId} onChange={(e) => setForm({ ...form, parentId: e.target.value })} />
        </label>
        <label className="form-field">
          <span>Code</span>
          <input aria-label="Code" value={form.code} onChange={(e) => setForm({ ...form, code: e.target.value })} required />
        </label>
        <label className="form-field">
          <span>Name</span>
          <input aria-label="Name" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required />
        </label>
        <label className="form-field">
          <span>Level</span>
          <input aria-label="Level" value={form.level} onChange={(e) => setForm({ ...form, level: e.target.value })} required />
        </label>
        {errorMessage ? <p role="alert" className="feedback feedback--error">{errorMessage}</p> : null}
        {status ? <p className="feedback feedback--success">{status}</p> : null}
        <button type="submit" className="primary-button" disabled={isSubmitting}>
          {isSubmitting ? 'Saving...' : 'Create knowledge point'}
        </button>
      </form>
    </section>
  );
}
