# M18 — La app respeta los permisos de recetas

## Contexto
En el Recetario Martini (`RecetarioNubeScreen`) todos ven el botón de eliminar. Desde M16 el servidor rechaza lo que no corresponde; ahora la app debe mandar quién pide y mostrar solo lo permitido. Esta pantalla desaparece en M23, pero el repositorio y las reglas de `Rol.kt` se reutilizan ahí, así que el arreglo no se pierde.

## Qué hacer (en `app/`)
1. `Rol.kt`: reemplazar `puedeEliminarReceta(esPropia, esOficial)` por `puedeEditarReceta(esPropia)` / `puedeEliminarReceta(esPropia)` según la decisión "Permisos de recetas (M16)": el autor (con sesión) o un ADMIN. Ajustar a quien lo use (`RecetasDescubreViewModel`, pantallas).
2. `RecetaApiService` y `RecetaRepositoryRemoto`: `crear`, `actualizar` y `eliminar` reciben el id del usuario y lo mandan en `X-Usuario-Id`. `RecetaDto` agrega `oficial` y `autorId`.
3. `RecetasRemotasViewModel` recibe el usuario y el rol (desde `MainActivity`, como `CursosViewModel.establecerUsuario`) y no llama al servidor si la acción no está permitida.
4. `RecetarioNubeScreen`: botones de editar y eliminar solo cuando el rol lo permite; invitado no ve "Nueva receta"; un 403 del servidor se muestra como mensaje.

## Criterios de aceptación
- Pruebas: reglas de `Rol` (tabla rol × propia/ajena), repositorio manda la cabecera (MockK), ViewModel no llama a `eliminar` sin permiso y muestra el error de un 403.

## Verificación
`./gradlew testDebugUnitTest` en verde. Prueba manual: como CLIENTE no aparece eliminar en recetas ajenas; como admin sí.
