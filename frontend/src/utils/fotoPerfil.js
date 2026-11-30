export function prepararFotoPerfil(archivo) {
  if (!archivo.type.startsWith('image/')) {
    return Promise.reject(new Error('Selecciona un archivo de imagen válido.'));
  }

  return new Promise((resolve, reject) => {
    const lector = new FileReader();
    lector.onload = () => {
      if (typeof lector.result === 'string') {
        resolve(lector.result);
      } else {
        reject(new Error('No se pudo leer el archivo de imagen.'));
      }
    };
    lector.onerror = () => reject(new Error('No se pudo leer el archivo de imagen.'));
    lector.readAsDataURL(archivo);
  });
}

export function obtenerMensajeErrorFoto(error) {
  const mensaje = error.response?.data?.mensaje;
  if (mensaje) return mensaje;

  const estado = error.response?.status;
  if (estado === 413) {
    return 'La foto excede la capacidad de almacenamiento configurada en el servidor.';
  }
  if (!estado) {
    return 'No se pudo conectar con el servidor para guardar la foto.';
  }
  return `No se pudo guardar la foto (error ${estado}).`;
}
