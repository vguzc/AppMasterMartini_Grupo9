# M16 — Permisos por rol en ms-recetas

## Contexto
`ms-recetas` no comprueba quién pide nada: `POST`, `PUT` y `DELETE /api/recetas` aceptan a cualquiera, así que cualquiera puede borrar recetas aunque la app oculte el botón. Tampoco distingue receta oficial de receta de la comunidad. Reglas en `docs/PROGRESO.md` → "Permisos de recetas (M16)".

## Qué hacer (en `microservicios/ms-recetas`)
1. Cabecera **`X-Usuario-Id`** obligatoria en `POST`, `PUT` y `DELETE` (igual que el cambio de rol de M07): 401 sin cabecera.
2. Cliente HTTP a ms-usuarios (`RestClient`, URL en `application.properties` con `MS_USUARIOS_URL` y por defecto `http://localhost:8081`) que obtiene el rol con `GET /api/usuarios/{id}`. Usuario inexistente → 403; ms-usuarios caído → 503 con mensaje claro.
3. Migración nueva `V3__receta_oficial.sql`: columna `oficial BOOLEAN NOT NULL DEFAULT FALSE`; las recetas semilla actuales quedan oficiales.
4. Crear: cualquier usuario registrado. El servidor fija `autor_id` (de la cabecera), `autor_nombre` (de ms-usuarios) y `oficial = true` si el rol es CHEF o ADMIN; ignora esos campos si vienen en el cuerpo.
5. Editar y eliminar: el autor o un ADMIN; si no, 403. 404 si la receta no existe.
6. `RecetaResponse` agrega `oficial` y `autorId`. Los `GET` siguen siendo públicos.
7. Postman y README de microservicios: cabecera nueva, códigos de respuesta y que ms-recetas necesita a ms-usuarios encendido para escribir.

## Criterios de aceptación
- Pruebas de service y controller (cliente de ms-usuarios simulado): crear como CLIENTE → `oficial=false`, como CHEF → `oficial=true`; editar/eliminar propia (200/204), ajena como CHEF o CLIENTE (403), ajena como ADMIN (204); sin cabecera (401); usuario inexistente (403); ms-usuarios caído (503); receta inexistente (404).

## Verificación
`cd microservicios/ms-recetas && ./mvnw test` en verde. Con ms-usuarios y ms-recetas encendidos (perfil h2): `curl -X DELETE` sin cabecera → 401, con el id del CLIENTE demo sobre una receta oficial → 403, con el id del admin → 204.
