import { Navigate, Outlet, useRoutes } from 'react-router-dom';
import { AdminDashboardPage } from '../features/admin/AdminDashboardPage';
import { AdminExamPage } from '../features/admin/exams/AdminExamPage';
import { PaperGenerationPage } from '../features/admin/generation/PaperGenerationPage';
import { KnowledgePointPage } from '../features/admin/knowledge/KnowledgePointPage';
import { QuestionPage } from '../features/admin/questions/QuestionPage';
import { PaperTemplatePage } from '../features/admin/templates/PaperTemplatePage';
import { LoginPage } from '../features/auth/LoginPage';
import { AdminAnalyticsPage } from '../features/admin/analytics/AdminAnalyticsPage';
import { StudentProfilePage } from '../features/student/analytics/StudentProfilePage';
import { StudentRecommendationsPage } from '../features/student/analytics/StudentRecommendationsPage';
import { StudentHomePage } from '../features/student/StudentHomePage';
import { ExamResultPage } from '../features/student/exams/ExamResultPage';
import { ExamSessionPage } from '../features/student/exams/ExamSessionPage';
import { StudentExamListPage } from '../features/student/exams/StudentExamListPage';
import { ExamStartPage } from '../features/student/exams/ExamStartPage';
import { getLandingPathForRole, normalizeRole } from '../shared/api/auth';
import { useAuth } from '../shared/auth/useAuth';
import { AuthLayout } from '../shared/layouts/AuthLayout';
import { AdminLayout } from '../shared/layouts/AdminLayout';
import { StudentLayout } from '../shared/layouts/StudentLayout';

function PlaceholderPage({ message }: { message: string }) {
  return <p className="nav-shell__placeholder">{message}</p>;
}

function LandingRedirect() {
  const auth = useAuth();
  return <Navigate replace to={auth.isAuthenticated ? auth.landingPath : '/login'} />;
}

function PublicOnlyRoute() {
  const auth = useAuth();

  if (auth.isAuthenticated) {
    return <Navigate replace to={auth.landingPath} />;
  }

  return <Outlet />;
}

function RequireRole({ role }: { role: 'admin' | 'student' }) {
  const auth = useAuth();
  const effectiveRole = normalizeRole(auth.role);

  if (!auth.isAuthenticated) {
    return <Navigate replace to="/login" />;
  }

  if (effectiveRole !== role) {
    return <Navigate replace to={getLandingPathForRole(auth.role)} />;
  }

  return <Outlet />;
}

function UnknownRouteRedirect() {
  const auth = useAuth();
  return <Navigate replace to={auth.isAuthenticated ? auth.landingPath : '/login'} />;
}

export function AppRouter() {
  return useRoutes([
    {
      path: '/',
      element: <LandingRedirect />
    },
    {
      element: <PublicOnlyRoute />,
      children: [
        {
          path: '/login',
          element: (
            <AuthLayout>
              <LoginPage />
            </AuthLayout>
          )
        }
      ]
    },
    {
      path: '/admin',
      element: <RequireRole role="admin" />,
      children: [
        {
          element: <AdminLayout />,
          children: [
            {
              index: true,
              element: <Navigate replace to="dashboard" />
            },
            {
              path: 'dashboard',
              element: <AdminDashboardPage />
            },
            {
              path: 'knowledge-points',
              element: <KnowledgePointPage />
            },
            {
              path: 'questions',
              element: <QuestionPage />
            },
            {
              path: 'paper-templates',
              element: <PaperTemplatePage />
            },
            {
              path: 'paper-generation',
              element: <PaperGenerationPage />
            },
            {
              path: 'exams',
              element: <AdminExamPage />
            },
            {
              path: 'analytics',
              element: <AdminAnalyticsPage />
            },
            {
              path: '*',
              element: <Navigate replace to="/admin/dashboard" />
            }
          ]
        }
      ]
    },
    {
      path: '/student',
      element: <RequireRole role="student" />,
      children: [
        {
          element: <StudentLayout />,
          children: [
            {
              index: true,
              element: <Navigate replace to="dashboard" />
            },
            {
              path: 'dashboard',
              element: <StudentHomePage />
            },
            {
              path: 'exams',
              element: <StudentExamListPage />
            },
            {
              path: 'exams/:examId/start',
              element: <ExamStartPage />
            },
            {
              path: 'sessions/:sessionId',
              element: <ExamSessionPage />
            },
            {
              path: 'results/:sessionId',
              element: <ExamResultPage />
            },
            {
              path: 'profile',
              element: <StudentProfilePage />
            },
            {
              path: 'recommendations',
              element: <StudentRecommendationsPage />
            },
            {
              path: '*',
              element: <Navigate replace to="/student/dashboard" />
            }
          ]
        }
      ]
    },
    {
      path: '*',
      element: <UnknownRouteRedirect />
    }
  ]);
}
