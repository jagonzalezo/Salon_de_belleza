import React from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import './App.css';
import Login from './pages/Login';
import Register from './pages/Register';
import AdminDashboard from './pages/admin/AdminDashboard';
import EstilistaDashboard from './pages/estilista/EstilistaDashboard';
import ClienteDashboard from './pages/cliente/ClienteDashboard';

function getStoredRole() {
  return localStorage.getItem('role')?.toUpperCase() ?? '';
}

function ProtectedRoute({ allowedRoles, children }) {
  const role = getStoredRole();

  if (!role) {
    return <Navigate to="/login" replace />;
  }

  if (!allowedRoles.includes(role)) {
    return <Navigate to="/" replace />;
  }

  return children;
}

function AppShell({ children, onLogout }) {
  const role = getStoredRole();

  return (
    <div className="min-vh-100 bg-gray-50 salon-shell">
      <header className="navbar salon-navbar">
        <div className="container-fluid salon-navbar-content">
          <a className="navbar-brand salon-brand" href="/" aria-label="Glamour & Style, inicio">
            <span className="salon-brand-mark"><i className="bi bi-scissors" aria-hidden="true" /></span>
            <span>
              <strong>Glamour &amp; Style</strong>
              <small>Salón de belleza</small>
            </span>
          </a>
          <div className="salon-account">
            <span className="salon-role"><i className="bi bi-person-circle" aria-hidden="true" /> {role}</span>
            <button
              onClick={onLogout}
              className="btn btn-primary salon-logout"
            >
              <i className="bi bi-box-arrow-right" aria-hidden="true" /> Cerrar sesión
            </button>
          </div>
        </div>
      </header>
      <main className="salon-main">{children}</main>
    </div>
  );
}

function DashboardByRole() {
  const role = getStoredRole();

  if (!role) {
    return <Navigate to="/login" replace />;
  }

  if (role.includes('ADMIN')) {
    return <AppShell onLogout={() => { localStorage.clear(); window.location.assign('/login'); }}><AdminDashboard /></AppShell>;
  }

  if (role.includes('ESTILISTA') || role.includes('EMPLEADO')) {
    return <AppShell onLogout={() => { localStorage.clear(); window.location.assign('/login'); }}><EstilistaDashboard /></AppShell>;
  }

  if (role.includes('CLIENTE')) {
    return <AppShell onLogout={() => { localStorage.clear(); window.location.assign('/login'); }}><ClienteDashboard /></AppShell>;
  }

  return <AppShell onLogout={() => { localStorage.clear(); window.location.assign('/login'); }}><div className="p-8 text-center text-red-600">Rol desconocido: {role}</div></AppShell>;
}

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route
          path="/login"
          element={
            getStoredRole() ? <Navigate to="/" replace /> : <Login onGoToRegister={() => window.location.assign('/register')} />
          }
        />
        <Route
          path="/register"
          element={
            getStoredRole() ? <Navigate to="/" replace /> : <Register onBackToLogin={() => window.location.assign('/login')} />
          }
        />

        <Route
          path="/"
          element={<DashboardByRole />}
        />

        <Route
          path="/admin"
          element={
            <ProtectedRoute allowedRoles={['ADMIN']}>
              <AppShell onLogout={() => { localStorage.clear(); window.location.assign('/login'); }}><AdminDashboard /></AppShell>
            </ProtectedRoute>
          }
        />

        <Route
          path="/estilista"
          element={
            <ProtectedRoute allowedRoles={['ADMIN', 'ESTILISTA', 'EMPLEADO']}>
              <AppShell onLogout={() => { localStorage.clear(); window.location.assign('/login'); }}><EstilistaDashboard /></AppShell>
            </ProtectedRoute>
          }
        />

        <Route
          path="/cliente"
          element={
            <ProtectedRoute allowedRoles={['ADMIN', 'CLIENTE']}>
              <AppShell onLogout={() => { localStorage.clear(); window.location.assign('/login'); }}><ClienteDashboard /></AppShell>
            </ProtectedRoute>
          }
        />

        <Route path="*" element={<Navigate to={getStoredRole() ? '/' : '/login'} replace />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;