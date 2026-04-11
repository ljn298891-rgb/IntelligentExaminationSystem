import { useEffect, useState } from 'react';
import { getLandingPathForRole, normalizeRole } from '../shared/api/auth';
import { useAuth } from '../shared/auth/useAuth';
import { AuthLayout } from '../shared/layouts/AuthLayout';
import { AdminLayout } from '../shared/layouts/AdminLayout';
import { StudentLayout } from '../shared/layouts/StudentLayout';

function useCurrentPathname() {
  const [pathname, setPathname] = useState(() => window.location.pathname);

  useEffect(() => {
    const syncPathname = () => {
      setPathname(window.location.pathname);
    };

    window.addEventListener('popstate', syncPathname);
    return () => window.removeEventListener('popstate', syncPathname);
  }, []);

  const replacePathname = (nextPathname: string) => {
    if (window.location.pathname === nextPathname) {
      return;
    }

    window.history.replaceState({}, '', nextPathname);
    setPathname(nextPathname);
  };

  return { pathname, replacePathname };
}

function Redirect({ to }: { to: string }) {
  const { replacePathname } = useCurrentPathname();

  useEffect(() => {
    replacePathname(to);
  }, [replacePathname, to]);

  return null;
}

function AdminDashboard() {
  return (
    <AdminLayout>
      <p className="nav-shell__placeholder">Admin dashboard placeholder.</p>
    </AdminLayout>
  );
}

function StudentDashboard() {
  return (
    <StudentLayout>
      <p className="nav-shell__placeholder">Student dashboard placeholder.</p>
    </StudentLayout>
  );
}

function LoginRoute() {
  return <AuthLayout />;
}

export function AppRouter() {
  const { pathname, replacePathname } = useCurrentPathname();
  const auth = useAuth();
  const landingPath = auth.landingPath;
  const effectiveRole = normalizeRole(auth.role);

  useEffect(() => {
    if (pathname === '/') {
      replacePathname(auth.isAuthenticated ? landingPath : '/login');
    }
  }, [auth.isAuthenticated, landingPath, pathname, replacePathname]);

  if (pathname === '/') {
    return null;
  }

  if (pathname === '/login') {
    if (auth.isAuthenticated) {
      return <Redirect to={landingPath} />;
    }

    return <LoginRoute />;
  }

  if (pathname.startsWith('/admin')) {
    if (!auth.isAuthenticated) {
      return <Redirect to="/login" />;
    }

    if (effectiveRole !== 'admin') {
      return <Redirect to={getLandingPathForRole(auth.role)} />;
    }

    return <AdminDashboard />;
  }

  if (pathname.startsWith('/student')) {
    if (!auth.isAuthenticated) {
      return <Redirect to="/login" />;
    }

    if (effectiveRole !== 'student') {
      return <Redirect to={getLandingPathForRole(auth.role)} />;
    }

    return <StudentDashboard />;
  }

  if (!auth.isAuthenticated) {
    return <Redirect to="/login" />;
  }

  return <Redirect to={landingPath} />;
}
