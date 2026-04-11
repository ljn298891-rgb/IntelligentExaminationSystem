import type { ReactNode } from 'react';

interface AuthLayoutProps {
  children?: ReactNode;
}

export function AuthLayout({ children }: AuthLayoutProps) {
  return (
    <main className="app-shell">
      <section className="app-card auth-layout">
        <p className="eyebrow">Secure access</p>
        <h1>Login workspace ready</h1>
        <p>
          Authentication flows and the sign-in screen will arrive in the next task. The
          routing shell is already prepared for them.
        </p>
        {children}
      </section>
    </main>
  );
}
