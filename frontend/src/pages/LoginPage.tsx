import { useState, type FormEvent } from 'react';
import { Navigate, useNavigate } from 'react-router-dom';
import { api } from '../api';
import { roleLabel, useAuth } from '../auth/AuthContext';
import { ErrorBox, Loading } from '../components/ui';
import { useAsync } from '../utils/useAsync';

export default function LoginPage() {
  const { user, login } = useAuth();
  const navigate = useNavigate();
  const demoUsers = useAsync(() => api.listDemoUsers(), []);
  const [email, setEmail] = useState('');
  const [error, setError] = useState<Error | null>(null);
  const [busy, setBusy] = useState(false);

  if (user) return <Navigate to="/board" replace />;

  async function signIn(address: string) {
    setBusy(true);
    setError(null);
    try {
      await login(address);
      navigate('/board');
    } catch (e) {
      setError(e as Error);
    } finally {
      setBusy(false);
    }
  }

  function onSubmit(e: FormEvent) {
    e.preventDefault();
    if (email.trim()) void signIn(email.trim());
  }

  return (
    <div className="login">
      <section className="login-hero">
        <div className="brand brand-large">
          <span className="brand-mark" aria-hidden>SF</span>
          <strong>SurgiFlow</strong>
        </div>
        <h1>Operating room scheduling without double bookings.</h1>
        <p>
          Plan surgery cases across rooms, staff and equipment. Every proposal is checked against hard rules,
          ranked with a clear explanation, and approved by a scheduler.
        </p>
        <ul className="hero-points">
          <li>Conflict-free proposals with turnover buffers</li>
          <li>Explainable ranking of every option</li>
          <li>Role-based approval and full audit history</li>
        </ul>
        <p className="hero-note">Decision support only. All patients, cases and staff in this demo are fictional.</p>
      </section>

      <section className="login-panel">
        <h2>Sign in</h2>
        <p className="muted">Choose a demo account to see the system from that role.</p>

        {error && <ErrorBox error={error} />}
        {demoUsers.loading && <Loading label="Loading accounts…" />}
        {demoUsers.error && <ErrorBox error={demoUsers.error} onRetry={demoUsers.reload} />}

        <div className="account-list">
          {demoUsers.data?.map((u) => (
            <button key={u.id} className="account" disabled={busy} onClick={() => signIn(u.email)}>
              <span className="avatar" aria-hidden>{u.name.replace('Dr. ', '').charAt(0)}</span>
              <span className="account-meta">
                <strong>{u.name}</strong>
                <small>{roleLabel[u.role]}</small>
              </span>
              <span className="account-arrow" aria-hidden>→</span>
            </button>
          ))}
        </div>

        <form className="login-form" onSubmit={onSubmit}>
          <label htmlFor="email">Or sign in with e-mail</label>
          <div className="row">
            <input id="email" type="email" placeholder="name@surgiflow.test" value={email} onChange={(e) => setEmail(e.target.value)} />
            <button className="btn btn-primary" disabled={busy || !email.trim()}>Sign in</button>
          </div>
        </form>
      </section>
    </div>
  );
}
