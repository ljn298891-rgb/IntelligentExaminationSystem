import type { MouseEventHandler, ReactNode } from 'react';
import { Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/useAuth';
import { NavShell } from '../components/NavShell';

interface AdminLayoutProps {
  children?: ReactNode;
}

export function AdminLayout({ children }: AdminLayoutProps) {
  const content = children ?? <Outlet />;
  const navigate = useNavigate();
  const { signOut } = useAuth();

  const handleLogout: MouseEventHandler<HTMLAnchorElement> = (event) => {
    event.preventDefault();
    signOut();
    navigate('/login', { replace: true });
  };

  return (
    <main className="app-shell">
      <section className="app-card">
        <NavShell
          title="Admin console"
          subtitle="Teacher and administrator workspace"
          badge="Admin"
          navItems={[
            { label: 'Dashboard', href: '/admin/dashboard' },
            { label: 'Knowledge', href: '/admin/knowledge-points' },
            { label: 'Questions', href: '/admin/questions' },
            { label: 'Templates', href: '/admin/paper-templates' },
            { label: 'Generation', href: '/admin/paper-generation' },
            { label: 'Exams', href: '/admin/exams' },
            { label: 'Analytics', href: '/admin/analytics' },
            { label: 'Logout', href: '/login', onClick: handleLogout }
          ]}
        >
          {content}
        </NavShell>
      </section>
    </main>
  );
}
