import type { ReactNode } from 'react';

export interface StatCardProps {
  label: string;
  value: ReactNode;
  description?: ReactNode;
  tone?: 'neutral' | 'positive' | 'warning';
}

const toneStyles: Record<NonNullable<StatCardProps['tone']>, string> = {
  neutral: 'var(--color-accent)',
  positive: '#0f9d58',
  warning: '#b85c00'
};

export function StatCard({
  label,
  value,
  description,
  tone = 'neutral'
}: StatCardProps) {
  return (
    <article
      aria-label={label}
      style={{
        display: 'grid',
        gap: '0.75rem',
        padding: '1.25rem',
        borderRadius: 'var(--radius-md)',
        border: '1px solid var(--color-border)',
        borderTop: `4px solid ${toneStyles[tone]}`,
        background: 'var(--color-surface)',
        boxShadow: '0 12px 30px rgba(16, 32, 51, 0.08)'
      }}
    >
      <p className="eyebrow" style={{ width: 'fit-content', marginBottom: 0 }}>
        {label}
      </p>
      <div style={{ fontSize: 'clamp(1.8rem, 3vw, 2.5rem)', fontWeight: 800, lineHeight: 1 }}>
        {value}
      </div>
      {description ? (
        <p style={{ margin: 0, color: 'var(--color-text-muted)', lineHeight: 1.6 }}>
          {description}
        </p>
      ) : null}
    </article>
  );
}
