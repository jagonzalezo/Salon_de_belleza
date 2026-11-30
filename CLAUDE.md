# Glamour & Style – guía para Claude Code

Sistema web sencillo para un salón de belleza. Proyecto académico, open source y público en GitHub. Prioridad: **simple, práctico y fácil de entender**. Diagrama de referencia: `docs/diagrama.png`. Plan de trabajo: `docs/ROADMAP.md`.

## Cómo trabajar
- Sigue `docs/ROADMAP.md` **en orden**, una fase a la vez. No adelantes fases.
- Cambios pequeños y verificables. Al terminar una tarea, márcala `[x]` en el roadmap.
- Antes de dar algo por terminado, compila: `cd backend && ./gradlew build` y `cd frontend && npm run build`.
- No agregues librerías nuevas si no hacen falta. Explica en una línea por qué si lo haces.
- Código, mensajes de error y textos de la interfaz en español.
- **Nunca** escribas contraseñas, claves ni tokens en archivos que se suben a Git. Todo secreto va en `.env` (ignorado por Git) y se documenta en `.env.example`.

## Estructura
```
backend/   Kotlin + Spring Boot (Gradle). Paquete base: com.glamourstyle.backend
frontend/  React + Vite + Tailwind. Axios en src/services/api.js
docs/      diagrama.png y ROADMAP.md
```
Patrón del backend (respétalo en cada módulo nuevo):
`api/` (controllers) → `service/` → `repository/` → `model/`, con `dto/request`, `dto/response` y `mapper/`. Configuración en `config/` y `security/`.

## Contrato de autenticación (ya funciona, no romper)
- `POST /api/auth/login` recibe `{ "usuario": "...", "password": "..." }`.
- Responde `{ "token", "rol": "ROLE_ADMIN", "tipo": "Bearer", "expiracion": 3600 }`.
- El login busca por la columna **`usuario`**, no por email.
- En la tabla `roles` los nombres son `ADMIN`, `ESTILISTA`, `CLIENTE` (sin prefijo). El backend agrega `ROLE_`, por eso se usa `hasRole("ADMIN")`.
- Las contraseñas se guardan con BCrypt (`PasswordEncoder`). Nunca en texto plano.
- Frontend: guarda `token` y `role` (sin `ROLE_`) en `localStorage`. `api.js` envía `Authorization: Bearer` en todas las rutas **excepto** `/auth/*`. Si se envía un token inválido a `/auth/*`, Spring responde 401.
- `/api/auth/**` es público; el resto de `/api/**` requiere token.

## Reglas de negocio
- El registro público crea **siempre** rol `CLIENTE`. Los usuarios Administrador y Estilista los crea un administrador desde su panel.
- Cliente: agenda citas (Cabello, Manos, Pies) y compra en la tienda.
- Administrador: gestiona usuarios, citas e inventario.
- Estilista: solo consulta sus citas asignadas (solo lectura).
- Proteger endpoints por rol en `SecurityConfig` o con `@PreAuthorize`, no solo ocultando botones en el frontend.

## Puertos
Backend 8080 · Frontend 5173 (CORS permite solo `http://localhost:5173`) · MySQL 3306.
