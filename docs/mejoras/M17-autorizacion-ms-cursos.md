# M17 — Permisos por rol en ms-cursos

## Contexto
`ms-cursos` ya tiene `POST`, `PUT` y `DELETE /api/cursos`, pero sin ningún control: cualquiera puede crear o borrar cursos. Reglas en `docs/PROGRESO.md` → "Permisos de cursos (M17)". Mismo patrón que M16 (se pueden hacer en paralelo; el cliente de ms-usuarios se duplica a propósito, cada servicio es independiente).

## Qué hacer (en `microservicios/ms-cursos`)
1. Cabecera **`X-Usuario-Id`** obligatoria en `POST`, `PUT` y `DELETE /api/cursos` (401 sin ella). Inscripciones, quiz y certificados no cambian.
2. Cliente HTTP a ms-usuarios (`RestClient`, `MS_USUARIOS_URL`, por defecto `http://localhost:8081`) para obtener el rol. Usuario inexistente → 403; ms-usuarios caído → 503.
3. Migración nueva `V6__autor_curso.sql`: columna `autor_id BIGINT NULL` (los 7 cursos semilla quedan con `NULL` = de Master Martini, solo un ADMIN los edita o borra).
4. Crear: solo CHEF o ADMIN (403 para CLIENTE). El servidor fija `autor_id` desde la cabecera; `chef` se toma del nombre en ms-usuarios si no viene.
5. Editar y eliminar: el autor o un ADMIN; si no, 403. Se mantiene el 409 de borrar un curso con inscripciones.
6. `CursoResponse` agrega `autorId`. Postman y README actualizados.

## Criterios de aceptación
- Pruebas: crear como CHEF (201) y como CLIENTE (403); editar/eliminar propio (200/204), ajeno como CHEF (403), ajeno o semilla como ADMIN (200/204); sin cabecera (401); ms-usuarios caído (503). `CursosIntegracionTest` sigue en verde con la migración nueva.

## Verificación
`cd microservicios/ms-cursos && ./mvnw test` en verde.
