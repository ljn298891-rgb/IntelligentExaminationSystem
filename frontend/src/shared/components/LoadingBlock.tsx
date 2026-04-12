import type { ReactNode } from 'react';

export interface LoadingBlockProps {
  label?: ReactNode;
  lines?: number;
}

export function LoadingBlock({ label = 'Loading', lines = 3 }: LoadingBlockProps) {
  return (
    <section
      role="status"
      aria-busy="true"
      aria-live="polite"
      style={{
        display: 'grid',
        gap: '0.875rem',
        padding: '1.25rem',
        borderRadius: 'var(--radius-md)',
        border: '1px solid var(--color-border)',
        background: 'var(--color-surface)'
      }}
    >
      <p className="eyebrow" style={{ width: 'fit-content', marginBottom: 0 }}>
        {label}
      </p>
      <div style={{ display: 'grid', gap: '0.6rem' }}>
        {Array.from({ length: lines }, (_, index) => (
          <div
            key={index}
            aria-hidden="true"
            style={{
              height: '0.9rem',
              borderRadius: '999px',
              background:
                'linear-gradient(90deg, rgba(219, 229, 255, 0.9), rgba(219, 229, 255, 0.45), rgba(219, 229, 255, 0.9))'
            }}
          />
        ))}
      </div>
    </section>
  );
}
