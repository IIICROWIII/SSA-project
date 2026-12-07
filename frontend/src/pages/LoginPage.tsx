import { useState, type FormEvent } from 'react';
import { Navigate, useNavigate } from 'react-router-dom';
import { api } from '../api';
import { useAuth } from '../auth/AuthContext';
import { ErrorBox, Loading } from '../components/ui';
import { useAsync } from '../utils/useAsync';

export default function LoginPage() {
  const { user, login } = useAuth();
  const navigate = useNavigate();
  const bootstrapState = useAsync(() => api.bootstrapState(), []);
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [name, setName] = useState('');
  const [error, setError] = useState<Error | null>(null);
  const [busy, setBusy] = useState(false);

  if (user) return <Navigate to="/board" replace />;

  async function signIn(e: FormEvent) {
    e.preventDefault(); setBusy(true); setError(null);
    try { await login(email.trim(), password); navigate('/board'); }
    catch (e) { setError(e as Error); }
    finally { setBusy(false); }
  }

  async function createFirstAdmin(e: FormEvent) {
    e.preventDefault(); setBusy(true); setError(null);
    try {
      await api.bootstrapAdmin({ name: name.trim(), email: email.trim(), password });
      await login(email.trim(), password);
      navigate('/board');
    } catch (e) { setError(e as Error); }
    finally { setBusy(false); }
  }

  const bootstrapping = bootstrapState.data?.required === true;
  return (
    <div className="login">
      <section className="login-hero">
        <div className="brand brand-large"><span className="brand-mark" aria-hidden>SF</span><strong>SurgiFlow</strong></div>
        <h1>Operating room scheduling without double bookings.</h1>
        <p>Plan surgery cases across rooms, staff and equipment. Every proposal is checked against hard rules, ranked with a clear explanation, and approved by a scheduler.</p>
        <ul className="hero-points"><li>Conflict-aware proposals with turnover buffers</li><li>Explainable scheduling options</li><li>Server-enforced roles and audit history</li></ul>
        <p className="hero-note">Decision support only. Use synthetic demo data.</p>
      </section>
      <section className="login-panel">
        <h2>{bootstrapping ? 'Initialize SurgiFlow' : 'Sign in'}</h2>
        <p className="muted">{bootstrapping ? 'Create the first administrator account. Passwords are stored as one-way hashes.' : 'Sign in with an account provisioned by the administrator.'}</p>
        {error && <ErrorBox error={error} />}
        {bootstrapState.loading && <Loading label="Checking account setup." />}
        {bootstrapState.error && <ErrorBox error={bootstrapState.error} onRetry={bootstrapState.reload} />}
        {bootstrapping ? (
          <form className="login-form" onSubmit={createFirstAdmin}>
            <label htmlFor="name">Administrator name</label>
            <input id="name" value={name} onChange={(e) => setName(e.target.value)} minLength={2} required />
            <label htmlFor="email">Email</label>
            <input id="email" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
            <label htmlFor="password">Password (12–72 characters, upper/lowercase, number, symbol)</label>
            <input id="password" type="password" value={password} onChange={(e) => setPassword(e.target.value)} minLength={12} maxLength={72} required />
            <button className="btn btn-primary" disabled={busy}>{busy ? 'Creating account…' : 'Create administrator'}</button>
          </form>
        ) : (
          <>
            <form className="login-form" onSubmit={signIn}>
              <label htmlFor="email">Email</label>
              <input id="email" type="email" autoComplete="username" placeholder="name@hospital.example" value={email} onChange={(e) => setEmail(e.target.value)} required />
              <label htmlFor="password">Password</label>
              <input id="password" type="password" autoComplete="current-password" value={password} onChange={(e) => setPassword(e.target.value)} required />
              <button className="btn btn-primary" disabled={busy || !email.trim() || !password}>{busy ? 'Signing in…' : 'Sign in'}</button>
            </form>
          </>
        )}
      </section>
    </div>
  );
}
