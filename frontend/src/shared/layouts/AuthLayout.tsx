import type { ReactNode } from 'react';
import { Outlet } from 'react-router-dom';

interface AuthLayoutProps {
  children?: ReactNode;
}

export function AuthLayout({ children }: AuthLayoutProps) {
  const content = children ?? <Outlet />;

  return (
    <main className="app-shell">
      <section className="app-card auth-layout">
        <p className="eyebrow">Secure access</p>
        <h1>Intelligent Examination System</h1>
        <p style={{ marginBottom: '1.5rem' }}>
          Enter the platform to manage question banks, publish exams, or continue your learning journey.
        </p>
        {content}
      </section>
    </main>
  );
}
