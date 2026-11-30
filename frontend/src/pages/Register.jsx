import React, { useState } from 'react';
import api from '../services/api';

export default function Register({ onBackToLogin }) {
  const [form, setForm] = useState({
    nombres: '',
    apellidos: '',
    email: '',
    telefono: '',
    usuario: '',
    password: '',
  });
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [cargando, setCargando] = useState(false);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    setCargando(true);

    try {
      await api.post('/auth/register', form);
      setSuccess('Registro exitoso. Serás redirigido al inicio de sesión.');
      setTimeout(() => {
        onBackToLogin?.();
      }, 1200);
    } catch (err) {
      const mensaje = err.response?.data?.mensaje || 'No se pudo completar el registro.';
      setError(mensaje);
    } finally {
      setCargando(false);
    }
  };

  return (
    <div className="auth-page auth-page-register">
      <div className="auth-card auth-card-register">
        <div className="auth-brand-mark"><i className="bi bi-flower1" aria-hidden="true" /></div>
        <p className="auth-eyebrow">GLAMOUR &amp; STYLE</p>
        <h1 className="auth-title">Crea tu cuenta</h1>
        <p className="auth-description">Un espacio para tus citas, tus cuidados y tus productos favoritos.</p>

        {error && (
          <div className="alert alert-danger" role="alert">{error}</div>
        )}

        {success && (
          <div className="alert alert-success" role="status">{success}</div>
        )}

        <form onSubmit={handleSubmit} className="auth-form">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="form-label">Nombres</label>
              <input
                type="text"
                name="nombres"
                required
                value={form.nombres}
                onChange={handleChange}
                className="form-control"
              />
            </div>

            <div>
              <label className="form-label">Apellidos</label>
              <input
                type="text"
                name="apellidos"
                required
                value={form.apellidos}
                onChange={handleChange}
                className="form-control"
              />
            </div>
          </div>

          <div>
            <label className="form-label">Correo electrónico</label>
            <input
              type="email"
              name="email"
              required
              value={form.email}
              onChange={handleChange}
              className="form-control"
            />
          </div>

          <div>
            <label className="form-label">Teléfono</label>
            <input
              type="tel"
              name="telefono"
              required
              value={form.telefono}
              onChange={handleChange}
              className="form-control"
            />
          </div>

          <div>
            <label className="form-label">Usuario</label>
            <input
              type="text"
              name="usuario"
              required
              value={form.usuario}
              onChange={handleChange}
              className="form-control"
            />
          </div>

          <div>
            <label className="form-label">Contraseña</label>
            <input
              type="password"
              name="password"
              required
              minLength={6}
              value={form.password}
              onChange={handleChange}
              className="form-control"
            />
          </div>

          <button
            type="submit"
            disabled={cargando}
            className="btn btn-primary auth-submit"
          >
            {cargando ? 'Registrando...' : 'Registrarme'}
          </button>
        </form>

        <button
          type="button"
          onClick={onBackToLogin}
          className="auth-link"
        >
          ¿Ya tienes cuenta? Inicia sesión
        </button>
      </div>
    </div>
  );
}
