import { createContext, useContext, useEffect, useState } from 'react';
import { authApi } from '../api/authApi';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try {
      const saved = localStorage.getItem('campus_user');
      return saved ? JSON.parse(saved) : null;
    } catch {
      return null;
    }
  });
  const [token, setToken] = useState(() => localStorage.getItem('campus_jwt_token'));
  const [initializing, setInitializing] = useState(Boolean(localStorage.getItem('campus_jwt_token')));

  useEffect(() => {
    if (!token) {
      setInitializing(false);
      return;
    }
    authApi
      .me()
      .then((profile) => {
        setUser(profile);
        localStorage.setItem('campus_user', JSON.stringify(profile));
      })
      .catch(() => {
        localStorage.removeItem('campus_jwt_token');
        localStorage.removeItem('campus_user');
        setToken(null);
        setUser(null);
      })
      .finally(() => setInitializing(false));
  }, [token]);

  const login = async (usernameOrEmail, password) => {
    const data = await authApi.login({ usernameOrEmail, password });
    localStorage.setItem('campus_jwt_token', data.accessToken);
    localStorage.setItem('campus_user', JSON.stringify(data.user));
    setToken(data.accessToken);
    setUser(data.user);
    return data.user;
  };

  const logout = () => {
    localStorage.removeItem('campus_jwt_token');
    localStorage.removeItem('campus_user');
    setToken(null);
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, token, initializing, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth must be used inside AuthProvider');
  }
  return ctx;
}
