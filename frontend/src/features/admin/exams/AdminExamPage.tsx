import { Link } from 'react-router-dom';
import { EmptyState } from '../../../shared/components/EmptyState';

export function AdminExamPage() {
  return (
    <section className="workspace-stack">
      <div>
        <p className="eyebrow">Exam operations</p>
        <h2 className="section-title">Move from generated papers into publication</h2>
        <p className="section-copy">
          The current backend already supports publishing exams from generated papers. This page keeps the operator focused on the transition from content preparation to release management.
        </p>
      </div>

      <div className="panel-grid">
        <article className="panel-card">
          <h3 className="panel-title">Current release path</h3>
          <ol className="workflow-list">
            <li>Create and calibrate the question bank.</li>
            <li>Build a template with scoring rules.</li>
            <li>Generate a paper candidate from the template.</li>
            <li>Publish the generated paper through the next admin flow.</li>
          </ol>
        </article>

        <article className="panel-card">
          <h3 className="panel-title">What comes next</h3>
          <p className="section-copy">
            In the next frontend task, this area will expand into full publish and operational management screens that sit on top of the Phase 3 exam APIs.
          </p>
          <Link className="secondary-link" to="/admin/paper-generation">
            Return to paper generation
          </Link>
        </article>
      </div>

      <EmptyState
        title="Publishing workflow continues from generated papers"
        description="Use the generation page to create a paper ID, then continue into the dedicated exam publishing screens in the next task."
        actionLabel="Generate a paper"
        actionHref="/admin/paper-generation"
      />
    </section>
  );
}
