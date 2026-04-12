import { useState } from 'react';
import { generatePaper, type GenerationSummaryResponse } from '../../../shared/api/admin';
import { StatCard } from '../../../shared/components/StatCard';

export function PaperGenerationPage() {
  const [form, setForm] = useState({
    templateId: '1',
    generator: 'genetic',
    populationSize: '40',
    maxGenerations: '20'
  });
  const [result, setResult] = useState<GenerationSummaryResponse | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setErrorMessage(null);
    setResult(null);
    setIsSubmitting(true);

    try {
      const response = await generatePaper({
        templateId: Number(form.templateId),
        generator: form.generator.trim(),
        populationSize: Number(form.populationSize),
        maxGenerations: Number(form.maxGenerations)
      });
      setResult(response);
    } catch (error) {
      setErrorMessage(error instanceof Error ? error.message : 'Failed to generate paper.');
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <section className="workspace-stack">
      <div>
        <p className="eyebrow">Generation engine</p>
        <h2 className="section-title">Generate an adaptive paper</h2>
        <p className="section-copy">
          Launch the current genetic generation flow by pairing a template with iteration settings.
        </p>
      </div>
      <form className="form-card" onSubmit={handleSubmit}>
        <div className="form-grid">
          <label className="form-field">
            <span>Template ID</span>
            <input value={form.templateId} onChange={(e) => setForm({ ...form, templateId: e.target.value })} />
          </label>
          <label className="form-field">
            <span>Generator</span>
            <input value={form.generator} onChange={(e) => setForm({ ...form, generator: e.target.value })} />
          </label>
          <label className="form-field">
            <span>Population size</span>
            <input value={form.populationSize} onChange={(e) => setForm({ ...form, populationSize: e.target.value })} />
          </label>
          <label className="form-field">
            <span>Max generations</span>
            <input value={form.maxGenerations} onChange={(e) => setForm({ ...form, maxGenerations: e.target.value })} />
          </label>
        </div>
        {errorMessage ? <p role="alert" className="feedback feedback--error">{errorMessage}</p> : null}
        <button type="submit" className="primary-button" disabled={isSubmitting}>
          {isSubmitting ? 'Generating...' : 'Generate paper'}
        </button>
      </form>

      {result ? (
        <section className="stats-grid">
          <StatCard label="Generated paper ID" value={result.paperId} />
          <StatCard label="Fitness" value={result.fitness} tone="positive" />
          <StatCard label="Generation count" value={result.generationCount} />
          <StatCard label="Question count" value={result.questionCount} />
        </section>
      ) : null}
    </section>
  );
}
