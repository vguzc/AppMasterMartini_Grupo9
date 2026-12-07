# M22 — ms-recetas con foto, video y las recetas de la app

## Contexto
Primera mitad de unificar "Recetas" y "Recetario Martini" (decisión "Recetas unificadas (M22–M23)" en `docs/PROGRESO.md`). Las recetas que hoy ve la app están escritas en `RecetasDescubreRepositoryLocal` (10 recetas con ids sueltos, entre ellos 100; incluye las de Don Saco Roto con video). `ms-recetas` tiene otras 5 recetas semilla (ids 1–5 en una base nueva) y no guarda imagen, video ni productos asociados.

## Qué hacer (en `microservicios/ms-recetas`)
1. Migración nueva (siguiente número libre después de M16): columnas `imagen VARCHAR(200)`, `video VARCHAR(200)`, `productos VARCHAR(300)` (ids del catálogo de la app separados por coma, p. ej. `ariba,decor_up`; copiar ahí el valor actual de `producto_martini` convertido a id y luego eliminar esa columna) y `receta_del_dia BOOLEAN NOT NULL DEFAULT FALSE`.
2. Valor de `imagen` y `video`: o el **nombre de un recurso de la app** (`receta_cioccolato`, `video_don_saco_roto_1`) o una **URL de M20** (`/media/<uuid>.mp4`). Validar en el request que sea una de las dos formas.
3. Otra migración con las 10 recetas de `RecetasDescubreRepositoryLocal`, con **ids explícitos desde 100** (la Torta Bianca conserva el 100; el resto 101, 102…), todos sus datos, imagen y video como nombre de recurso. Las de Master Martini con `oficial = true`; las de Don Saco Roto y Valentina Soto con `oficial = false`, `autor_id NULL` y su nombre en `autor_nombre`. Una de ellas `receta_del_dia = true`. Las 5 recetas semilla actuales se mantienen.
4. Comprobar que crear una receta después de la semilla no choca con los ids explícitos (MySQL y H2; ver cómo lo resolvió ms-cursos en M10 con `CursosIntegracionTest`).
5. `RecetaRequest`/`RecetaResponse` con los campos nuevos (`productos` como lista). Postman y README.
6. Anotar en `PROGRESO.md` la tabla id antiguo (app) → id nuevo, la necesita M23.

## Criterios de aceptación
- Prueba de integración (`@SpringBootTest` + H2): las migraciones calzan con las entidades (`ddl-auto=validate`), hay 15 recetas semilla, se crea una nueva sin choque de ids.
- Pruebas de service/controller para los campos nuevos y la validación de `imagen`/`video`.

## Verificación
`./mvnw test` en verde. `curl localhost:8082/api/recetas` devuelve 15 recetas con imagen y, las de Don Saco Roto, con video.
