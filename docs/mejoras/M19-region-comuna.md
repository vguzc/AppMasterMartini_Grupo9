# M19 — Región y comuna desde una lista

## Contexto
El registro tiene un solo campo de texto "Calle, número y comuna", y la dirección **no se guarda en ningún lado**: `UsuarioViewModel` solo la valida y ms-usuarios no tiene columnas para ella. Decisión en `docs/PROGRESO.md` → "Dirección (M19)".

## Qué hacer
1. **ms-usuarios:** migración nueva `V5__direccion.sql` con `region VARCHAR(60)`, `comuna VARCHAR(60)` y `direccion VARCHAR(150)` (las tres opcionales en la base; los usuarios existentes quedan en `NULL`). Agregarlas a `Usuario`, `UsuarioRequest` y `UsuarioResponse`; registro y `PUT /api/usuarios/{id}` las guardan. Validar que la comuna pertenezca a la región no es necesario en el servidor.
2. **App, datos:** archivo `app/src/main/assets/regiones_comunas.json` con las 16 regiones y sus 346 comunas (fuente oficial: división político-administrativa vigente; anotar la fuente en el README). Una clase en `model/` o `repository/` que lo lee y entrega regiones y comunas por región, con pruebas.
3. **App, pantalla de registro:** dos listas desplegables (`ExposedDropdownMenuBox`): región, y comuna filtrada por la región elegida (se vacía al cambiar la región; con búsqueda al escribir, son muchas). El campo de texto queda solo para "Calle y número".
4. `ValidadorAuth`: región y comuna obligatorias y la comuna debe pertenecer a la región; mensajes por campo como los demás.
5. Se envían a ms-usuarios al registrarse y se muestran y editan con las mismas listas en el perfil.

## Criterios de aceptación
- Pruebas: lectura del JSON (16 regiones, 346 comunas, comuna de ejemplo en su región), `ValidadorAuth` (falta región, falta comuna, comuna de otra región), ms-usuarios guarda y devuelve los tres campos.

## Verificación
`./gradlew testDebugUnitTest` y `cd microservicios/ms-usuarios && ./mvnw test` en verde. Prueba manual: registrarse eligiendo región y comuna, cerrar sesión, entrar de nuevo y verlas en el perfil.
