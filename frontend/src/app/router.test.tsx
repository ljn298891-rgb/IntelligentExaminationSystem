import { act } from 'react';
import { createRoot, type Root } from 'react-dom/client';
import { afterEach, beforeEach, expect, test } from 'vitest';
import { AUTH_STORAGE_KEY, type AuthSession, AuthProvider } from '../shared/auth/AuthProvider';
import { AppRouter } from './router';

// Vitest + React 19 needs this flag for act() to stay quiet.
(globalThis as { IS_REACT_ACT_ENVIRONMENT?: boolean }).IS_REACT_ACT_ENVIRONMENT = true;

const originalPathname = window.location.pathname;
let root: Root | null = null;

function setPathname(pathname: string) {
  window.history.pushState({}, '', pathname);
}

function seedSession(session: AuthSession | null) {
  window.localStorage.removeItem(AUTH_STORAGE_KEY);

  if (session) {
    window.localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(session));
  }
}

async function renderRouter(pathname: string) {
  const host = document.createElement('div');
  document.body.appendChild(host);
  root = createRoot(host);

  setPathname(pathname);

  await act(async () => {
    root?.render(
      <AuthProvider>
        <AppRouter />
      </AuthProvider>
    );

    await new Promise((resolve) => setTimeout(resolve, 0));
  });

  return host;
}

beforeEach(() => {
  seedSession(null);
});

afterEach(() => {
  void act(() => {
    root?.unmount();
  });
  root = null;
  document.body.innerHTML = '';
  window.history.replaceState({}, '', originalPathname);
});

test('redirects unauthenticated users from protected routes to login', async () => {
  await renderRouter('/admin/dashboard');

  expect(window.location.pathname).toBe('/login');
});

test.each([
  ['admin', '/admin/dashboard'],
  ['teacher', '/admin/dashboard'],
  ['student', '/student/dashboard']
] as const)('redirects %s users from / to their landing page', async (role, expectedPath) => {
  seedSession({
    token: 'token',
    userId: 1,
    username: 'tester',
    role
  });

  await renderRouter('/');

  expect(window.location.pathname).toBe(expectedPath);
});
