import { createContext, useContext, useMemo, useState } from 'react';
import client from '../api/client';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => JSON.parse(localStorage.getItem('eprs_user') || 'null'));
  const [loading, setLoading] = useState(false);

  async function login(email, password) {
    setLoading(true);
    try {
      const { data } = await client.post('/auth/login', { email, password });
      localStorage.setItem('eprs_token', data.token);
      localStorage.setItem('eprs_user', JSON.stringify(data.user));
      setUser(data.user);
    } finally {
      setLoading(false);
    }
  }

  async function register(payload) {
    setLoading(true);
    try {
      const { data } = await client.post('/auth/register', payload);
      localStorage.setItem('eprs_token', data.token);
      localStorage.setItem('eprs_user', JSON.stringify(data.user));
      setUser(data.user);
    } finally {
      setLoading(false);
    }
  }

  function logout() {
    localStorage.removeItem('eprs_token');
    localStorage.removeItem('eprs_user');
    setUser(null);
  }

  const value = useMemo(() => ({
    user,
    login,
    register,
    logout,
    loading,
    isAdmin: user?.role === 'ADMIN',
    canPerformQa: user?.role === 'ADMIN' || user?.role === 'PROVIDER_ORG'
  }), [user, loading]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export const useAuth = () => useContext(AuthContext);
