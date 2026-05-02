import { Link, useNavigate } from 'react-router-dom';
import { useEffect, useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { AuthShell } from './Login';
import client from '../api/client';

const MIN_PASSWORD_LENGTH = 8;

export default function Register() {
  const { register, loading } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ name: '', email: '', password: '', role: 'MEDICAL_PERSONNEL', organizationId: '', organizationName: '', profession: '' });
  const [error, setError] = useState('');
  const [warnings, setWarnings] = useState({});
  const [organizations, setOrganizations] = useState([]);
  const set = (key) => (e) => setForm({ ...form, [key]: e.target.value });

  useEffect(() => {
    client.get('/auth/organizations')
      .then(({ data }) => setOrganizations(data))
      .catch(() => setOrganizations([]));
  }, []);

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
      await register(form);
      navigate('/');
    } catch (err) {
      const apiWarnings = mapRegisterError(err);
      if (Object.keys(apiWarnings).length > 0) {
        setWarnings(apiWarnings);
        setError('Please fix the highlighted fields.');
        return;
      }
      setError(err.response?.data?.message || 'Unable to create account right now.');
    }
  }

  return <AuthShell title="Create EPRS account">
    <form onSubmit={submit} className="space-y-3">
      {error && <p className="rounded-lg bg-red-50 p-3 text-sm text-red-700">{error}</p>}
      <FieldWarning message={warnings.name} />
      <input required className={inputClass(warnings.name)} placeholder="Name" value={form.name} onChange={set('name')} />
      <FieldWarning message={warnings.email} />
      <input required className={inputClass(warnings.email)} placeholder="Email" value={form.email} onChange={set('email')} />
      <FieldWarning message={warnings.password} />
      <input required className={inputClass(warnings.password)} type="password" placeholder="Password" value={form.password} onChange={set('password')} />
      <select className="input" value={form.role} onChange={set('role')}><option value="ADMIN">Admin</option><option value="PROVIDER_ORG">Provider Organization</option><option value="MEDICAL_PERSONNEL">Medical Personnel</option></select>
      {form.role !== 'ADMIN' && <>
        <FieldWarning message={warnings.organizationId || warnings.organizationName} />
        <select className={inputClass(warnings.organizationId || warnings.organizationName)} value={form.organizationId} onChange={set('organizationId')}>
          <option value="">Create new organization</option>
          {organizations.map((organization) => <option key={organization.id} value={organization.id}>{organization.name}</option>)}
        </select>
        {!form.organizationId && <input className={inputClass(warnings.organizationName)} placeholder="Organization name" value={form.organizationName} onChange={set('organizationName')} />}
      </>}
      <input className="input" placeholder="Profession" value={form.profession} onChange={set('profession')} />
      <button className="btn w-full" disabled={loading}>{loading ? 'Creating account...' : 'Register'}</button>
      <Link className="block text-center text-sm text-blue-600" to="/login">Back to login</Link>
    </form>
  </AuthShell>;
}

function validate(form) {
  const warnings = {};
  if (!form.name.trim()) warnings.name = 'Name is required.';
  if (!form.email.trim()) warnings.email = 'Email is required.';
  else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) warnings.email = 'Enter a valid email address.';
  if (!form.password) warnings.password = 'Password is required.';
  else if (form.password.length < MIN_PASSWORD_LENGTH) warnings.password = `Password must be at least ${MIN_PASSWORD_LENGTH} characters.`;
  if (form.role !== 'ADMIN' && !form.organizationId && !form.organizationName.trim()) {
    warnings.organizationName = 'Choose an organization or enter a new organization name.';
  }
  return warnings;
}

function mapRegisterError(error) {
  const fields = error.response?.data?.fields;
  if (fields) {
    return Object.fromEntries(Object.entries(fields).map(([key, value]) => [key, humanizeFieldMessage(key, value)]));
  }
  const message = error.response?.data?.message || '';
  if (/already registered/i.test(message)) {
    return { email: 'This email is already registered. Try logging in instead.' };
  }
  return {};
}

function humanizeFieldMessage(field, message) {
  if (field === 'password' && /between 8/i.test(message)) {
    return `Password must be at least ${MIN_PASSWORD_LENGTH} characters.`;
  }
  return message;
}

function inputClass(hasWarning) {
  return hasWarning ? 'input border-red-400 focus:border-red-500 focus:ring-red-100' : 'input';
}

function FieldWarning({ message }) {
  return message ? <p className="text-sm text-red-600">{message}</p> : null;
}
