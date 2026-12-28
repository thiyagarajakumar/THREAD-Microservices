import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('thread_access_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config;
    if (error.response?.status === 401 && !originalRequest._retry) {
      const refreshToken = localStorage.getItem('thread_refresh_token');
      if (refreshToken && !originalRequest.url?.includes('/api/auth/')) {
        originalRequest._retry = true;
        try {
          const { data } = await axios.post(`${API_BASE_URL}/api/auth/refresh`, {
            refreshToken,
          });
          localStorage.setItem('thread_access_token', data.accessToken);
          if (data.refreshToken) {
            localStorage.setItem('thread_refresh_token', data.refreshToken);
          }
          originalRequest.headers.Authorization = `Bearer ${data.accessToken}`;
          return api(originalRequest);
        } catch {
          localStorage.removeItem('thread_access_token');
          localStorage.removeItem('thread_refresh_token');
          localStorage.removeItem('thread_user');
        }
      }
    }
    return Promise.reject(error);
  }
);

export default api;
export { API_BASE_URL };
