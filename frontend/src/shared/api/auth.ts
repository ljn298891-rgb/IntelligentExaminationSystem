import { apiRequest, type ApiResponse } from './client';

export type BackendRole = 'admin' | 'teacher' | 'student';

export interface LoginCredentials {
  username: string;
  password: string;
}

export interface LoginResponse {
  userId: number;
  username: string;
  role: BackendRole;
  token: string;
}

export interface AuthSession {
  userId: number;
  username: string;
  role: BackendRole;
  token: string;
}

export function normalizeRole(role: BackendRole | null | undefined) {
  if (role === 'student') {
    return 'student' as const;
  }

  if (role === 'admin' || role === 'teacher') {
    return 'admin' as const;
  }

  return null;
}

export function getLandingPathForRole(role: BackendRole | null | undefined) {
  if (!role) {
    return '/login';
  }

  return normalizeRole(role) === 'student' ? '/student/dashboard' : '/admin/dashboard';
}

export async function login(credentials: LoginCredentials): Promise<AuthSession> {
  const response = await apiRequest<ApiResponse<LoginResponse>>('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify(credentials),
    skipAuth: true
  });

  if (!response.success || !response.data) {
    throw new Error(response.message || 'Login failed');
  }

  return response.data;
}
