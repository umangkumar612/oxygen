import { Link, useNavigate } from 'react-router-dom';
import { useState } from 'react';
import { useAuth } from '../context/AuthContext';

export default function Login() {
  const { login, loading } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ email: 'admin@eprs.local', password: 'Password123!' });
  const [error, setError] = useState('');
  const [warnings, setWarnings] = useState({});

  async function submit(e) {
    e.preventDefault();
    const nextWarnings = validate(form);
    setWarnings(nextWarnings);
    if (Object.keys(nextWarnings).length > 0) {
      setError('Please fix the highlighted fields.');
      return;
    }
    try {
      setError('');
      setWarnings({});
      await login(form.email, form.password);
      navigate('/');
    } catch (error) {
      const message = error.response?.data?.message;
      setError(message || 'Invalid email or password.');
    }
  }

  return <AuthShell title="Sign in to EPRS">
    <form onSubmit={submit} className="space-y-4">
      {error && <p className="rounded-lg bg-red-50 p-3 text-sm text-red-700">{error}</p>}
      <FieldWarning message={warnings.email} />
      <input className={inputClass(warnings.email)} placeholder="Email" value={form.email} onChange={e => setForm({ ...form, email: e.target.value })} />
      <FieldWarning message={warnings.password} />
      <input className={inputClass(warnings.password)} type="password" placeholder="Password" value={form.password} onChange={e => setForm({ ...form, password: e.target.value })} />
      <button className="btn w-full" disabled={loading}>{loading ? 'Signing in...' : 'Login'}</button>
      <Link className="block text-center text-sm text-blue-600" to="/register">Create account</Link>
    </form>
  </AuthShell>;
}

export function AuthShell({ title, children }) {
  return <main className="grid min-h-screen place-items-center bg-gradient-to-br from-slate-950 to-blue-950 p-4">
    <section className="w-full max-w-md rounded-[2rem] border border-white/10 bg-white p-8 shadow-2xl">
      <h1 className="text-3xl font-bold text-slate-950">{title}</h1>
      <p className="mb-6 mt-2 text-slate-500">JWT-secured, tenant-aware clinical operations prototype.</p>
      {children}
    </section>
  </main>;
}

function validate(form) {
  const warnings = {};
  if (!form.email.trim()) warnings.email = 'Email is required.';
  else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) warnings.email = 'Enter a valid email address.';
  if (!form.password) warnings.password = 'Password is required.';
  return warnings;
}

function inputClass(hasWarning) {
  return hasWarning ? 'input border-red-400 focus:border-red-500 focus:ring-red-100' : 'input';
}

function FieldWarning({ message }) {
  return message ? <p className="text-sm text-red-600">{message}</p> : null;
}
