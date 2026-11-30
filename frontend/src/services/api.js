import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  headers: { 'Content-Type': 'application/json' },
});

api.interceptors.request.use((config) => {
  const esRutaAuth = config.url?.startsWith('/auth/');
  const token = localStorage.getItem('token');

  if (token && !esRutaAuth) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Si el token expira o es inválido, limpiar sesión y volver al login
api.interceptors.response.use(
  (response) => response,
  (error) => {
    const esRutaAuth = error.config?.url?.startsWith('/auth/');
    if (error.response?.status === 401 && !esRutaAuth) {
      localStorage.removeItem('token');
      localStorage.removeItem('role');
      window.location.reload();
    }
    return Promise.reject(error);
  }
);

export default api;