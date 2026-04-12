import type { ReactNode } from 'react';

export interface EmptyStateProps {
  title: string;
  description: ReactNode;
  actionLabel?: string;
  actionHref?: string;
  onAction?: () => void;
  children?: ReactNode;
}

export function EmptyState({
  title,
  description,
  actionLabel,
  actionHref,
  onAction,
  children
}: EmptyStateProps) {
  return (
    <section
      style={{
        display: 'grid',
        gap: '1rem',
        placeItems: 'center',
        padding: '2rem',
        border: '1px dashed var(--color-border)',
        borderRadius: 'var(--radius-md)',
        background: 'var(--color-surface-muted)',
        textAlign: 'center'
      }}
    >
      <div style={{ display: 'grid', gap: '0.5rem' }}>
        <h2 style={{ margin: 0, fontSize: '1.5rem' }}>{title}</h2>
        <p style={{ margin: 0, color: 'var(--color-text-muted)', lineHeight: 1.6 }}>
          {description}
        </p>
      </div>

      {children}

      {actionLabel ? (
        actionHref ? (
          <a
            href={actionHref}
            style={{
              display: 'inline-flex',
              alignItems: 'center',
              justifyContent: 'center',
              minHeight: '2.75rem',
              padding: '0.75rem 1.25rem',
              borderRadius: '999px',
              background: 'var(--color-accent)',
              color: '#fff',
              textDecoration: 'none',
              fontWeight: 700
            }}
          >
            {actionLabel}
          </a>
        ) : (
          <button
            type="button"
            onClick={onAction}
            style={{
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
            {actionLabel}
          </button>
        )
      ) : null}
    </section>
  );
}
