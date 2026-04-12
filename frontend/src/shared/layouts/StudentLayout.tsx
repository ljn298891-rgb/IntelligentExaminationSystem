import type { MouseEventHandler, ReactNode } from 'react';
import { Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/useAuth';
import { NavShell } from '../components/NavShell';

interface StudentLayoutProps {
  children?: ReactNode;
}

export function StudentLayout({ children }: StudentLayoutProps) {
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
          title="Student portal"
          subtitle="Learner workspace and exam entry point"
          badge="Student"
          navItems={[
            { label: 'Dashboard', href: '/student/dashboard' },
            { label: 'My exams', href: '/student/exams' },
            { label: 'Profile', href: '/student/profile' },
            { label: 'Recommendations', href: '/student/recommendations' },
            { label: 'Logout', href: '/login', onClick: handleLogout }
          ]}
        >
          {content}
        </NavShell>
      </section>
    </main>
  );
}
