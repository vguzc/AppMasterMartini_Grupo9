# Mejoras — índice y estado

Una tarea por sesión de agente. Una tarea puede empezar cuando todas sus dependencias están marcadas. Al terminar, marca la casilla.

| Hecho | Tarea | Indicador | Depende de |
|---|---|---|---|
| [x] | [M01 — Entorno y README](M01-entorno-y-readme.md) | Entrega | — |
| [x] | [M02 — Código muerto y renombrar cursos](M02-codigo-muerto-y-renombrar.md) | IE2.3.1 | — |
| [x] | [M03 — ValidadorAuth](M03-validador-auth.md) | IE2.3.1 | — |
| [x] | [M04 — Interfaces de repositorio](M04-interfaces-repositorio.md) | IE1.3.1 | — |
| [x] | [M05 — CursosViewModel](M05-cursos-viewmodel.md) | IE2.3.1 | M02, M04 |
| [x] | [M06 — Dividir el resto de MainViewModel](M06-dividir-mainviewmodel.md) | IE2.3.1 | M05 |
| [x] | [M07 — Roles en ms-usuarios](M07-roles-backend.md) | IE3.1.1 | — |
| [x] | [M08 — Roles en la app](M08-roles-app.md) | IE3.1.1 | M07 |
| [x] | [M09 — Recuperación de contraseña](M09-recuperar-clave.md) | IE3.1.1 | M07 |
| [x] | [M10 — Microservicio ms-cursos](M10-ms-cursos.md) | IE3.1.2 | — |
| [x] | [M11 — App conectada a ms-cursos](M11-cursos-app-remoto.md) | IE3.1.1 | M05, M10 |
| [x] | [M12 — Diseño de la pantalla de cursos](M12-cursos-diseno.md) | IE3.1.1 | M05 |
| [x] | [M13 — Contenido, módulos y quiz](M13-cursos-contenido.md) | IE3.1.1 | M11, M12 |
| [x] | [M14 — Certificados](M14-certificados.md) | IE3.1.1 | M13 |
| [x] | [M15 — Pruebas de persistencia local](M15-pruebas-datastore.md) | IE3.2.1 | — |
| [x] | [M16 — Permisos por rol en ms-recetas](M16-autorizacion-ms-recetas.md) | IE3.1.1 | — |
| [ ] | [M17 — Permisos por rol en ms-cursos](M17-autorizacion-ms-cursos.md) | IE3.1.1 | — |
| [ ] | [M18 — La app respeta los permisos de recetas](M18-roles-recetario-app.md) | IE3.1.1 | M16 |
| [ ] | [M19 — Región y comuna desde una lista](M19-region-comuna.md) | IE3.1.1 | — |
| [ ] | [M20 — Subida de fotos y videos](M20-subida-archivos.md) | IE3.1.2 | — |
| [ ] | [M21 — Videos verticales, horizontales y pantalla completa](M21-reproductor-video.md) | IE2.4.1 | — |
| [ ] | [M22 — ms-recetas con foto, video y las recetas de la app](M22-recetas-backend-multimedia.md) | IE3.1.2 | M16, M20 |
| [ ] | [M23 — Una sola sección de recetas en la app](M23-recetas-unificadas-app.md) | IE3.1.1 | M18, M21, M22 |
| [ ] | [M24 — Crear y editar cursos desde la app](M24-crear-cursos-app.md) | IE3.1.1 | M17, M20, M21 |
| [ ] | [M25 — Editor del quiz](M25-editor-quiz.md) | IE3.1.1 | M24 |
| [ ] | [M26 — Cierre para la entrega](M26-cierre-entrega.md) | Entrega | M16–M25 |

Sin dependencias (se pueden hacer en paralelo, en ramas distintas): M01, M02, M03, M04, M07, M10, M15.

**Fase 2 (entrega 21-12-2026).** Sin dependencias: M16, M17, M19, M20, M21. Orden sugerido: M16 → M18 (arregla ya el borrado de recetas) · M19 · M20 + M21 → M22 → M23 → M17 → M24 → M25 → M26. Si falta tiempo, M25 es lo primero que se recorta (ver su regla de curso sin quiz).

Rama sugerida por tarea: `mejora/Mxx`.
