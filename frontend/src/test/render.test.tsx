import { screen } from '@testing-library/react';
import { useLocation } from 'react-router-dom';
import { expect, test } from 'vitest';
import { useAuth } from '../shared/auth/useAuth';
import { renderWithProviders } from './render';

function Probe() {
  const auth = useAuth();
  const location = useLocation();

  return (
    <div>
      <p>path={location.pathname}</p>
      <p>username={auth.session?.username ?? 'anonymous'}</p>
      <p>role={auth.role ?? 'none'}</p>
    </div>
  );
}

test('renderWithProviders injects auth session state and router location', () => {
  renderWithProviders(<Probe />, {
    route: '/student/dashboard',
    authSession: {
      userId: 7,
      username: 'student',
      role: 'student',
      token: 'token-7'
    }
  });

  expect(screen.getByText('path=/student/dashboard')).toBeInTheDocument();
  expect(screen.getByText('username=student')).toBeInTheDocument();
  expect(screen.getByText('role=student')).toBeInTheDocument();
});
