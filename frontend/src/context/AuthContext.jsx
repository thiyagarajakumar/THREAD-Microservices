import { createContext, useContext, useState, useEffect } from 'react';
import { authApi, userApi } from '../api/services';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem('thread_user');
    return saved ? JSON.parse(saved) : null;
  });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const token = localStorage.getItem('thread_access_token');
    if (!token) {
      setLoading(false);
      return;
    }
    authApi
      .me()
      .then(({ data }) => {
        setUser(data);
        localStorage.setItem('thread_user', JSON.stringify(data));
      })
      .catch(() => {
        localStorage.removeItem('thread_access_token');
        localStorage.removeItem('thread_refresh_token');
        localStorage.removeItem('thread_user');
        setUser(null);
      })
      .finally(() => setLoading(false));
  }, []);

  const login = async (email, password) => {
    const { data } = await authApi.login({ email, password });
    localStorage.setItem('thread_access_token', data.accessToken);
    localStorage.setItem('thread_refresh_token', data.refreshToken);
    const userObj = {
      id: data.userId,
      username: data.username || email.split('@')[0],
      email: data.email || email,
    };
    setUser(userObj);
    localStorage.setItem('thread_user', JSON.stringify(userObj));

    // Ensure profile exists in user-service
    if (userObj.id) {
      userApi
        .upsertProfile(userObj.id, {
          userId: userObj.id,
          username: userObj.username,
          displayName: userObj.username,
        })
        .catch(() => {});
    }
    return userObj;
  };

  const register = async (username, email, password) => {
    const { data } = await authApi.register({ username, email, password });
    return data;
  };

  const logout = async () => {
    const refreshToken = localStorage.getItem('thread_refresh_token');
    if (refreshToken) {
      await authApi.logout(refreshToken).catch(() => {});
    }
    localStorage.removeItem('thread_access_token');
    localStorage.removeItem('thread_refresh_token');
    localStorage.removeItem('thread_user');
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, loading, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
