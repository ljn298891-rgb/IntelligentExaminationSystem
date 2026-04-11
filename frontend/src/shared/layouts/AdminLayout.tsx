import type { ReactNode } from 'react';
import { NavShell } from '../components/NavShell';

interface AdminLayoutProps {
  children?: ReactNode;
}

export function AdminLayout({ children }: AdminLayoutProps) {
  return (
    <main className="app-shell">
      <section className="app-card">
        <NavShell
          title="Admin console"
          subtitle="Teacher and administrator workspace"
          badge="Admin"
          navItems={[
            { label: 'Dashboard', href: '/admin/dashboard' },
            { label: 'Logout', href: '/login' }
          ]}
        >
          {children ?? (
            <p className="nav-shell__placeholder">
              Admin route shell is ready for Task 3 and beyond.
            </p>
          )}
        </NavShell>
      </section>
    </main>
  );
}
