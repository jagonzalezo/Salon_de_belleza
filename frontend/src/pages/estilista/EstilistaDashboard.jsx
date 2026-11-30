import React, { useEffect, useMemo, useState } from 'react';
import api from '../../services/api';
import { obtenerMensajeErrorFoto, prepararFotoPerfil } from '../../utils/fotoPerfil';

const estadoClasses = {
  PENDIENTE: 'bg-yellow-100 text-yellow-700',
  CONFIRMADA: 'bg-blue-100 text-blue-700',
  ATENDIDA: 'bg-green-100 text-green-700',
  CANCELADA: 'bg-red-100 text-red-700',
};

const formatearHora = (hora) => {
  if (!hora) return '';
  const [horasTexto, minutosTexto] = hora.split(':');
  const horas = Number(horasTexto);
  const periodo = horas >= 12 ? 'PM' : 'AM';
  return `${horas % 12 || 12}:${minutosTexto || '00'} ${periodo}`;
};

export default function EstilistaDashboard() {
  const [citas, setCitas] = useState([]);
  const [seleccionada, setSeleccionada] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [perfil, setPerfil] = useState(null);

  const estilistaId = Number(localStorage.getItem('idUsuario') || 0);

  useEffect(() => {
    const cargarCitas = async () => {
      try {
        const [citasRes, perfilRes] = await Promise.all([
          api.get(`/citas/estilista/${estilistaId}`),
          api.get(`/usuarios/${estilistaId}`),
        ]);
        setCitas(citasRes.data || []);
        setPerfil(perfilRes.data);
        if (citasRes.data?.length) {
          setSeleccionada(citasRes.data[0]);
        }
      } catch (err) {
        setError('No se pudieron cargar tus citas asignadas.');
      } finally {
        setLoading(false);
      }
    };

    if (estilistaId) {
      cargarCitas();
    } else {
      setLoading(false);
      setError('No se encontró el usuario actual.');
    }
  }, [estilistaId]);

  const detalle = useMemo(() => {
    return citas.find((cita) => cita.idCita === seleccionada?.idCita) || seleccionada;
  }, [citas, seleccionada]);

  const cambiarFoto = async (event) => {
    const input = event.currentTarget;
    const archivo = event.target.files?.[0];
    if (!archivo) return;

    input.value = '';
    setError('');

    let fotoPerfil;
    try {
      fotoPerfil = await prepararFotoPerfil(archivo);
    } catch (err) {
      setError(err.message);
      return;
    }

    try {
      const response = await api.patch(`/usuarios/${estilistaId}/foto`, { fotoPerfil });
      setPerfil(response.data);
    } catch (err) {
      setError(obtenerMensajeErrorFoto(err));
    }
  };

  const finalizarCita = async () => {
    if (!detalle) return;
    setError('');
    try {
      await api.patch(`/citas/${detalle.idCita}/finalizar`);
      const response = await api.get(`/citas/estilista/${estilistaId}`);
      setCitas(response.data || []);
      setSeleccionada((response.data || []).find((cita) => cita.idCita === detalle.idCita) || null);
    } catch (err) {
      setError(err.response?.data?.mensaje || 'No se pudo finalizar la cita.');
    }
  };

  if (loading) {
    return <div className="p-8 text-gray-600">Cargando citas asignadas...</div>;
  }

  return (
    <div className="salon-page space-y-6">
      <div>
        <p className="salon-eyebrow"><i className="bi bi-stars" aria-hidden="true" /> AGENDA PROFESIONAL</p>
        <div className="flex items-center gap-4">
          {perfil?.fotoPerfil ? (
            <img src={perfil.fotoPerfil} alt="Foto del estilista" className="rounded-circle" style={{ width: 72, height: 72, objectFit: 'cover' }} />
          ) : (
            <div className="rounded-circle bg-blue-100 text-blue-700 d-flex align-items-center justify-content-center" style={{ width: 72, height: 72 }}>
              <i className="bi bi-person-fill fs-3" />
            </div>
          )}
          <div>
            <h1 className="text-3xl font-bold text-blue-600">Panel de {perfil ? `${perfil.nombres} ${perfil.apellidos}` : 'estilista'}</h1>
            <label className="btn btn-sm btn-outline-primary mt-2 mb-0">
              <i className="bi bi-camera" /> Cambiar foto
              <input type="file" accept="image/*" onChange={cambiarFoto} className="d-none" />
            </label>
          </div>
        </div>
        <p className="mt-2 text-gray-700">Consulta solo tus citas asignadas y revisa el detalle de cada servicio.</p>
      </div>

      {error && <div className="p-3 rounded bg-red-100 text-red-700 text-sm">{error}</div>}

      <div className="grid xl:grid-cols-[1.2fr_1fr] gap-6">
        <section className="bg-white rounded-xl shadow p-5">
          <h2 className="text-xl font-bold text-gray-800"><i className="bi bi-calendar-heart salon-heading-icon" aria-hidden="true" /> Mis citas</h2>
          <div className="mt-4 space-y-3">
            {citas.length ? (
              citas.map((cita) => (
                <button
                  key={cita.idCita}
                  type="button"
                  onClick={() => setSeleccionada(cita)}
                  className={`w-full text-left border rounded-lg p-4 transition ${detalle?.idCita === cita.idCita ? 'border-blue-500 bg-blue-50' : 'border-gray-200 bg-gray-50 hover:border-blue-300'}`}
                >
                  <div className="flex justify-between items-center gap-3 flex-wrap">
                    <div>
                      <p className="font-semibold text-gray-800">{cita.nombreCliente}</p>
                      <p className="text-sm text-gray-600">{cita.nombreServicio}</p>
                    </div>
                    <span className={`px-2 py-1 rounded-full text-xs ${estadoClasses[cita.estado] || 'bg-gray-100 text-gray-700'}`}>
                      {cita.estado}
                    </span>
                  </div>
                  <p className="mt-2 text-sm text-gray-600">{cita.fecha} · {formatearHora(cita.hora)}</p>
                </button>
              ))
            ) : (
              <p className="text-gray-500">No tienes citas asignadas todavía.</p>
            )}
          </div>
        </section>

        <aside className="bg-white rounded-xl shadow p-5">
          <h2 className="text-xl font-bold text-gray-800"><i className="bi bi-journal-heart salon-heading-icon" aria-hidden="true" /> Detalle de la cita</h2>

          {!detalle ? (
            <p className="mt-4 text-gray-500">Selecciona una cita para ver el detalle.</p>
          ) : (
            <div className="mt-4 space-y-4 text-gray-700">
              <div>
                <p className="text-sm font-medium text-gray-500">Cliente</p>
                <div className="flex items-center gap-3">
                  {detalle.fotoCliente ? (
                    <img src={detalle.fotoCliente} alt="Foto del cliente" className="rounded-circle" style={{ width: 48, height: 48, objectFit: 'cover' }} />
                  ) : (
                    <div className="rounded-circle bg-gray-100 text-gray-600 d-flex align-items-center justify-content-center" style={{ width: 48, height: 48 }}>
                      <i className="bi bi-person" />
                    </div>
                  )}
                  <p className="text-lg font-semibold text-gray-800">{detalle.nombreCliente}</p>
                </div>
              </div>

              <div>
                <p className="text-sm font-medium text-gray-500">Servicio</p>
                <p className="text-lg font-semibold text-gray-800">{detalle.nombreServicio}</p>
              </div>

              <div className="grid md:grid-cols-2 gap-4">
                <div>
                  <p className="text-sm font-medium text-gray-500">Fecha</p>
                  <p className="font-medium">{detalle.fecha}</p>
                </div>
                <div>
                  <p className="text-sm font-medium text-gray-500">Hora</p>
                  <p className="font-medium">{formatearHora(detalle.hora)}</p>
                </div>
              </div>

              <div>
                <p className="text-sm font-medium text-gray-500">Estado</p>
                <span className={`inline-block mt-1 px-2 py-1 rounded-full text-xs ${estadoClasses[detalle.estado] || 'bg-gray-100 text-gray-700'}`}>
                  {detalle.estado}
                </span>
              </div>

              <div>
                <p className="text-sm font-medium text-gray-500">Observaciones</p>
                <p className="mt-1 whitespace-pre-wrap rounded border bg-gray-50 p-3 text-sm">
                  {detalle.observaciones || 'Sin observaciones.'}
                </p>
              </div>
              {detalle.estado !== 'ATENDIDA' && detalle.estado !== 'CANCELADA' && (
                <button type="button" onClick={finalizarCita} className="w-full py-2 rounded-md bg-blue-600 text-white hover:bg-blue-700">
                  <i className="bi bi-check-circle" /> Finalizar proceso
                </button>
              )}
            </div>
          )}
        </aside>
      </div>
    </div>
  );
}