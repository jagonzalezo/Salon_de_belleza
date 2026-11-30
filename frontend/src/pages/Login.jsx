import React, { useState } from 'react';
import api from '../services/api';

export default function Login({ onGoToRegister }) {
  const [usuario, setUsuario] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [cargando, setCargando] = useState(false);

  const handleLogin = async (e) => {
    e.preventDefault();
    setError('');
    setCargando(true);

    try {
      const response = await api.post('/auth/login', { usuario, password });
      const { token, rol, idUsuario, usuario: usuarioLogueado } = response.data;
      const role = rol.replace('ROLE_', '');

      localStorage.setItem('token', token);
      localStorage.setItem('role', role);
      localStorage.setItem('idUsuario', String(idUsuario ?? ''));
      localStorage.setItem('usuario', usuarioLogueado ?? usuario);

      window.location.assign('/');
    } catch (err) {
      if (err.response?.status === 401) {
        setError('Usuario o contraseña incorrectos.');
      } else if (err.response?.status === 400) {
        setError('Completa usuario y contraseña.');
      } else {
        setError('No se pudo conectar con el servidor.');
      }
    } finally {
      setCargando(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card">
        <div className="auth-brand-mark"><i className="bi bi-scissors" aria-hidden="true" /></div>
        <p className="auth-eyebrow">GLAMOUR &amp; STYLE</p>
        <h1 className="auth-title">Tu momento de belleza</h1>
        <p className="auth-description">Ingresa para reservar tus servicios y descubrir nuestra tienda.</p>

        {error && (
          <div className="alert alert-danger" role="alert">
            {error}
          </div>
        )}

        <form onSubmit={handleLogin} className="auth-form">
          <div>
            <label className="form-label">
              Usuario
            </label>
            <input
              type="text"
              required
              autoComplete="username"
              value={usuario}
              onChange={(e) => setUsuario(e.target.value)}
              className="form-control"
              placeholder="admin"
            />
          </div>

          <div>
            <label className="form-label">
              Contraseña
            </label>
            <input
              type="password"
              required
              autoComplete="current-password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              className="form-control"
              placeholder="********"
            />
          </div>

          <button
            type="submit"
            disabled={cargando}
            className="btn btn-primary auth-submit"
          >
            {cargando ? 'Ingresando...' : 'Iniciar sesión'}
          </button>
        </form>

        <button
          type="button"
          onClick={onGoToRegister}
          className="auth-link"
        >
          ¿No tienes cuenta? Regístrate
        </button>
      </div>
    </div>
  );
}
