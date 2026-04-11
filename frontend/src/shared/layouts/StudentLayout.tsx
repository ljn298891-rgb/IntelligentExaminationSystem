import type { ReactNode } from 'react';
import { NavShell } from '../components/NavShell';

interface StudentLayoutProps {
  children?: ReactNode;
}

export function StudentLayout({ children }: StudentLayoutProps) {
  return (
    <main className="app-shell">
      <section className="app-card">
        <NavShell
          title="Student portal"
          subtitle="Learner workspace and exam entry point"
          badge="Student"
          navItems={[
            { label: 'Dashboard', href: '/student/dashboard' },
            { label: 'Logout', href: '/login' }
          ]}
        >
          {children ?? (
            <p className="nav-shell__placeholder">
              Student route shell is ready for Task 3 and beyond.
            </p>
          )}
        </NavShell>
      </section>
    </main>
  );
}
