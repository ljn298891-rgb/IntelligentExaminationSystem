import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { BrowserRouter } from 'react-router-dom';
import { afterEach, beforeEach, expect, test, vi } from 'vitest';

vi.mock('../../shared/api/auth', async () => {
  const actual = await vi.importActual<typeof import('../../shared/api/auth')>(
    '../../shared/api/auth'
  );

  return {
    ...actual,
    login: vi.fn()
  };
});

import { AppRouter } from '../../app/router';
import { login } from '../../shared/api/auth';
import { AUTH_STORAGE_KEY, AuthProvider } from '../../shared/auth/AuthProvider';

const loginMock = vi.mocked(login);
const originalPathname = window.location.pathname;

function seedSession(serializedSession: string | null) {
  window.localStorage.removeItem(AUTH_STORAGE_KEY);

  if (serializedSession) {
    window.localStorage.setItem(AUTH_STORAGE_KEY, serializedSession);
  }
}

function renderApp(pathname: string) {
  window.history.pushState({}, '', pathname);

  render(
    <AuthProvider>
      <BrowserRouter>
        <AppRouter />
      </BrowserRouter>
    </AuthProvider>
  );
}

function createDeferred<T>() {
  let resolve!: (value: T) => void;
  let reject!: (reason?: unknown) => void;
  const promise = new Promise<T>((res, rej) => {
    resolve = res;
    reject = rej;
  });

  return { promise, resolve, reject };
}

beforeEach(() => {
  seedSession(null);
  loginMock.mockReset();
});

afterEach(() => {
  window.history.replaceState({}, '', originalPathname);
});

test('submits the login form and redirects teacher users to the admin landing page', async () => {
  const user = userEvent.setup();
  loginMock.mockResolvedValue({
    userId: 1,
    username: 'teacher1',
    role: 'teacher',
    token: 'token-value'
  });

  renderApp('/login');

  await user.type(screen.getByLabelText('Username'), 'teacher1');
  await user.type(screen.getByLabelText('Password'), '123456');
  await user.click(screen.getByRole('button', { name: 'Sign in' }));

  await waitFor(() => {
    expect(window.location.pathname).toBe('/admin/dashboard');
  });

  expect(loginMock).toHaveBeenCalledWith({
    username: 'teacher1',
    password: '123456'
  });
  expect(window.localStorage.getItem(AUTH_STORAGE_KEY)).toContain('"role":"teacher"');
});

test('shows an error message when login fails', async () => {
  const user = userEvent.setup();
  loginMock.mockRejectedValue(new Error('Invalid username or password'));

  renderApp('/login');

  await user.type(screen.getByLabelText('Username'), 'student1');
  await user.type(screen.getByLabelText('Password'), 'wrong-password');
  await user.click(screen.getByRole('button', { name: 'Sign in' }));

  expect(await screen.findByRole('alert')).toHaveTextContent('Invalid username or password');
  expect(window.location.pathname).toBe('/login');
});

test('disables the form while login is in flight', async () => {
  const user = userEvent.setup();
  const deferred = createDeferred<{
    userId: number;
    username: string;
    role: 'student';
    token: string;
  }>();
  loginMock.mockReturnValue(deferred.promise);

  renderApp('/login');

  await user.type(screen.getByLabelText('Username'), 'student1');
  await user.type(screen.getByLabelText('Password'), '123456');
  await user.click(screen.getByRole('button', { name: 'Sign in' }));

  expect(screen.getByLabelText('Username')).toBeDisabled();
  expect(screen.getByLabelText('Password')).toBeDisabled();
  expect(screen.getByRole('button', { name: 'Signing in...' })).toBeDisabled();

  deferred.resolve({
    userId: 7,
    username: 'student1',
    role: 'student',
    token: 'student-token'
  });

  await waitFor(() => {
    expect(window.location.pathname).toBe('/student/dashboard');
  });
});

test('redirects authenticated users away from the login route', async () => {
  seedSession(
    JSON.stringify({
      userId: 7,
      username: 'student1',
      role: 'student',
      token: 'student-token'
    })
  );

  renderApp('/login');

  await waitFor(() => {
    expect(window.location.pathname).toBe('/student/dashboard');
  });

  expect(screen.getByRole('heading', { name: 'Student portal' })).toBeInTheDocument();
});
