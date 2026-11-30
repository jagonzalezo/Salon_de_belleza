# Glamour & Style – Sistema web para salón de belleza

Proyecto académico y de código abierto. Permite a los clientes agendar citas y comprar productos, al administrador gestionar usuarios, citas e inventario, y a las estilistas consultar sus citas asignadas.

> Estado: en desarrollo. Mira el avance en [`docs/ROADMAP.md`](docs/ROADMAP.md).

## Capturas de pantalla

La aplicación está organizada en tres vistas principales: cliente, administrador y estilista. El diagrama de referencia del flujo general se muestra a continuación:

![Diagrama de la aplicación](docs/diagrama.png)

Consulta el [manual de usuario](docs/MANUAL_DE_USUARIO.md) para conocer los pasos de cada perfil.

### Vista principal
- Login y registro público para clientes.
- Panel del cliente con servicios, citas y tienda.
- Panel del administrador para gestionar usuarios, citas e inventario; cancelar o eliminar citas permanentemente.
- Panel del estilista con su agenda asignada y detalle de citas.

## Tecnologías
- **Backend:** Kotlin, Spring Boot, Spring Security (JWT), JPA, MySQL
- **Frontend:** React, Vite, Tailwind CSS, Axios
- **DevOps:** Docker Compose (base de datos), GitHub Actions (CI)

## Cómo ejecutarlo en tu equipo

**Requisitos:** JDK 17, Node.js 20 o superior, Docker (o un MySQL local).

1. Clona el repositorio y crea tu archivo de configuración:
   ```bash
   cp .env.example .env        # en Windows: copy .env.example .env
   ```
   Edita `.env` y configura `DB_PASSWORD`, `JWT_SECRET` y `DEMO_USER_PASSWORD` (las instrucciones están dentro del archivo). No compartas el `.env`.

2. Levanta la base de datos:
   ```bash
   docker compose up -d
   ```
   Al iniciar, el backend verifica y amplía `usuarios.foto_perfil` a `LONGTEXT` si es necesario. Si la cuenta de MySQL no tiene permiso `ALTER`, ejecuta el script [`backend/sql/ajustar_foto_perfil_longtext.sql`](backend/sql/ajustar_foto_perfil_longtext.sql) manualmente.

3. Inicia el backend (puerto 8080):
   ```bash
   cd backend
   ./gradlew bootRun           # en Windows: .\gradlew.bat bootRun
   ```

4. Inicia el frontend (puerto 5173):
   ```bash
   cd frontend
   npm install
   npm run dev
   ```

5. Abre http://localhost:5173 e inicia sesión.

## Usuarios de demostración
Disponibles cuando se complete la Fase 0 del roadmap (carga inicial de datos). Los nombres de usuario son `admin`, `estilista` y `cliente`; la contraseña se define localmente con `DEMO_USER_PASSWORD` en `.env`.

| Usuario | Rol |
|---|---|
| `admin` | Administrador |
| `estilista` | Estilista / Empleado |
| `cliente` | Cliente |

> Solo para desarrollo. No uses cuentas de demostración en un entorno real.

### Recuperar el administrador demo

Si la cuenta `admin` fue eliminada, agrega temporalmente `BOOTSTRAP_DEMO_ADMIN=true` al archivo `.env` y reinicia el backend. Se restaurará con la contraseña definida en `DEMO_USER_PASSWORD` si no existe. Después de iniciar sesión, vuelve a poner `BOOTSTRAP_DEMO_ADMIN=false`.

## Guion para video de demostración

1. Abrir la aplicación en http://localhost:5173.
2. Iniciar sesión como `cliente` y mostrar el panel con servicios y citas.
3. Agendar una cita para un servicio de Cabello, Manos o Pies.
4. Mostrar la vista de "Mis citas" con la información creada.
5. Entrar a la tienda y añadir productos al carrito.
6. Confirmar la compra con un método de pago y mostrar el recibo final.
7. Cerrar sesión y volver a iniciar sesión como `admin`.
8. En la pestaña "Citas", asignar la cita creada a `Estilista Demo` y guardar.
9. Cerrar sesión, iniciar como `estilista` y comprobar que la cita aparece con el detalle del cliente, servicio, fecha y hora.
10. Mostrar también la gestión de usuarios e inventario desde el panel administrativo.

## Estructura
```
backend/    API REST (Kotlin + Spring Boot)
frontend/   Aplicación web (React + Vite)
docs/       Diagrama, roadmap y recursos visuales
```

## Contribuir
Consulta la guía completa en [CONTRIBUTING.md](CONTRIBUTING.md).

Para empezar con tareas sencillas, revisa la plantilla de issues con la etiqueta `good first issue` en [.github/ISSUE_TEMPLATE/good-first-issue.yml](.github/ISSUE_TEMPLATE/good-first-issue.yml).

## Licencia
Este proyecto se distribuye bajo la licencia MIT. Consulta [LICENSE](LICENSE).
