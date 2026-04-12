import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { getLandingPathForRole } from '../../shared/api/auth';
import { useAuth } from '../../shared/auth/useAuth';

export function LoginPage() {
  const navigate = useNavigate();
  const { signIn } = useAuth();
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();

    setErrorMessage(null);
    setIsSubmitting(true);

    try {
      const session = await signIn({
        username: username.trim(),
        password
      });

      navigate(getLandingPathForRole(session.role), { replace: true });
    } catch (error) {
      setErrorMessage(error instanceof Error ? error.message : 'Unable to sign in right now.');
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <form
      onSubmit={handleSubmit}
      style={{
        display: 'grid',
        gap: '1.25rem'
      }}
    >
      <div style={{ display: 'grid', gap: '0.5rem' }}>
        <h2 style={{ margin: 0, fontSize: '1.5rem' }}>Sign in to continue</h2>
        <p style={{ margin: 0, color: 'var(--color-text-muted)', lineHeight: 1.6 }}>
          Use your administrator, teacher, or student account to enter the examination system.
        </p>
      </div>

      <label style={{ display: 'grid', gap: '0.5rem' }}>
        <span style={{ fontWeight: 700 }}>Username</span>
        <input
          aria-label="Username"
          autoComplete="username"
          disabled={isSubmitting}
          name="username"
          onChange={(event) => setUsername(event.target.value)}
          required
          style={inputStyle}
          type="text"
          value={username}
        />
      </label>

      <label style={{ display: 'grid', gap: '0.5rem' }}>
        <span style={{ fontWeight: 700 }}>Password</span>
        <input
          aria-label="Password"
          autoComplete="current-password"
          disabled={isSubmitting}
          name="password"
          onChange={(event) => setPassword(event.target.value)}
          required
          style={inputStyle}
          type="password"
          value={password}
        />
      </label>

      {errorMessage ? (
        <p
          role="alert"
          style={{
            margin: 0,
            padding: '0.875rem 1rem',
            borderRadius: 'var(--radius-md)',
            background: 'rgba(184, 92, 0, 0.08)',
            color: '#7a3d00',
            lineHeight: 1.5
          }}
        >
          {errorMessage}
        </p>
      ) : null}

      <button
        disabled={isSubmitting}
        style={{
          minHeight: '3rem',
          border: 'none',
          borderRadius: '999px',
          background: 'linear-gradient(135deg, var(--color-accent), #3f7bff)',
          color: '#fff',
          fontWeight: 800,
          cursor: isSubmitting ? 'progress' : 'pointer',
          boxShadow: '0 18px 36px rgba(31, 94, 255, 0.24)'
        }}
        type="submit"
      >
        {isSubmitting ? 'Signing in...' : 'Sign in'}
      </button>
    </form>
  );
}

const inputStyle = {
  minHeight: '3rem',
  padding: '0.875rem 1rem',
  border: '1px solid var(--color-border)',
  borderRadius: 'var(--radius-md)',
  background: 'rgba(255, 255, 255, 0.96)',
  color: 'var(--color-text)'
} satisfies React.CSSProperties;
