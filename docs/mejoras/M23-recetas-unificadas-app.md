# M23 — Una sola sección de recetas en la app

## Contexto
Segunda mitad de la unificación (decisión "Recetas unificadas (M22–M23)"). Se queda la pantalla Recetas (mosaico, detalle con video, filtros, búsqueda) y pasa a leer y escribir en ms-recetas; el Recetario Martini desaparece. Usa los permisos de M18, el reproductor de M21 y la subida de archivos de M20.

## Qué hacer (en `app/`)
1. `RecetasDescubreViewModel` (o uno nuevo, sin hacer crecer `MainViewModel`) carga las recetas desde `RecetaRepository` remoto, con estados de carga, error con "Reintentar" y vacío. Un mapper `RecetaDto → RecetaOficial` resuelve `imagen`/`video`: nombre de recurso → `R.drawable`/`R.raw`; `/media/…` → URL completa con el host de `ApiConfig.URL_MS_RECETAS` (Coil para imágenes, `MartiniVideoPlayer` para video). `esOficialMartini` sale de `oficial`, `esPropiaUsuario` de `autorId == usuario actual`.
2. Publicar desde `CrearRecetaScreen` (modo "Subir receta"): sube la foto y el video elegidos a `POST /api/media` (mostrar progreso o al menos "Subiendo…"), luego `POST /api/recetas` con las URLs. CLIENTE publica como comunidad y CHEF/ADMIN como oficial (lo decide el servidor). Invitado no puede publicar.
3. Editar (mismo formulario, precargado) y eliminar desde el detalle, solo si `Rol` lo permite; mensaje si el servidor responde 403.
4. Actualizar las referencias a ids de recetas con la tabla de M22: `ColeccionesRepositoryLocal`, `recetaOficialId` en `ComunidadRepositoryLocal`, recetas asociadas a productos del catálogo (ahora desde `productos`).
5. Borrar lo que queda sin uso: `RecetarioNubeScreen`, `RecetaFormScreen` (si el formulario de `CrearRecetaScreen` lo reemplaza), `RecetasRemotasViewModel`, `RecetasDescubreRepositoryLocal`, `Screen.RecetarioNube`/`Screen.RecetaForm` y sus entradas de navegación y menús. Los videos de `res/raw` y las imágenes se quedan (la semilla los usa por nombre).
6. README: la sección de módulos describe una sola sección de recetas.

## Criterios de aceptación
- Pruebas: mapper (recurso, URL `/media`, oficial, propia), ViewModel (carga, error, publicar con subida de archivos, eliminar con y sin permiso, 403), repositorio (subida multipart y cabecera).
- No queda ninguna referencia a las clases borradas; la app compila.

## Verificación
`./gradlew assembleDebug testDebugUnitTest` en verde. Prueba manual con los servicios encendidos: el mosaico muestra las 15 recetas; como chef publicar una receta con foto y video vertical, verla con sello Martini y reproducirla en pantalla completa; como cliente publicar una de comunidad y no poder borrar la del chef; como admin borrarla.
