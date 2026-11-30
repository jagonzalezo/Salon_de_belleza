import React, { useEffect, useState } from 'react';
import api from '../../services/api';

const normalizarNombreRol = (nombre) => {
  const rol = nombre?.trim().toUpperCase().replace(/^ROLE_/, '');
  if (rol === 'ADMINISTRADOR') return 'ADMIN';
  if (rol === 'EMPLEADO') return 'ESTILISTA';
  return rol;
};

const emptyUserForm = {
  idRol: '',
  nombres: '',
  apellidos: '',
  email: '',
  telefono: '',
  usuario: '',
  password: '',
  fotoPerfil: '',
};

const emptyProductForm = {
  nombre: '',
  descripcion: '',
  categoria: '',
  precio: '',
  stock: '',
  imagen: '',
  estado: true,
};

const formatMoney = (value) => Number(value ?? 0).toFixed(2);

const formatearHora = (hora) => {
  if (!hora) return '';
  const [horasTexto, minutosTexto] = hora.split(':');
  const horas = Number(horasTexto);
  const periodo = horas >= 12 ? 'PM' : 'AM';
  return `${horas % 12 || 12}:${minutosTexto || '00'} ${periodo}`;
};

export default function AdminDashboard() {
  const [tab, setTab] = useState('usuarios');
  const [usuarios, setUsuarios] = useState([]);
  const [roles, setRoles] = useState([]);
  const [citas, setCitas] = useState([]);
  const [productos, setProductos] = useState([]);
  const [citaDrafts, setCitaDrafts] = useState({});
  const [userForm, setUserForm] = useState(emptyUserForm);
  const [productForm, setProductForm] = useState(emptyProductForm);
  const [editingUserId, setEditingUserId] = useState(null);
  const [editingProductId, setEditingProductId] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const cargarDatos = async () => {
    try {
      const [usuariosRes, rolesRes, citasRes, productosRes] = await Promise.all([
        api.get('/usuarios'),
        api.get('/roles'),
        api.get('/citas'),
        api.get('/productos'),
      ]);

      setUsuarios(usuariosRes.data || []);
      setRoles(rolesRes.data || []);
      setUserForm((prev) => ({
        ...prev,
        idRol: prev.idRol || String(rolesRes.data?.find((rol) => rol.nombre === 'CLIENTE')?.idRol ?? ''),
      }));
      setCitas(citasRes.data || []);
      setProductos(productosRes.data || []);

      const nextDrafts = {};
      (citasRes.data || []).forEach((cita) => {
        nextDrafts[cita.idCita] = {
          idEstilista: cita.idEstilista ? String(cita.idEstilista) : '',
          estado: cita.estado,
          fecha: cita.fecha,
          hora: cita.hora,
          observaciones: cita.observaciones || '',
        };
      });
      setCitaDrafts(nextDrafts);
    } catch (err) {
      setError('No se pudieron cargar los datos del administrador.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    cargarDatos();
  }, []);

  const resetUserForm = () => {
    setUserForm({
      ...emptyUserForm,
      idRol: String(roles.find((rol) => rol.nombre === 'CLIENTE')?.idRol ?? ''),
    });
    setEditingUserId(null);
  };

  const resetProductForm = () => {
    setProductForm(emptyProductForm);
    setEditingProductId(null);
  };

  const handleUserSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');

    try {
      const payload = {
        idRol: Number(userForm.idRol),
        nombres: userForm.nombres.trim(),
        apellidos: userForm.apellidos.trim(),
        email: userForm.email.trim(),
        telefono: userForm.telefono.trim() || null,
        usuario: userForm.usuario.trim(),
        password: userForm.password || undefined,
        fotoPerfil: userForm.fotoPerfil.trim() || null,
      };

      if (!payload.nombres || !payload.apellidos || !payload.email || !payload.usuario) {
        setError('Completa los campos obligatorios del usuario.');
        return;
      }

      if (!Number.isInteger(payload.idRol) || payload.idRol < 1) {
        setError('Selecciona un rol válido.');
        return;
      }

      if (!editingUserId && (!payload.password || payload.password.length < 8)) {
        setError('La contraseña debe tener al menos 8 caracteres.');
        return;
      }

      if (editingUserId) {
        await api.put(`/usuarios/${editingUserId}`, payload);
        setSuccess('Usuario actualizado correctamente.');
      } else {
        await api.post('/usuarios', payload);
        setSuccess('Usuario creado correctamente.');
      }

      resetUserForm();
      await cargarDatos();
    } catch (err) {
      const mensaje = err.response?.data?.mensaje || 'No se pudo guardar el usuario.';
      setError(mensaje);
    }
  };

  const handleProductSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');

    try {
      const payload = {
        nombre: productForm.nombre.trim(),
        descripcion: productForm.descripcion.trim(),
        categoria: productForm.categoria.trim(),
        precio: Number(productForm.precio),
        stock: Number(productForm.stock),
        imagen: productForm.imagen.trim() || null,
        estado: productForm.estado,
      };

      if (!payload.nombre || !payload.categoria || Number.isNaN(payload.precio) || Number.isNaN(payload.stock)) {
        setError('Completa nombre, categoría, precio y stock del producto.');
        return;
      }

      if (editingProductId) {
        await api.put(`/productos/${editingProductId}`, payload);
        setSuccess('Producto actualizado correctamente.');
      } else {
        await api.post('/productos', payload);
        setSuccess('Producto agregado correctamente.');
      }

      resetProductForm();
      await cargarDatos();
    } catch (err) {
      const mensaje = err.response?.data?.mensaje || 'No se pudo guardar el producto.';
      setError(mensaje);
    }
  };

  const handleDeleteUser = async (id) => {
    if (!window.confirm('¿Deseas eliminar este usuario?')) return;
    setError('');
    setSuccess('');
    try {
      await api.delete(`/usuarios/${id}`);
      setSuccess('Usuario eliminado.');
      await cargarDatos();
    } catch (err) {
      setError(err.response?.data?.mensaje || 'No se pudo eliminar el usuario.');
    }
  };

  const handleDeleteProduct = async (id) => {
    if (!window.confirm('¿Deseas eliminar este producto?')) return;
    try {
      await api.delete(`/productos/${id}`);
      setSuccess('Producto eliminado.');
      await cargarDatos();
    } catch (err) {
      setError('No se pudo eliminar el producto.');
    }
  };

  const handleCitaChange = (idCita, campo, valor) => {
    setCitaDrafts((prev) => ({
      ...prev,
      [idCita]: {
        ...(prev[idCita] || {}),
        [campo]: valor,
      },
    }));
  };

  const handleCitaSave = async (idCita) => {
    setError('');
    setSuccess('');

    const draft = citaDrafts[idCita] || {};

    try {
      await api.put(`/citas/${idCita}`, {
        idEstilista: draft.idEstilista ? Number(draft.idEstilista) : null,
        estado: draft.estado,
        fecha: draft.fecha,
        hora: draft.hora,
        observaciones: draft.observaciones || null,
      });
      setSuccess('Cita actualizada correctamente.');
      await cargarDatos();
    } catch (err) {
      const mensaje = err.response?.data?.mensaje || 'No se pudo actualizar la cita.';
      setError(mensaje);
    }
  };

  const handleCancelCita = async (idCita) => {
    setError('');
    setSuccess('');

    try {
      await api.delete(`/citas/${idCita}`);
      setSuccess('Cita cancelada correctamente.');
      await cargarDatos();
    } catch (err) {
      setError('No se pudo cancelar la cita.');
    }
  };

  const handleDeleteCita = async (idCita) => {
    if (!window.confirm('¿Eliminar permanentemente esta cita? Esta acción no se puede deshacer.')) return;
    setError('');
    setSuccess('');

    try {
      await api.delete(`/citas/${idCita}/eliminar`);
      setSuccess('Cita eliminada permanentemente.');
      await cargarDatos();
    } catch (err) {
      setError(err.response?.data?.mensaje || 'No se pudo eliminar permanentemente la cita.');
    }
  };

  if (loading) {
    return <div className="p-8 text-gray-600">Cargando panel de administración...</div>;
  }

  return (
    <div className="salon-page space-y-6">
      <div>
        <p className="salon-eyebrow"><i className="bi bi-stars" aria-hidden="true" /> ESPACIO DE ADMINISTRACIÓN</p>
        <h1 className="text-3xl font-bold text-red-600">Panel de administrador</h1>
        <p className="mt-2 text-gray-700">Gestiona usuarios, citas e inventario del salón.</p>
      </div>

      {error && <div className="p-3 rounded bg-red-100 text-red-700 text-sm">{error}</div>}
      {success && <div className="p-3 rounded bg-green-100 text-green-700 text-sm">{success}</div>}

      <div className="flex flex-wrap gap-3">
        {['usuarios', 'citas', 'productos'].map((item) => (
          <button
            key={item}
            type="button"
            onClick={() => setTab(item)}
            className={`px-4 py-2 rounded-full font-medium ${tab === item ? 'bg-red-600 text-white' : 'bg-gray-200 text-gray-700'}`}
          >
            <i className={`bi ${item === 'usuarios' ? 'bi-people' : item === 'citas' ? 'bi-calendar-heart' : 'bi-bag-heart'}`} aria-hidden="true" />
            {' '}{item === 'usuarios' ? 'Usuarios' : item === 'citas' ? 'Citas' : 'Inventario'}
          </button>
        ))}
      </div>

      {tab === 'usuarios' && (
        <div className="grid xl:grid-cols-[420px_1fr] gap-6">
          <section className="bg-white rounded-xl shadow p-5">
            <h2 className="text-xl font-bold text-gray-800">{editingUserId ? 'Editar usuario' : 'Crear usuario'}</h2>
            <form onSubmit={handleUserSubmit} className="mt-4 space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700">Rol</label>
                <select
                  value={userForm.idRol}
                  onChange={(e) => setUserForm((prev) => ({ ...prev, idRol: e.target.value }))}
                  className="w-full px-3 py-2 mt-1 border rounded-md"
                >
                  <option value="">Selecciona un rol</option>
                  {roles.map((rol) => (
                    <option key={rol.idRol} value={String(rol.idRol)}>{rol.nombre}</option>
                  ))}
                </select>
              </div>

              <div className="grid md:grid-cols-2 gap-3">
                <input value={userForm.nombres} onChange={(e) => setUserForm((prev) => ({ ...prev, nombres: e.target.value }))} placeholder="Nombres" className="px-3 py-2 border rounded-md" />
                <input value={userForm.apellidos} onChange={(e) => setUserForm((prev) => ({ ...prev, apellidos: e.target.value }))} placeholder="Apellidos" className="px-3 py-2 border rounded-md" />
              </div>

              <input value={userForm.email} onChange={(e) => setUserForm((prev) => ({ ...prev, email: e.target.value }))} placeholder="Correo electrónico" type="email" className="w-full px-3 py-2 border rounded-md" />
              <input value={userForm.telefono} onChange={(e) => setUserForm((prev) => ({ ...prev, telefono: e.target.value }))} placeholder="Teléfono" className="w-full px-3 py-2 border rounded-md" />
              <input value={userForm.usuario} onChange={(e) => setUserForm((prev) => ({ ...prev, usuario: e.target.value }))} placeholder="Usuario" className="w-full px-3 py-2 border rounded-md" />
              <input value={userForm.password} onChange={(e) => setUserForm((prev) => ({ ...prev, password: e.target.value }))} placeholder={editingUserId ? 'Nueva contraseña (opcional)' : 'Contraseña'} type="password" className="w-full px-3 py-2 border rounded-md" />
              <input value={userForm.fotoPerfil} onChange={(e) => setUserForm((prev) => ({ ...prev, fotoPerfil: e.target.value }))} placeholder="URL de foto de perfil (opcional)" className="w-full px-3 py-2 border rounded-md" />

              <div className="flex gap-3">
                <button type="submit" className="flex-1 py-2 rounded-md bg-red-600 text-white hover:bg-red-700">
                  {editingUserId ? 'Guardar cambios' : 'Crear usuario'}
                </button>
                {editingUserId && (
                  <button type="button" onClick={resetUserForm} className="px-4 py-2 rounded-md bg-gray-200 text-gray-700">
                    Cancelar
                  </button>
                )}
              </div>
            </form>
          </section>

          <section className="bg-white rounded-xl shadow p-5">
            <h2 className="text-xl font-bold text-gray-800">Lista de usuarios</h2>
            <div className="mt-4 space-y-3">
              {usuarios.length ? usuarios.map((usuario) => (
                <div key={usuario.idUsuario} className="border rounded-lg p-4 bg-gray-50">
                  <div className="flex justify-between gap-3 flex-wrap">
                    <div>
                      <div className="flex items-center gap-3">
                        {usuario.fotoPerfil ? (
                          <img src={usuario.fotoPerfil} alt="" className="rounded-circle" style={{ width: 42, height: 42, objectFit: 'cover' }} />
                        ) : (
                          <div className="rounded-circle bg-gray-200 d-flex align-items-center justify-content-center" style={{ width: 42, height: 42 }}>
                            <i className="bi bi-person" />
                          </div>
                        )}
                        <p className="font-semibold text-gray-800">{usuario.nombres} {usuario.apellidos}</p>
                      </div>
                      <p className="text-sm text-gray-600">@{usuario.usuario} · {usuario.email}</p>
                    </div>
                    <span className={`px-2 py-1 rounded-full text-xs ${normalizarNombreRol(usuario.nombreRol) === 'ADMIN' ? 'bg-red-100 text-red-700' : normalizarNombreRol(usuario.nombreRol) === 'ESTILISTA' ? 'bg-yellow-100 text-yellow-700' : 'bg-green-100 text-green-700'}`}>
                      {normalizarNombreRol(usuario.nombreRol)}
                    </span>
                  </div>
                  <div className="mt-3 flex gap-2">
                    <button
                      type="button"
                      onClick={() => {
                        setEditingUserId(usuario.idUsuario);
                        setUserForm({
                          idRol: String(
                            roles.find((rol) => rol.nombre === normalizarNombreRol(usuario.nombreRol))?.idRol ?? ''
                          ),
                          nombres: usuario.nombres,
                          apellidos: usuario.apellidos,
                          email: usuario.email,
                          telefono: usuario.telefono || '',
                          usuario: usuario.usuario,
                          password: '',
                          fotoPerfil: usuario.fotoPerfil || '',
                        });
                        setTab('usuarios');
                      }}
                      className="px-3 py-1 text-sm rounded bg-gray-200 text-gray-700"
                    >
                      Editar
                    </button>
                    <button type="button" onClick={() => handleDeleteUser(usuario.idUsuario)} className="px-3 py-1 text-sm rounded bg-red-100 text-red-700">
                      Eliminar
                    </button>
                  </div>
                </div>
              )) : <p className="text-gray-500">No hay usuarios registrados.</p>}
            </div>
          </section>
        </div>
      )}

      {tab === 'citas' && (
        <section className="bg-white rounded-xl shadow p-5">
          <h2 className="text-xl font-bold text-gray-800">Administrar citas</h2>
          <div className="mt-4 space-y-4">
            {citas.length ? citas.map((cita) => (
              <div key={cita.idCita} className="border rounded-lg p-4 bg-gray-50">
                <div className="flex justify-between gap-3 flex-wrap">
                  <div>
                    <p className="font-semibold text-gray-800">{cita.nombreCliente} · {cita.nombreServicio}</p>
                    <p className="text-sm text-gray-600">{cita.fecha} · {formatearHora(cita.hora)}</p>
                  </div>
                  <span className={`px-2 py-1 rounded-full text-xs ${cita.estado === 'CANCELADA' ? 'bg-red-100 text-red-700' : cita.estado === 'ATENDIDA' ? 'bg-green-100 text-green-700' : cita.estado === 'CONFIRMADA' ? 'bg-blue-100 text-blue-700' : 'bg-yellow-100 text-yellow-700'}`}>
                    {cita.estado}
                  </span>
                </div>

                <div className="mt-4 grid md:grid-cols-4 gap-3">
                  <select
                    value={citaDrafts[cita.idCita]?.idEstilista ?? (cita.idEstilista ? String(cita.idEstilista) : '')}
                    onChange={(e) => handleCitaChange(cita.idCita, 'idEstilista', e.target.value)}
                    className="px-3 py-2 border rounded-md"
                  >
                    {!cita.idEstilista && <option value="">Selecciona un estilista</option>}
                    {usuarios
                      .filter((usuario) =>
                        usuario.nombreRol === 'ESTILISTA' && (usuario.estado || usuario.idUsuario === cita.idEstilista)
                      )
                      .map((estilista) => (
                        <option key={estilista.idUsuario} value={String(estilista.idUsuario)}>
                          {estilista.nombres} {estilista.apellidos}{estilista.estado ? '' : ' (inactivo)'}
                        </option>
                      ))}
                  </select>

                  <select
                    value={citaDrafts[cita.idCita]?.estado ?? cita.estado}
                    onChange={(e) => handleCitaChange(cita.idCita, 'estado', e.target.value)}
                    className="px-3 py-2 border rounded-md"
                  >
                    <option value="PENDIENTE">PENDIENTE</option>
                    <option value="CONFIRMADA">CONFIRMADA</option>
                    <option value="ATENDIDA">ATENDIDA</option>
                    <option value="CANCELADA">CANCELADA</option>
                  </select>

                  <input
                    type="date"
                    value={citaDrafts[cita.idCita]?.fecha ?? cita.fecha}
                    onChange={(e) => handleCitaChange(cita.idCita, 'fecha', e.target.value)}
                    className="px-3 py-2 border rounded-md"
                  />

                  <input
                    type="time"
                    value={citaDrafts[cita.idCita]?.hora ?? cita.hora}
                    onChange={(e) => handleCitaChange(cita.idCita, 'hora', e.target.value)}
                    className="px-3 py-2 border rounded-md"
                  />
                </div>

                <textarea
                  value={citaDrafts[cita.idCita]?.observaciones ?? cita.observaciones ?? ''}
                  onChange={(e) => handleCitaChange(cita.idCita, 'observaciones', e.target.value)}
                  rows="2"
                  placeholder="Observaciones"
                  className="mt-3 w-full px-3 py-2 border rounded-md"
                />

                <div className="mt-3 flex gap-2">
                  <button type="button" onClick={() => handleCitaSave(cita.idCita)} className="px-3 py-1 text-sm rounded bg-red-600 text-white">
                    Guardar
                  </button>
                  <button type="button" onClick={() => handleCancelCita(cita.idCita)} className="px-3 py-1 text-sm rounded bg-red-100 text-red-700">
                    Cancelar
                  </button>
                  <button type="button" onClick={() => handleDeleteCita(cita.idCita)} className="px-3 py-1 text-sm rounded bg-gray-200 text-gray-700">
                    Eliminar cita
                  </button>
                </div>
              </div>
            )) : <p className="text-gray-500">No hay citas registradas.</p>}
          </div>
        </section>
      )}

      {tab === 'productos' && (
        <div className="grid xl:grid-cols-[420px_1fr] gap-6">
          <section className="bg-white rounded-xl shadow p-5">
            <h2 className="text-xl font-bold text-gray-800">{editingProductId ? 'Editar producto' : 'Agregar producto'}</h2>
            <form onSubmit={handleProductSubmit} className="mt-4 space-y-4">
              <input value={productForm.nombre} onChange={(e) => setProductForm((prev) => ({ ...prev, nombre: e.target.value }))} placeholder="Nombre del producto" className="w-full px-3 py-2 border rounded-md" />
              <textarea value={productForm.descripcion} onChange={(e) => setProductForm((prev) => ({ ...prev, descripcion: e.target.value }))} rows="3" placeholder="Descripción" className="w-full px-3 py-2 border rounded-md" />
              <input value={productForm.categoria} onChange={(e) => setProductForm((prev) => ({ ...prev, categoria: e.target.value }))} placeholder="Categoría" className="w-full px-3 py-2 border rounded-md" />
              <div className="grid md:grid-cols-2 gap-3">
                <input value={productForm.precio} onChange={(e) => setProductForm((prev) => ({ ...prev, precio: e.target.value }))} placeholder="Precio" type="number" step="0.01" min="0" className="px-3 py-2 border rounded-md" />
                <input value={productForm.stock} onChange={(e) => setProductForm((prev) => ({ ...prev, stock: e.target.value }))} placeholder="Stock" type="number" min="0" className="px-3 py-2 border rounded-md" />
              </div>
              <input value={productForm.imagen} onChange={(e) => setProductForm((prev) => ({ ...prev, imagen: e.target.value }))} placeholder="URL de imagen" className="w-full px-3 py-2 border rounded-md" />
              <label className="flex items-center gap-2 text-sm text-gray-700">
                <input type="checkbox" checked={productForm.estado} onChange={(e) => setProductForm((prev) => ({ ...prev, estado: e.target.checked }))} />
                Producto activo
              </label>

              <div className="flex gap-3">
                <button type="submit" className="flex-1 py-2 rounded-md bg-red-600 text-white hover:bg-red-700">
                  {editingProductId ? 'Guardar cambios' : 'Agregar producto'}
                </button>
                {editingProductId && (
                  <button type="button" onClick={resetProductForm} className="px-4 py-2 rounded-md bg-gray-200 text-gray-700">
                    Cancelar
                  </button>
                )}
              </div>
            </form>
          </section>

          <section className="bg-white rounded-xl shadow p-5">
            <h2 className="text-xl font-bold text-gray-800">Inventario actual</h2>
            <div className="mt-4 space-y-3">
              {productos.length ? productos.map((producto) => (
                <div key={producto.idProducto} className="border rounded-lg p-4 bg-gray-50">
                  <div className="flex justify-between gap-3 flex-wrap">
                    <div>
                      <p className="font-semibold text-gray-800">{producto.nombre}</p>
                      <p className="text-sm text-gray-600">{producto.categoria}</p>
                    </div>
                    <span className="font-bold text-green-600">${formatMoney(producto.precio)}</span>
                  </div>
                  <div className="mt-2 flex justify-between text-sm text-gray-600">
                    <span>Stock: {producto.stock}</span>
                    <span>{producto.estado ? 'Activo' : 'Inactivo'}</span>
                  </div>
                  <div className="mt-3 flex gap-2">
                    <button
                      type="button"
                      onClick={() => {
                        setEditingProductId(producto.idProducto);
                        setProductForm({
                          nombre: producto.nombre,
                          descripcion: producto.descripcion || '',
                          categoria: producto.categoria,
                          precio: producto.precio,
                          stock: producto.stock,
                          imagen: producto.imagen || '',
                          estado: producto.estado,
                        });
                        setTab('productos');
                      }}
                      className="px-3 py-1 text-sm rounded bg-gray-200 text-gray-700"
                    >
                      Editar
                    </button>
                    <button type="button" onClick={() => handleDeleteProduct(producto.idProducto)} className="px-3 py-1 text-sm rounded bg-red-100 text-red-700">
                      Eliminar
                    </button>
                  </div>
                </div>
              )) : <p className="text-gray-500">No hay productos en inventario.</p>}
            </div>
          </section>
        </div>
      )}
    </div>
  );
}