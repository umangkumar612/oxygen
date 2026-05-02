import { NavLink, Outlet } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

const nav = [
  ['/', 'Dashboard'],
  ['/patients', 'Patient Records'],
  ['/forms', 'Dynamic Forms'],
  ['/qa', 'QA Panel']
];

export default function AppLayout() {
  const { user, logout } = useAuth();
  return <div className="min-h-screen">
    <aside className="fixed inset-y-0 left-0 hidden w-72 bg-slate-950 p-6 text-white md:block">
      <h1 className="text-2xl font-bold tracking-tight">EPRS Command</h1>
      <p className="mt-1 text-sm text-slate-400">Electronic patient records and QA operations</p>
      <nav className="mt-8 space-y-2">
        {nav.map(([to, label]) => <NavLink key={to} to={to} className={({ isActive }) => `block rounded-lg px-3 py-2 ${isActive ? 'bg-blue-600' : 'hover:bg-slate-800'}`}>{label}</NavLink>)}
      </nav>
      <div className="mt-8 rounded-2xl border border-slate-800 bg-slate-900/70 p-4">
        <p className="text-xs uppercase tracking-[0.2em] text-slate-400">Role</p>
        <p className="mt-2 text-lg font-semibold">{user?.role?.replaceAll('_', ' ')}</p>
        <p className="mt-1 text-sm text-slate-400">{user?.organizationName || 'System-wide access'}</p>
      </div>
    </aside>
    <main className="md:ml-72">
      <header className="flex items-center justify-between border-b border-slate-200 bg-white/80 px-6 py-4 backdrop-blur">
        <div><p className="font-semibold">{user?.name}</p><p className="text-xs text-slate-500">{user?.profession || user?.role}</p></div>
        <button className="btn" onClick={logout}>Logout</button>
      </header>
      <section className="p-6"><Outlet /></section>
    </main>
  </div>;
}
