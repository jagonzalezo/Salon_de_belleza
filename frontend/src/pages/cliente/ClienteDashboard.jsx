import React, { useEffect, useMemo, useState } from 'react';
import api from '../../services/api';
import { obtenerMensajeErrorFoto, prepararFotoPerfil } from '../../utils/fotoPerfil';

const CATEGORIAS_DEFAULT = ['Cabello', 'Manos', 'Pies'];

const formatearHora = (hora) => {
  if (!hora) return '';
  const [horasTexto, minutosTexto] = hora.split(':');
  const horas = Number(horasTexto);
  const minutos = minutosTexto || '00';
  const periodo = horas >= 12 ? 'PM' : 'AM';
  const horas12 = horas % 12 || 12;
  return `${horas12}:${minutos} ${periodo}`;
};

const leerCarritoGuardado = () => {
  try {
    const guardado = localStorage.getItem('glamour-carrito');
    return guardado ? JSON.parse(guardado) : [];
  } catch (error) {
    return [];
  }
};

export default function ClienteDashboard() {
  const [categorias, setCategorias] = useState([]);
  const [servicios, setServicios] = useState([]);
  const [citas, setCitas] = useState([]);
  const [productos, setProductos] = useState([]);
  const [carrito, setCarrito] = useState(leerCarritoGuardado());
  const [metodoPago, setMetodoPago] = useState('tarjeta');
  const [compraRealizada, setCompraRealizada] = useState(null);
  const [vista, setVista] = useState('servicios');
  const [categoriaActual, setCategoriaActual] = useState('Cabello');
  const [servicioSeleccionado, setServicioSeleccionado] = useState(null);
  const [form, setForm] = useState({ fecha: '', hora: '', observaciones: '' });
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [loading, setLoading] = useState(true);
  const [perfil, setPerfil] = useState(null);

  const clienteId = Number(localStorage.getItem('idUsuario') || 0);

  useEffect(() => {
    localStorage.setItem('glamour-carrito', JSON.stringify(carrito));
  }, [carrito]);

  useEffect(() => {
    const cargarDatos = async () => {
      try {
        const [categoriasRes, serviciosRes, citasRes, productosRes, perfilRes] = await Promise.all([
          api.get('/categorias'),
          api.get('/servicios'),
          api.get(`/citas/cliente/${clienteId}`),
          api.get('/productos'),
          api.get(`/usuarios/${clienteId}`),
        ]);

        const categoriasData = categoriasRes.data.length ? categoriasRes.data : CATEGORIAS_DEFAULT.map((nombre, index) => ({
          idCategoria: index + 1,
          nombre,
          descripcion: `Servicios de ${nombre.toLowerCase()}`,
          estado: true,
        }));

        setCategorias(categoriasData);
        setServicios(serviciosRes.data || []);
        setCitas(citasRes.data || []);
        setProductos((productosRes.data || []).filter((producto) => producto.estado !== false));
        setPerfil(perfilRes.data);

        const primeraCategoria = categoriasData[0]?.nombre || 'Cabello';
        setCategoriaActual(primeraCategoria);
      } catch (err) {
        setError('No se pudieron cargar los servicios ni la tienda.');
      } finally {
        setLoading(false);
      }
    };

    if (clienteId) {
      cargarDatos();
    } else {
      setLoading(false);
      setError('No se encontró el usuario actual.');
    }
  }, [clienteId]);

  const serviciosFiltrados = useMemo(() => {
    const categoriaSeleccionada = categorias.find((cat) => cat.nombre === categoriaActual);
    const idCategoria = categoriaSeleccionada?.idCategoria;
    return servicios.filter((servicio) => servicio.idCategoria === idCategoria || servicio.nombreCategoria === categoriaActual);
  }, [categoriaActual, categorias, servicios]);

  useEffect(() => {
    if (serviciosFiltrados.length) {
      setServicioSeleccionado(serviciosFiltrados[0]);
    } else {
      setServicioSeleccionado(null);
    }
  }, [serviciosFiltrados]);

  const agregarAlCarrito = (producto) => {
    setError('');
    if (Number(producto.stock) <= 0) {
      setError('Este producto no tiene existencias disponibles.');
      return;
    }
    setCarrito((prev) => {
      const existente = prev.find((item) => item.idProducto === producto.idProducto);
      if (existente) {
        if (existente.cantidad >= Number(producto.stock)) {
          setError(`Solo quedan ${producto.stock} unidades disponibles.`);
          return prev;
        }
        return prev.map((item) =>
          item.idProducto === producto.idProducto ? { ...item, cantidad: item.cantidad + 1 } : item
        );
      }
      return [...prev, { ...producto, cantidad: 1 }];
    });
  };

  const cambiarCantidad = (idProducto, delta) => {
    setCarrito((prev) =>
      prev
        .map((item) =>
          item.idProducto === idProducto
            ? { ...item, cantidad: Math.max(0, item.cantidad + delta) }
            : item
        )
        .filter((item) => item.cantidad > 0)
    );
  };

  const subtotal = useMemo(
    () => carrito.reduce((total, item) => total + Number(item.precio) * item.cantidad, 0),
    [carrito]
  );

  const handleBooking = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');

    if (!servicioSeleccionado) {
      setError('Selecciona un servicio.');
      return;
    }

    try {
      await api.post('/citas', {
        idCliente: clienteId,
        idServicio: servicioSeleccionado.idServicio,
        fecha: form.fecha,
        hora: form.hora,
        observaciones: form.observaciones,
      });

      setSuccess('Cita agendada correctamente.');
      setForm({ fecha: '', hora: '', observaciones: '' });

      const citasActualizadas = await api.get(`/citas/cliente/${clienteId}`);
      setCitas(citasActualizadas.data || []);
    } catch (err) {
      const mensaje = err.response?.data?.mensaje || err.response?.data?.error || 'No se pudo agendar la cita.';
      setError(mensaje);
    }
  };

  const handleCheckout = async (e) => {
    e.preventDefault();
    setError('');

    if (!carrito.length) {
      setError('Agrega productos antes de pagar.');
      return;
    }

    try {
      const response = await api.post('/pedidos/comprar', {
        idCliente: clienteId,
        metodoPago,
        items: carrito.map((item) => ({
          idProducto: item.idProducto,
          cantidad: item.cantidad,
        })),
      });
      setCompraRealizada({
        numeroPedido: response.data.numeroPedido,
        referencia: response.data.referencia,
        metodoPago: response.data.metodoPago,
        total: response.data.total,
        items: carrito,
      });
      setCarrito([]);
      setMetodoPago('tarjeta');
      const productosActualizados = await api.get('/productos');
      setProductos((productosActualizados.data || []).filter((producto) => producto.estado !== false));
    } catch (err) {
      setError(err.response?.data?.mensaje || 'No se pudo completar la compra.');
    }
  };

  const cambiarFoto = async (event) => {
    const input = event.currentTarget;
    const archivo = event.target.files?.[0];
    if (!archivo) return;

    input.value = '';
    setError('');
    setSuccess('');

    let fotoPerfil;
    try {
      fotoPerfil = await prepararFotoPerfil(archivo);
    } catch (err) {
      setError(err.message);
      return;
    }

    try {
      const response = await api.patch(`/usuarios/${clienteId}/foto`, { fotoPerfil });
      setPerfil(response.data);
      setSuccess('Foto de perfil actualizada.');
    } catch (err) {
      setError(obtenerMensajeErrorFoto(err));
    }
  };

  const generarFacturaPdf = () => {
    if (!compraRealizada) return;
    const filas = compraRealizada.items
      .map((item) => `<tr><td>${item.nombre}</td><td>${item.cantidad}</td><td>$${Number(item.precio).toFixed(2)}</td><td>$${(Number(item.precio) * item.cantidad).toFixed(2)}</td></tr>`)
      .join('');
    const ventana = window.open('', '_blank', 'width=900,height=700');
    if (!ventana) return;
    ventana.document.write(`
      <html><head><title>Factura Glamour & Style</title>
      <style>body{font-family:Arial;padding:40px;color:#222}table{width:100%;border-collapse:collapse}th,td{border:1px solid #ccc;padding:8px;text-align:left}th{background:#f2f2f2}.total{text-align:right;font-size:20px;margin-top:20px}@media print{button{display:none}}</style>
      </head><body>
      <h1>Glamour &amp; Style</h1><h2>Factura electrónica simulada</h2>
      <p><strong>Pedido:</strong> #${compraRealizada.numeroPedido}</p><p><strong>Referencia:</strong> ${compraRealizada.referencia}</p><p><strong>Método de pago:</strong> ${compraRealizada.metodoPago}</p>
      <table><thead><tr><th>Producto</th><th>Cantidad</th><th>Precio</th><th>Importe</th></tr></thead><tbody>${filas}</tbody></table>
      <p class="total"><strong>Total: $${Number(compraRealizada.total).toFixed(2)}</strong></p>
      <button onclick="window.print()">Guardar como PDF</button>
      </body></html>`);
    ventana.document.close();
  };

  if (loading) {
    return <div className="p-8 text-gray-600">Cargando servicios y tienda...</div>;
  }

  return (
    <div className="salon-page space-y-8">
      <div>
        <p className="salon-eyebrow"><i className="bi bi-stars" aria-hidden="true" /> TU EXPERIENCIA DE BELLEZA</p>
        <div className="flex items-center gap-4">
          {perfil?.fotoPerfil ? (
            <img src={perfil.fotoPerfil} alt="Foto de perfil" className="rounded-circle" style={{ width: 72, height: 72, objectFit: 'cover' }} />
          ) : (
            <div className="rounded-circle bg-green-100 text-green-700 d-flex align-items-center justify-content-center" style={{ width: 72, height: 72 }}>
              <i className="bi bi-person-fill fs-3" />
            </div>
          )}
          <div>
            <h1 className="text-3xl font-bold text-green-600">Hola, {perfil ? `${perfil.nombres} ${perfil.apellidos}` : 'bienvenida'}</h1>
            <label className="btn btn-sm btn-outline-success mt-2 mb-0">
              <i className="bi bi-camera" /> Cambiar foto
              <input type="file" accept="image/*" onChange={cambiarFoto} className="d-none" />
            </label>
          </div>
        </div>
        <p className="mt-2 text-gray-700">Agenda tus citas y compra tus productos favoritos.</p>
      </div>

      <div className="flex flex-wrap gap-3">
        <button
          type="button"
          onClick={() => setVista('servicios')}
          className={`px-4 py-2 rounded-full font-medium ${vista === 'servicios' ? 'bg-green-600 text-white' : 'bg-gray-200 text-gray-700'}`}
        >
          <i className="bi bi-scissors" aria-hidden="true" /> Servicios
        </button>
        <button
          type="button"
          onClick={() => setVista('tienda')}
          className={`px-4 py-2 rounded-full font-medium ${vista === 'tienda' ? 'bg-green-600 text-white' : 'bg-gray-200 text-gray-700'}`}
        >
          <i className="bi bi-bag-heart" aria-hidden="true" /> Tienda
        </button>
      </div>

      {vista === 'servicios' && (
        <>
          <div className="grid grid-cols-1 xl:grid-cols-[1.5fr_1fr] gap-6">
            <section className="bg-white rounded-xl shadow p-5">
              <div className="flex gap-3 flex-wrap mb-5">
                {categorias.map((categoria) => (
                  <button
                    key={categoria.idCategoria || categoria.nombre}
                    type="button"
                    onClick={() => setCategoriaActual(categoria.nombre)}
                    className={`px-4 py-2 rounded-full font-medium ${categoriaActual === categoria.nombre ? 'bg-green-600 text-white' : 'bg-gray-100 text-gray-700'}`}
                  >
                    {categoria.nombre}
                  </button>
                ))}
              </div>

              <div className="grid gap-4 md:grid-cols-2">
                {serviciosFiltrados.length ? (
                  serviciosFiltrados.map((servicio) => (
                    <button
                      key={servicio.idServicio}
                      type="button"
                      onClick={() => setServicioSeleccionado(servicio)}
                      className={`text-left border rounded-xl p-4 transition ${servicioSeleccionado?.idServicio === servicio.idServicio ? 'border-green-500 bg-green-50' : 'border-gray-200 hover:border-green-300'}`}
                    >
                      <div className="flex justify-between items-center">
                        <h3 className="font-bold text-lg text-gray-800">{servicio.nombre}</h3>
                        <span className="text-green-600 font-semibold">${Number(servicio.precio).toFixed(2)}</span>
                      </div>
                      <p className="mt-2 text-sm text-gray-600">{servicio.descripcion || 'Servicio disponible'}</p>
                      <p className="mt-3 text-xs text-gray-500">Duración: {servicio.duracionMinutos} min</p>
                    </button>
                  ))
                ) : (
                  <div className="col-span-full text-gray-500 py-6">No hay servicios disponibles para esta categoría.</div>
                )}
              </div>
            </section>

            <aside className="bg-white rounded-xl shadow p-5">
              <h2 className="text-xl font-bold text-gray-800"><i className="bi bi-calendar-heart salon-heading-icon" aria-hidden="true" /> Agendar cita</h2>

              {error && <div className="mt-3 p-3 text-sm text-red-700 bg-red-100 rounded">{error}</div>}
              {success && <div className="mt-3 p-3 text-sm text-green-700 bg-green-100 rounded">{success}</div>}

              <form onSubmit={handleBooking} className="mt-4 space-y-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700">Servicio</label>
                  <div className="mt-1 px-3 py-2 border rounded-md bg-gray-50 text-gray-700">
                    {servicioSeleccionado ? servicioSeleccionado.nombre : 'Selecciona un servicio'}
                  </div>
                </div>

                <div>
                  <label className="block text-sm font-medium text-gray-700">Fecha</label>
                  <input
                    type="date"
                    value={form.fecha}
                    onChange={(e) => setForm((prev) => ({ ...prev, fecha: e.target.value }))}
                    required
                    className="w-full px-3 py-2 mt-1 border rounded-md"
                  />
                </div>

                <div>
                  <label className="block text-sm font-medium text-gray-700">Hora</label>
                  <input
                    type="time"
                    value={form.hora}
                    onChange={(e) => setForm((prev) => ({ ...prev, hora: e.target.value }))}
                    required
                    className="w-full px-3 py-2 mt-1 border rounded-md"
                  />
                </div>

                <div>
                  <label className="block text-sm font-medium text-gray-700">Observaciones</label>
                  <textarea
                    value={form.observaciones}
                    onChange={(e) => setForm((prev) => ({ ...prev, observaciones: e.target.value }))}
                    rows="3"
                    className="w-full px-3 py-2 mt-1 border rounded-md"
                    placeholder="Menciona detalles o preferencias"
                  />
                </div>

                <button type="submit" className="w-full py-2 bg-green-600 text-white rounded-md hover:bg-green-700 transition">
                  Confirmar cita
                </button>
              </form>
            </aside>
          </div>

          <section className="bg-white rounded-xl shadow p-5">
            <h2 className="text-xl font-bold text-gray-800"><i className="bi bi-calendar-check salon-heading-icon" aria-hidden="true" /> Mis citas</h2>
            <div className="mt-4 space-y-3">
              {citas.length ? (
                citas.map((cita) => (
                  <div key={cita.idCita} className="border rounded-lg p-3 bg-gray-50">
                    <div className="flex justify-between items-center gap-3 flex-wrap">
                      <div>
                        <p className="font-semibold text-gray-800">{cita.nombreServicio}</p>
                        <p className="text-sm text-gray-600">{cita.fecha} · {formatearHora(cita.hora)}</p>
                      </div>
                      <span className="px-2 py-1 rounded-full text-xs bg-yellow-100 text-yellow-700">{cita.estado}</span>
                    </div>
                    {cita.observaciones && <p className="mt-2 text-sm text-gray-600">Observaciones: {cita.observaciones}</p>}
                  </div>
                ))
              ) : (
                <p className="text-gray-500">Todavía no tienes citas agendadas.</p>
              )}
            </div>
          </section>
        </>
      )}

      {vista === 'tienda' && (
        <div className="grid grid-cols-1 xl:grid-cols-[1.8fr_1fr] gap-6">
          <section className="bg-white rounded-xl shadow p-5">
            <div className="flex justify-between items-center mb-5">
              <h2 className="text-xl font-bold text-gray-800"><i className="bi bi-stars salon-heading-icon" aria-hidden="true" /> Catálogo de productos</h2>
              <span className="text-sm text-gray-500">{productos.length} artículos</span>
            </div>

            <div className="grid gap-4 md:grid-cols-2">
              {productos.map((producto) => (
                <div key={producto.idProducto} className="border rounded-xl overflow-hidden bg-gray-50">
                  <img src={producto.imagen || 'https://images.unsplash.com/photo-1522335789203-aabd1fc54bc9?auto=format&fit=crop&w=900&q=80'} alt={producto.nombre} className="h-40 w-full object-cover" />
                  <div className="p-4">
                    <div className="flex justify-between gap-2">
                      <h3 className="font-bold text-gray-800">{producto.nombre}</h3>
                      <span className="text-green-600 font-semibold">${Number(producto.precio).toFixed(2)}</span>
                    </div>
                    <p className="mt-2 text-sm text-gray-600">{producto.descripcion || 'Producto de cuidado personal'}</p>
                    <div className="mt-3 flex justify-between items-center">
                      <span className="text-xs text-gray-500">{producto.categoria}</span>
                      <span className="text-xs text-gray-500">Stock: {producto.stock}</span>
                    </div>
                    <button
                      type="button"
                      onClick={() => agregarAlCarrito(producto)}
                      className="mt-4 w-full py-2 bg-green-600 text-white rounded-md hover:bg-green-700 transition"
                    >
                      Agregar al carrito
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </section>

          <aside className="bg-white rounded-xl shadow p-5">
            <h2 className="text-xl font-bold text-gray-800"><i className="bi bi-bag-check salon-heading-icon" aria-hidden="true" /> Carrito</h2>

            {carrito.length ? (
              <div className="mt-4 space-y-3">
                {carrito.map((item) => (
                  <div key={item.idProducto} className="border rounded-lg p-3 bg-gray-50">
                    <div className="flex justify-between gap-3">
                      <div>
                        <p className="font-semibold text-gray-800">{item.nombre}</p>
                        <p className="text-sm text-gray-600">${Number(item.precio).toFixed(2)} c/u</p>
                      </div>
                      <button
                        type="button"
                        onClick={() => cambiarCantidad(item.idProducto, -1)}
                        className="text-red-600 text-sm"
                      >
                        Eliminar
                      </button>
                    </div>
                    <div className="mt-3 flex items-center justify-between">
                      <div className="flex items-center gap-2">
                        <button
                          type="button"
                          onClick={() => cambiarCantidad(item.idProducto, -1)}
                          className="w-8 h-8 rounded bg-gray-200 font-bold"
                        >
                          -
                        </button>
                        <span className="font-medium">{item.cantidad}</span>
                        <button
                          type="button"
                          onClick={() => cambiarCantidad(item.idProducto, 1)}
                          className="w-8 h-8 rounded bg-gray-200 font-bold"
                        >
                          +
                        </button>
                      </div>
                      <span className="font-semibold text-gray-800">${(Number(item.precio) * item.cantidad).toFixed(2)}</span>
                    </div>
                  </div>
                ))}

                <div className="border-t pt-4 mt-4 space-y-3">
                  <div className="flex justify-between text-gray-700">
                    <span>Subtotal</span>
                    <span>${subtotal.toFixed(2)}</span>
                  </div>
                  <div className="flex justify-between text-gray-700">
                    <span>Envío</span>
                    <span>{subtotal > 0 ? 'Gratis' : '$0.00'}</span>
                  </div>
                  <div className="flex justify-between text-lg font-bold text-gray-900">
                    <span>Total</span>
                    <span>${subtotal.toFixed(2)}</span>
                  </div>
                </div>

                <form onSubmit={handleCheckout} className="mt-4 space-y-3">
                  <label className="block text-sm font-medium text-gray-700">Método de pago</label>
                  <select
                    value={metodoPago}
                    onChange={(e) => setMetodoPago(e.target.value)}
                    className="w-full px-3 py-2 border rounded-md"
                  >
                    <option value="tarjeta">Tarjeta</option>
                    <option value="transferencia">Transferencia</option>
                    <option value="efectivo">Efectivo</option>
                  </select>

                  {metodoPago === 'tarjeta' && (
                    <div className="payment-brands" aria-label="Tarjetas Visa y Mastercard">
                      <span className="payment-brands-label">Tarjetas</span>
                      <span className="payment-brand payment-brand-visa" role="img" aria-label="Visa">VISA</span>
                      <span className="payment-brand payment-brand-mastercard" role="img" aria-label="Mastercard">
                        <span className="mastercard-circle mastercard-circle-red" />
                        <span className="mastercard-circle mastercard-circle-yellow" />
                      </span>
                    </div>
                  )}

                  <button type="submit" className="w-full py-2 bg-green-600 text-white rounded-md hover:bg-green-700 transition">
                    Confirmar compra
                  </button>
                </form>
              </div>
            ) : (
              <div className="mt-4 text-gray-500">Tu carrito está vacío.</div>
            )}

            {compraRealizada && (
              <div className="mt-5 border border-green-200 bg-green-50 rounded-lg p-4 text-green-800">
                <p className="font-bold">Compra realizada</p>
                <p className="mt-1 text-sm">Pedido #{compraRealizada.numeroPedido}</p>
                <p className="mt-1 text-sm">Pago: {compraRealizada.metodoPago}</p>
                <p className="mt-1 text-sm">Total: ${Number(compraRealizada.total).toFixed(2)}</p>
                <p className="mt-2 text-xs">Recibo: {compraRealizada.items.map((item) => `${item.nombre} x${item.cantidad}`).join(', ')}</p>
                <button type="button" onClick={generarFacturaPdf} className="mt-3 w-full py-2 rounded-md border border-green-700 text-green-800 bg-white">
                  <i className="bi bi-file-earmark-pdf" /> Generar factura PDF
                </button>
              </div>
            )}
          </aside>
        </div>
      )}
    </div>
  );
}