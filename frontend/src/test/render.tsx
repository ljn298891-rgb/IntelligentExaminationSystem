import type { ReactElement, ReactNode } from 'react';
import { render, type RenderOptions } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { AuthProvider, type AuthSession, AUTH_STORAGE_KEY } from '../shared/auth/AuthProvider';

interface RenderWithProvidersOptions extends Omit<RenderOptions, 'wrapper'> {
  route?: string;
  authSession?: AuthSession | null;
}

function seedAuthSession(session: AuthSession | null | undefined) {
  if (typeof window === 'undefined') {
    return;
  }

  if (!session) {
    window.localStorage.removeItem(AUTH_STORAGE_KEY);
    return;
  }

  window.localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(session));
}

function Providers({ children, route }: { children: ReactNode; route: string }) {
  return (
    <AuthProvider>
      <MemoryRouter initialEntries={[route]}>{children}</MemoryRouter>
    </AuthProvider>
  );
}

export function renderWithProviders(
  ui: ReactElement,
  { route = '/', authSession = null, ...options }: RenderWithProvidersOptions = {}
) {
  seedAuthSession(authSession);

  return render(ui, {
    wrapper: ({ children }) => <Providers route={route}>{children}</Providers>,
    ...options
  });
}
