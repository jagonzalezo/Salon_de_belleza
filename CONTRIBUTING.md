# Contribuciones

Gracias por interesarte en mejorar Glamour & Style.

## Requisitos previos
- JDK 17+
- Node.js 20+
- MySQL o Docker Compose disponible
- Git con una rama de trabajo propia

## Flujo recomendado
1. Haz un fork del repositorio.
2. Crea una rama descriptiva: `git checkout -b feature/nombre-cambio`.
3. Realiza cambios pequeños y verificables.
4. Ejecuta las comprobaciones:
   ```bash
   cd backend && ./gradlew build
   cd frontend && npm run build
   ```
5. Abre un Pull Request con un resumen claro del cambio y problemas resueltos.

## Estilo de contribución
- El código y los mensajes deben ir en español.
- Sigue la estructura del proyecto: backend en `api -> service -> repository -> model` y frontend en componentes y páginas por rol.
- No agregues dependencias nuevas si no son necesarias.
- Nunca subas secretos ni contraseñas reales. Usa `.env` para local settings.

## Tareas sencillas para principiantes
Las tareas marcadas como `good first issue` son ideales para nuevas colaboraciones. Si quieres proponer una mejora, puede ser algo pequeño como:
- correcciones de texto y validaciones,
- ajustes de estilos visuales,
- mejoras en formularios,
- limpieza de endpoints o documentación.

Para más ideas, revisa el roadmap en [docs/ROADMAP.md](docs/ROADMAP.md).
