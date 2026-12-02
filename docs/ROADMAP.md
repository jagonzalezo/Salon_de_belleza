# Roadmap

Se trabaja por fases, en orden. Cada fase termina con algo que se puede **probar y mostrar**. Al terminar una fase: compilar, probar, hacer commit.

Leyenda: `[x]` hecho · `[ ]` pendiente

## Fase 0 – Preparar el repositorio
- [x] Reorganizar en `backend/` y `frontend/` (el frontend es `glamour-web`, React; la carpeta `Glamour-Frontend` en Kotlin/Wasm no se usa).
- [x] Quitar de Git `build/`, `.gradle/`, `.kotlin/` y `node_modules/` (ya cubiertos por `.gitignore`).
- [x] Leer la configuración desde `.env` (`spring.config.import=optional:file:../.env[.properties]`) y quitar la clave JWT y la contraseña de BD escritas en `application.properties`.
- [x] Hacer que `fecha_registro` y `fecha_actualizacion` se llenen solos en una base de datos nueva (hoy son `nullable=false` e `insertable=false`: en una BD recién creada el insert puede fallar).
- [x] Carga inicial de datos: roles `ADMIN`, `ESTILISTA`, `CLIENTE` y usuarios de demo con contraseña encriptada con BCrypt, solo si las tablas están vacías.
- [x] Primer commit y push a GitHub; verificar que el CI queda en verde.

**Listo cuando:** alguien clona el repo, sigue el README y entra con una cuenta de demostración sin modificar la base de datos a mano.

## Fase 1 – Registro de usuarios ("¿Tiene cuenta? No → Registro")
- [x] Backend: `POST /api/auth/register` (nombres, apellidos, email, teléfono, usuario, password). Rol `CLIENTE`, contraseña con BCrypt, `409` si el usuario o el email ya existen.
- [x] Frontend: pantalla `Register.jsx` y enlace desde el login. Al registrar, vuelve al login con mensaje de éxito.

**Listo cuando:** registras un usuario en la web, aparece en la tabla `usuarios` y puedes entrar con él.

## Fase 2 – Navegación por rol
- [x] `react-router-dom` con rutas protegidas por rol (`ADMIN`, `ESTILISTA`, `CLIENTE`).
- [x] Barra superior común con "Cerrar sesión" (borra `token` y `role`).
- [x] Un cliente no puede abrir pantallas de administrador, ni en la web ni en la API.

## Fase 3 – Cliente: servicios y citas
- [x] Carga inicial de categorías y servicios del diagrama (Cabello, Manos, Pies).
- [x] Pantallas Cabello / Manos / Pies con su lista de servicios y botón "Agendar cita".
- [x] Proceso de cita: fecha + hora + confirmar. El cliente ve sus citas.

## Fase 4 – Cliente: tienda
- [x] Catálogo de productos (cosméticos, tratamientos, cremas, fijadores).
- [x] Carrito: agregar, eliminar y modificar cantidad.
- [x] Pago: elegir método y confirmar. Pantalla "Compra realizada" con recibo.

## Fase 5 – Administrador
- [x] Gestionar usuarios: crear (incluye estilistas y administradores), editar, eliminar.
- [x] Gestionar citas: ver, modificar, cancelar y eliminar permanentemente.
- [x] Gestionar inventario: agregar, editar y eliminar producto; actualizar stock.

## Fase 6 – Estilista
- [x] Ver solo sus citas asignadas, por servicio.
- [x] Detalle de la cita: fecha y hora, cliente, servicio, observaciones (solo lectura).
- [x] Finalizar una cita asignada desde el perfil de estilista.

## Fase 7 – Cierre y comunidad
- [x] README con capturas de pantalla y guion para el video de demostración.
- [x] Manual de usuario con instrucciones para cliente, estilista y administrador.
- [x] Licencia (MIT) y guía breve de contribución.
- [x] Issues etiquetados `good first issue` para quien quiera mejorar el proyecto.

## Fase 8 – Identidad visual
- [x] Aplicar Bootstrap y estilos propios en registro, inicio de sesión y todos los paneles.
- [x] Unificar iconografía, paleta de color, formularios, tarjetas y presentación de la tienda.
- [x] Adaptar la interfaz a pantallas móviles sin modificar el backend ni los flujos existentes.
