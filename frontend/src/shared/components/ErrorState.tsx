import type { ReactNode } from 'react';

export interface ErrorStateProps {
  title: string;
  description: ReactNode;
  retryLabel?: string;
  onRetry?: () => void;
}

export function ErrorState({
  title,
  description,
  retryLabel,
  onRetry
}: ErrorStateProps) {
  return (
    <section
      role="alert"
      style={{
        display: 'grid',
        gap: '1rem',
        padding: '1.25rem',
        borderRadius: 'var(--radius-md)',
        border: '1px solid rgba(184, 92, 0, 0.25)',
        background: 'rgba(184, 92, 0, 0.08)'
      }}
    >
      <div style={{ display: 'grid', gap: '0.5rem' }}>
        <h2 style={{ margin: 0, fontSize: '1.5rem' }}>{title}</h2>
        <p style={{ margin: 0, color: 'var(--color-text-muted)', lineHeight: 1.6 }}>
          {description}
        </p>
      </div>

      {retryLabel ? (
        <button
          type="button"
          onClick={onRetry}
          style={{
            justifySelf: 'start',
            minHeight: '2.75rem',
            padding: '0.75rem 1.25rem',
            border: 'none',
            borderRadius: '999px',
            background: 'var(--color-accent)',
            color: '#fff',
            fontWeight: 700,
            cursor: 'pointer'
          }}
        >
          {retryLabel}
        </button>
      ) : null}
    </section>
  );
}
