import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { BrowserRouter } from 'react-router-dom';
import { afterEach, beforeEach, expect, test } from 'vitest';
import { AUTH_STORAGE_KEY, type AuthSession, AuthProvider } from '../shared/auth/AuthProvider';
import { AppRouter } from './router';

const originalPathname = window.location.pathname;

function seedSession(session: AuthSession | null) {
  window.localStorage.removeItem(AUTH_STORAGE_KEY);

  if (session) {
    window.localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(session));
  }
}

function renderRouter(pathname: string) {
  window.history.pushState({}, '', pathname);

  render(
    <AuthProvider>
      <BrowserRouter>
        <AppRouter />
      </BrowserRouter>
    </AuthProvider>
  );
}

beforeEach(() => {
  seedSession(null);
});

afterEach(() => {
  window.history.replaceState({}, '', originalPathname);
});

test('redirects unauthenticated users from protected admin routes to login', async () => {
  renderRouter('/admin/dashboard');

  await waitFor(() => {
    expect(window.location.pathname).toBe('/login');
  });

  expect(screen.getByRole('heading', { name: 'Intelligent Examination System' })).toBeInTheDocument();
  expect(screen.getByRole('button', { name: 'Sign in' })).toBeInTheDocument();
});

test.each([
  ['admin', '/admin/dashboard', 'Admin console'],
  ['teacher', '/admin/dashboard', 'Admin console'],
  ['student', '/student/dashboard', 'Student portal']
] as const)('redirects %s users from / to their landing page', async (role, expectedPath, heading) => {
  seedSession({
    token: 'token',
    userId: 1,
    username: 'tester',
    role
  });

  renderRouter('/');

  await waitFor(() => {
    expect(window.location.pathname).toBe(expectedPath);
  });

  expect(screen.getByRole('heading', { name: heading })).toBeInTheDocument();
});

test('redirects an authenticated student away from admin routes to the student landing page', async () => {
  seedSession({
    token: 'token',
    userId: 7,
    username: 'student',
    role: 'student'
  });

  renderRouter('/admin/dashboard');

  await waitFor(() => {
    expect(window.location.pathname).toBe('/student/dashboard');
  });

  expect(screen.getByRole('heading', { name: 'Student portal' })).toBeInTheDocument();
});

test('logs an admin out from the shared shell and opens the public login route', async () => {
  const user = userEvent.setup();

  seedSession({
    token: 'token',
    userId: 3,
    username: 'admin',
    role: 'admin'
  });

  renderRouter('/admin/dashboard');

  await user.click(screen.getByRole('link', { name: 'Logout' }));

  await waitFor(() => {
    expect(window.location.pathname).toBe('/login');
  });

  expect(screen.getByRole('heading', { name: 'Intelligent Examination System' })).toBeInTheDocument();
  expect(screen.getByRole('button', { name: 'Sign in' })).toBeInTheDocument();
});
