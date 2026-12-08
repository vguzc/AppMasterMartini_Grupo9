# Progreso

Registro compartido entre sesiones. El estado de cada tarea se marca en `docs/mejoras/README.md`; aquí van las decisiones y lo que pasó en cada sesión.

## Decisiones vigentes

Cada decisión que afecte a otras tareas se escribe aquí (y se corrige aquí si cambia).

- **Roles (confirmados por el grupo el 02-12-2026, implementados en M07):** `INVITADO` (sin cuenta, solo lectura), `CLIENTE` (cuenta normal: publica en comunidad, guarda recetas, toma cursos), `CHEF` (además publica recetas oficiales y cursos), `ADMIN` (además modera la comunidad y cambia roles). En la base de datos se guardan `CLIENTE`, `CHEF` y `ADMIN` (enum `Rol` en ms-usuarios); `INVITADO` existe solo en la app.
- **Rol en la API de ms-usuarios (M07, lo usan M08 y M09):** `UsuarioResponse` trae `"rol": "CLIENTE" | "CHEF" | "ADMIN"` en todas las respuestas, también en el login. El registro siempre crea `CLIENTE` y `PUT /api/usuarios/{id}` no cambia el rol. Cambio de rol: `PUT /api/usuarios/{id}/rol` con `{"rol":"CHEF"}` y la cabecera **`X-Usuario-Id: <id de quien lo pide>`**; 401 sin cabecera, 403 si el solicitante no existe o no es ADMIN, 404 si `{id}` no existe, 409 si un admin cambia su propio rol, 400 si el rol no es válido. Es autorización simple, sin token (la cabecera se puede falsificar); si más adelante se agregan tokens, este es el lugar a cambiar.
- **Usuarios semilla por rol (M07):** demo@mastermartini.cl / `Martini123` → CLIENTE; pedro.soto@panaderiasoto.cl / `Panadero2026` → CLIENTE; ana.perez@pasteleriadulce.cl / `Chefana2026` → CHEF; admin@mastermartini.cl / `Admin2026` → ADMIN (id 4 en una base nueva; en una base con usuarios ya creados toma el siguiente id libre).
- **Roles en la app (M08):** los permisos viven en `model/Rol.kt` (`puedeComentar`, `puedePublicar`, `puedePublicarRecetaOficial`, `puedeModerar`, `puedeEliminarComentariosAjenos`, `puedeCambiarRoles`, `puedeEditarReceta(esPropia)` y `puedeEliminarReceta(esPropia)`, estas dos según "Permisos de recetas (M16)" desde M18). `MainViewModel.rol` es el rol de la sesión (sin sesión siempre `INVITADO`); el texto libre que antes se llamaba `rolUsuario` ahora es `especialidadUsuario` (tipo de negocio, no da permisos). Un rol desconocido o ausente del servidor se trata como `CLIENTE`. Las funciones de los ViewModels que dependen del rol lo reciben como parámetro y no hacen nada si no está permitido.
- **Puerto de ms-cursos:** 8083.
- **Fecha de entrega de la fase 2 (M16–M26):** 21-12-2026.
- **Permisos de recetas (M16, decidido 07-12-2026, reemplaza la regla de recetas de M08):** cualquier usuario registrado publica; si es CHEF o ADMIN la receta queda **oficial** (sello ✓ Martini), si es CLIENTE queda como receta de la comunidad. Editar y eliminar: solo el autor o un ADMIN (el admin puede borrar cualquiera, también oficiales). Invitado: solo lectura. Lo decide ms-recetas (no la app), con la cabecera `X-Usuario-Id` y el rol consultado a ms-usuarios (`GET /api/usuarios/{id}`); la app además oculta lo que no se puede hacer. **API (implementada en M16, la usan M18 y M22):** `POST`/`PUT`/`DELETE /api/recetas` exigen la cabecera `X-Usuario-Id` (401 sin ella; 403 si el usuario no existe o no es autor/ADMIN; 404 si la receta no existe, se revisa antes que el usuario; 503 si ms-usuarios no responde, mensaje en `mensaje`). El cuerpo ya no lleva `autorId`/`autorNombre` (se ignoran si vienen); `RecetaResponse` agrega `oficial` y `autorId`. Editar no cambia autor ni `oficial`. URL de ms-usuarios: `ms-usuarios.url=${MS_USUARIOS_URL:http://localhost:8081}`. Las 5 recetas semilla son oficiales (`V3__receta_oficial.sql`). **En la app (M18):** `RecetaRepository.crearReceta/actualizarReceta/eliminarReceta` reciben `usuarioId` y lo mandan en `X-Usuario-Id`; `RecetaRequest` ya no tiene `autorNombre`/`autorId`; `RecetaDto` trae `oficial` y `autorId`. Receta propia = `autorId == usuarioIdRemoto`. `RecetasRemotasViewModel.establecerSesion(usuarioId, rol)` lo llama `MainActivity`; sin id remoto no se escribe (aunque el rol lo permita).
- **Permisos de cursos (M17):** crear solo CHEF o ADMIN; editar y eliminar el autor (`autor_id`) o un ADMIN. Los cursos semilla no tienen autor: solo ADMIN. Mismo mecanismo que recetas. Desde M17, ms-cursos sí llama a ms-usuarios (cambia la decisión de M10 "sin llamadas entre servicios", solo para escrituras de cursos). **API (implementada en M17, la usa M24):** `POST`/`PUT`/`DELETE /api/cursos` exigen la cabecera `X-Usuario-Id` (401 sin ella; 403 si el usuario no existe, es CLIENTE al crear o no es autor/ADMIN al editar o borrar; 404 si el curso no existe, se revisa antes que el usuario; 409 al borrar con inscripciones, después de revisar permisos; 503 si ms-usuarios no responde). `CursoResponse` agrega `autorId` (`null` = curso de Master Martini). En `CursoRequest` el campo `chef` pasa a ser **opcional**: al crear sin él se usa el nombre del autor en ms-usuarios; al editar sin él se conserva el actual. Editar no cambia el autor. Inscripciones, quiz y certificados no cambian ni piden cabecera. URL: `ms-usuarios.url=${MS_USUARIOS_URL:http://localhost:8081}` (migración `V6__autor_curso.sql`).
- **Archivos multimedia (M20):** las fotos y videos se suben al microservicio dueño del dato (`ms-recetas` o `ms-cursos`, cada uno su propia carpeta `uploads/`, sin servicio aparte) con `POST /api/media` y se sirven en `GET /media/{archivo}`. En la base se guarda el camino relativo `/media/<uuid>.<ext>`; la app le antepone el host del servicio. Un valor sin `/` es el nombre de un recurso del APK (así siguen funcionando las semillas con `R.drawable`/`R.raw`). **API (implementada en M20, la usan M22 y M24):** `POST /api/media` multipart con el campo `archivo` y la cabecera `X-Usuario-Id` (401 sin ella; no se consulta ms-usuarios: cualquier id sirve para subir, los permisos se revisan al guardar la receta o el curso). Acepta `image/jpeg`/`image/png`/`image/webp` hasta 10 MB y `video/mp4` hasta 100 MB, según el `Content-Type` de la parte (la app debe mandarlo); otro tipo → 415, más grande → 413, sin archivo → 400. Responde 201 `{"url":"/media/<uuid>.<ext>","tipo":"IMAGEN"|"VIDEO"}` (extensiones `jpg`, `png`, `webp`, `mp4`). `GET /media/{archivo}` responde 200 con su `Content-Type`, 206 con `Range`, 404 si no existe y 400 si el nombre no es `[A-Za-z0-9-]+.(jpg|png|webp|mp4)`; `Cache-Control: max-age` de 30 días (los nombres no se reutilizan). Carpeta `app.media.dir=${MEDIA_DIR:./uploads}`. No se borran archivos huérfanos (si se borra o cambia la receta, el archivo queda en disco).
- **Recetas unificadas (M22–M23):** se queda la pantalla Recetas (mosaico + detalle con video) y pasa a ms-recetas; se borran el Recetario Martini (`RecetarioNubeScreen`) y `RecetasDescubreRepositoryLocal`. Las recetas locales pasan a la semilla de ms-recetas con ids desde 100. **API (implementada en M22, la usa M23):** `RecetaRequest` y `RecetaResponse` ya **no** tienen `productoMartini`; traen `productos` (lista de ids del catálogo de la app: `ariba-choc`, `caravella-cream`, `decor-up`, `orasi-barista`, `maxime-butter`; hasta 8; en la respuesta siempre lista, vacía si no hay), `imagen` y `video` (opcionales; `null` = sin archivo). `imagen`/`video` valen o un **nombre de recurso del APK** (`[a-z][a-z0-9_]*`, ej. `receta_cioccolato`, `video_don_saco_roto_1`) o el **camino de M20** (`/media/<uuid>.jpg|png|webp` para imagen, `/media/<uuid>.mp4` para video); otra cosa (URL completa, texto vacío, extensión cambiada) → 400 con `errores.imagen`/`errores.video`. La respuesta agrega `recetaDelDia` (solo la fija la semilla; en el request se ignora, igual que `oficial`). Migraciones `V4__multimedia_y_productos.sql` (columnas y paso de `producto_martini` a `productos`) y `V5__recetas_de_la_app.sql` (10 recetas, ids 100–109, y foto para las 5 de V2). Semilla: 15 recetas; las de "Master Martini Oficial" (`autor_nombre`) son oficiales y sin `autorId` (solo ADMIN las edita o borra); las de Don Saco Roto y Valentina Soto son de la comunidad, sin `autorId` (nadie las ve como propias; solo ADMIN las borra). Receta del día: la 100. Una receta nueva toma el id 110 en adelante. **Ids antiguos (app) → nuevos:** 100→100 (Torta Bianca), 1→101 (Copa Gianduja), 6→102 (Kuchen de Nuez, video 1), 7→103 (Huevos Marinados, video 2), 8→104 (Torta Hojarasca), 2→105 (Praliné Maracuyá), 3→106 (Danish Roll), 9→107 (Croissant Bicolor), 4→108 (Gelato Pistacho & Mango), 5→109 (Tartaleta Caravella). Lo que se perdió al pasar a columnas: `tiempo` queda en minutos (`"15' (24h reposo)"` → 15), `porciones` en número (la unidad "copas", "bombones"… no se guarda; el gelato "1.5 litros" queda `null`), `haceCuanto` sale de `fechaCreacion`, los colores de categoría los pone la app, y las `imagenUri` externas (gstatic, jumpseller) no pasaron: esas recetas usan su `imagenRes`.
- **Video (M21, implementada):** los videos se ven completos en su proporción (verticales y horizontales, sin recortar) y tienen pantalla completa que gira según la orientación del video. **Uso (lo usan M23 y M24):** siempre `ui/components/MartiniVideoPlayer` (no crear otro player). Recibe `videoRes` (`R.raw`) o `videoUri` (`content://` o `http://…/media/…`), y `altoMaximo` (por defecto el 60% del alto de pantalla). El componente decide su alto (ancho disponible / proporción del video, con tope): el llamador le pasa solo `Modifier.fillMaxWidth()` (más `clip`, si quiere), **no** un alto fijo ni `aspectRatio`. Los botones de silencio y pantalla completa van abajo a la derecha. La lógica pura está en `model/ProporcionVideo.kt`. `MainActivity` declara `android:configChanges="orientation|screenSize|screenLayout|smallestScreenSize|keyboardHidden"`: girar no recrea la actividad (así la pantalla completa no pierde el player ni el estado de los formularios).
- **Dirección (M19, implementada):** región y comuna se eligen de listas (16 regiones, 346 comunas, en `app/src/main/assets/regiones_comunas.json`, de norte a sur, comunas en orden alfabético); el texto libre queda solo para calle y número. **API:** `UsuarioRequest`/`UsuarioResponse` de ms-usuarios traen `region`, `comuna` y `direccion` (texto, opcionales en el servidor, máx. 60/60/150, migración `V5__direccion.sql`); se guarda el **nombre completo** de la región tal como está en el JSON (ej. `"Región Metropolitana de Santiago"`), no un código. En `PUT` un `null` conserva el valor (como los demás campos). Los usuarios antiguos y semilla quedan sin dirección (`null`). **En la app:** `RegionesRepository`/`RegionesRepositoryLocal`, `ValidadorAuth.validarDireccion` (claves `REGION`, `COMUNA`, `DIRECCION`; `validarRegistro` la incluye), `DireccionViewModel` (con `DireccionViewModel.Factory`, se crea con `viewModel(factory = …)`) y el componente `ui/components/SelectorDireccion`. En el perfil la dirección se carga de `GET /api/usuarios/{id}` al abrir "Gestión de la cuenta" (no se guarda en DataStore) y una dirección vacía se puede guardar; a medias, no.
- **Cursos desde la app (M24–M25):** chef y admin crean cursos con portada, módulos, lecciones con texto y video, y quiz; los editan y borran con los permisos de M17.
- **Cursos en la app (M11):** el catálogo y el progreso vienen solo de ms-cursos (`CursoRepositoryRemoto`); `CursoRepositoryLocal` se borró. El id de usuario llega a `CursosViewModel.establecerUsuario()` desde `MainActivity` (`mainViewModel.usuarioIdRemoto`, que se carga de DataStore `usuarioIdGuardado` al abrir la app y se pone en null al cerrar sesión). La membresía Pro sigue siendo local y de demostración.
- **API de ms-cursos (M10, la usan M11 y M14):** ids de cursos (1–7) y lecciones (101…705) iguales a los de la app. `precio` es un entero en CLP (0 = gratis; la respuesta trae `esGratuito`), colores `#RRGGBB`, `imagen` = nombre del drawable, `especialidades` = nombres de `EspecialidadCurso`. `GET /api/cursos` ya trae las lecciones de cada curso. Una inscripción está terminada cuando `fechaTermino` no es null (`terminada: true`).
- **Certificados (M14):** uno por inscripción terminada, emitido por ms-cursos (`V5__certificados.sql`). ms-cursos no consulta ms-usuarios: la app manda `usuarioNombre` en `POST /api/inscripciones/{id}/quiz` (sale de `mainViewModel.nombreUsuario` vía `CursosViewModel.establecerNombre`); sin nombre se imprime "Estudiante Master Martini". El certificado guarda una copia de los datos del curso. Código público `MM-XXXX-XXXX`, verificable con `GET /api/certificados/{codigo}`.
- **Recuperación de contraseña (M09):** sin servidor de correo; el código de 6 dígitos se imprime en la consola de ms-usuarios (`[RECUPERACION] Código para <correo>: <código>`). `POST /api/usuarios/recuperar` `{correo}` → siempre 202; `POST /api/usuarios/restablecer` `{correo, codigo, nuevaClave}` → 200 / 400 con el mismo mensaje en `errores.codigo` para código incorrecto, expirado, ya usado o correo inexistente. Vale 15 minutos, un solo uso, pedir otro invalida el anterior y 5 intentos fallidos lo invalidan. Tabla `codigo_recuperacion` (`V4__codigo_recuperacion.sql`).

## Estado inicial (revisión del 01-12-2026)

- La app compila; 79/79 pruebas de la app, 25/25 de ms-usuarios y 19/19 de ms-recetas en verde. Cobertura de la lógica: 95%.
- Puntaje estimado con la pauta: ≈80%. Pendientes principales: roles, recuperación de contraseña real, `MainViewModel` sobredimensionado, validaciones de login dentro de la UI, cursos sin contenido ni diseño, sin certificados, comunidad y cursos solo en memoria.
- Detalle completo de la revisión original: `docs/REVISION.md`.

## Pendientes opcionales (sin tarea asignada)

- Mover las claves del keystore de `app/build.gradle.kts` a `local.properties` (la pauta exige entregar el `.jks`, así que hay que documentar cómo compilar el release).
- Persistir la comunidad (publicaciones, comentarios, likes), hoy solo en memoria: Room o un `ms-comunidad`.
- Pruebas de UI con Compose para los flujos principales.

## Registro de sesiones

<!-- Formato de cada entrada:
### Mxx — título (fecha)
- Hecho: ...
- Decisiones: ... (y copiarlas arriba si afectan a otras tareas)
- Pendiente / problemas: ...
-->

### M01 — Entorno y README (02-12-2026)
- Hecho: `gradlew` convertido a LF y con permiso de ejecución (`chmod +x`); `.gitattributes` creado (`gradlew text eol=lf`, `*.bat text eol=crlf`). README: requisito de JDK 17 o 21 para los microservicios (síntoma con 25+ y cómo elegir `JAVA_HOME` en Mac); tabla de pruebas corregida a `UsuarioYPostresRepositoryTest`.
- Verificación: `./gradlew --version` funciona; `./gradlew testDebugUnitTest` en verde, 79/79 (ejecutado con JDK 17).
- Decisiones: el kit (`AGENTS.md`, `CLAUDE.md`, `docs/PROGRESO.md`, `docs/REVISION.md`, `docs/mejoras/`) se copió a la raíz del proyecto desde `../kit-agentes`.
- Pendiente / problemas: la carpeta local no es un repositorio git, así que `git update-index --chmod=+x gradlew` no se pudo ejecutar; hacerlo al pasar los cambios al repo (`.gitattributes` ya fija el LF).

### M02 — Código muerto y renombrar cursos (02-12-2026)
- Borrado (sin usos alcanzables desde el NavHost de `MainActivity`):
  - `navigation/AppNavigation.kt`: NavHost propio de la Guía 11; nadie llamaba a `AppNavigation()`.
  - `ui/screens/RegistroScreen.kt`: solo lo usaba `AppNavigation` (en `MainActivity` era un import sin uso). La ruta `Screen.Registro` sigue usando `LoginRegistroScreen` en modo REGISTRO.
  - `ui/screens/ResumenScreen.kt`, `Screen.Resumen` y su `composable`: ninguna pantalla navegaba a `Screen.Resumen`; solo `AppNavigation` lo alcanzaba.
- Conservado: `UsuarioViewModel` (lo usa `LoginRegistroScreen` para guardar nombre/handle/correo al registrarse, y tiene pruebas en `UsuarioYPerfilViewModelTest`); `Screen.Registro` (se navega desde `PerfilFotoScreen`).
- Renombrado: `PantallaAnimaciones` → `CursosScreen` (`ui/screens/CursosScreen.kt`); `Screen.Animaciones` → `Screen.Cursos` con ruta `"cursos_page"`. Referencias actualizadas en `MainActivity`, `HomeScreen` y `FloatingBottomBar`.
- Pendiente / problemas: varios `.kt` tienen saltos de línea CRLF (p. ej. `MainViewModel.kt`, `HomeScreen.kt`, `LoginRegistroScreen.kt`); ojo con `sed` y patrones con `$`. Se podría normalizar con `* text=auto` en `.gitattributes` (fuera del alcance).

### M04 — Interfaces de repositorio (02-12-2026)
- Hecho: `RecetaRepository`, `UsuarioRepository`, `PostresRepository` y `ProductRepository` ahora son `interface` (mismo archivo, mismas firmas). Implementaciones nuevas: `RecetaRepositoryRemoto`, `UsuarioRepositoryRemoto`, `PostresRepositoryRemoto` (Retrofit, reciben la API por constructor) y `ProductRepositoryLocal` (catálogo en memoria), cada una en su archivo en `repository/`.
- ViewModels: reciben la interfaz por constructor con la implementación como valor por defecto (`AuthViewModel`, `RecetasRemotasViewModel`, `PostresViewModel`). `MainViewModel` ahora recibe `productRepository: ProductRepository = ProductRepositoryLocal()` en vez de instanciar `ProductRepository()` en línea.
- Pruebas: las de ViewModel ya mockeaban por tipo (ahora la interfaz, sin cambios); las de repositorio construyen `...Remoto(api)`. `./gradlew testDebugUnitTest` en verde (79 originales + 17 de `ValidadorAuthTest` de M03).
- Decisiones: el valor por defecto `categoria: String? = null` de `obtenerRecetas` vive en la interfaz (Kotlin no permite redefinirlo en el `override`). Patrón a seguir para `CursoRepository` (M05/M11): interfaz `CursoRepository` + `CursoRepositoryLocal` / `CursoRepositoryRemoto`.
- Pendiente / problemas: M03 y M04 se trabajaron a la vez en la misma carpeta; dos `gradlew` simultáneos comparten `app/build` y una corrida falló sin causa propia (al repetirla quedó en verde).

### M03 — ValidadorAuth (02-12-2026)
- Hecho: nuevo `model/ValidadorAuth.kt` (`object`) con `validarLogin(correo, clave)` y `validarRegistro(nombre, correo, clave, confirmacion, telefono, direccion, rut)`, que devuelven `Map<campo, mensaje>` con los mismos mensajes de antes. Las claves del mapa son constantes del objeto (`ValidadorAuth.CORREO`, `CLAVE`, `NOMBRE`, `CONFIRMACION`, `TELEFONO`, `DIRECCION`, `RUT`). Los dos `validar()` de `LoginRegistroScreen` ahora solo llaman al validador y asignan los errores; se quitó el import de `android.util.Patterns`.
- Pruebas: `model/ValidadorAuthTest.kt`, 17 casos (válido e inválido por cada regla). `./gradlew testDebugUnitTest` en verde: 96/96 (79 previas + 17).
- Decisiones: el formato de correo ahora usa `ValidacionesChile.esCorreoValido` (Regex) en vez de `Patterns.EMAIL_ADDRESS`, para que funcione en pruebas JVM. Es algo más estricto (exige un dominio final de 2+ letras, p. ej. `.cl`); los mensajes no cambian. `ValidacionesChile.normalizarTelefono/normalizarRut` siguen en la pantalla solo para formatear los datos al enviar el registro, no para validar.
- Pendiente / problemas: el proyecto no tiene `local.properties`; para compilar desde la terminal hay que exportar `ANDROID_HOME=~/Library/Android/sdk` (además de `JAVA_HOME` con JDK 17). La carpeta sigue sin ser un repo git, así que no se creó la rama `mejora/M03`.

### M10 — Microservicio ms-cursos (02-12-2026)
- Hecho: `microservicios/ms-cursos` (Spring Boot 4.0.6, Java 17, mismo `pom` y capas que ms-recetas, puerto 8083). Entidades `Curso`, `Leccion` (orden por `numero`) e `Inscripcion` (usuarioId, curso, fechas y lecciones completadas en la tabla `inscripcion_lecciones`). Endpoints: CRUD de `/api/cursos`, `POST /api/cursos/{id}/inscripciones`, `GET /api/inscripciones?usuarioId=`, `PUT /api/inscripciones/{id}/lecciones/{leccionId}`. Flyway `V1` (esquema) y `V2` (7 cursos y 38 lecciones generados desde `crearCursosIniciales()`, con rating, reseñas, precio, colores y badges). README de la raíz y de `microservicios/` actualizados; carpeta `ms-cursos` (18 peticiones) y variable `baseCursos` en la colección Postman.
- Verificación: `mvn test` con JDK 17 → 47/47 en verde (service 19, controller 26, integración 2). `mvn spring-boot:run -Dspring-boot.run.profiles=h2` levanta en 8083, aplica V1 y V2, y `curl localhost:8083/api/cursos` devuelve 7 cursos y 38 lecciones; el flujo inscribir → 409 duplicado → completar las 4 lecciones → `terminada: true` se probó con curl.
- Decisiones:
  - Inscripción repetida → 409; DELETE de un curso con inscripciones → 409 (no se pierde el progreso).
  - Completar una lección de otro curso → 404; completarla dos veces no cambia nada ni mueve la fecha de término.
  - PUT de curso sincroniza las lecciones por `numero` (las existentes conservan su id y el progreso).
  - No se valida que el `usuarioId` exista en ms-usuarios (servicios independientes, sin llamadas entre ellos).
  - `CursosIntegracionTest` (`@SpringBootTest` con H2 en memoria) comprueba que Flyway y `ddl-auto=validate` calzan con las entidades y que crear cursos después de la semilla no choca con los ids explícitos.
- Pendiente / problemas: si un PUT agrega lecciones a un curso, las inscripciones ya terminadas siguen con `fechaTermino` (no se recalcula). No se probó con MySQL real (solo H2 en modo MySQL). El `.gitignore` no excluye `ms-*/data/` (la base H2 del perfil h2) ni `target/`; revisarlo al pasar al repo.

### M05 — CursosViewModel (02-12-2026)
- Hecho: `repository/CursoRepository.kt` (interfaz, `obtenerCursos()`) y `CursoRepositoryLocal.kt` con los 7 cursos y 38 lecciones movidos tal cual desde `MainViewModel.crearCursosIniciales()`. Nuevo `viewmodel/CursosViewModel.kt` con `CursosUiState(cursos, inscritos, suscritoPro)` e `inscribirCurso`, `comprarCurso`, `completarLeccion`, `toggleSuscripcionPro` y `cancelarSuscripcionPro`. `MainViewModel` ya no tiene estado, acciones ni datos de cursos (1.476 → 1.226 líneas); solo queda la preferencia `notifRecetasYCursos`, que es de Configuración.
- Pantallas: `MainActivity` crea `cursosViewModel` a nivel de Activity (igual que `mainViewModel`) y se lo pasa a `CursosScreen`, que sigue recibiendo `mainViewModel` solo para `navigateBack()`. `PerfilFotoScreen` leía `mainViewModel.cursos` sin usarlo: se quitó. Al eliminar la cuenta (`ConfiguracionUsuarioScreen`) se llama `cursosViewModel.cancelarSuscripcionPro()` para mantener el comportamiento anterior (`eliminarCuentaUsuario()` apagaba Pro); obtiene la instancia de la Activity con `viewModel(viewModelStoreOwner = LocalActivity.current as ComponentActivity)`, como ya hacía con `AuthViewModel`.
- Pruebas: la prueba de cursos salió de `MainViewModelTest`; nuevo `CursosViewModelTest` (7 casos, repositorio con MockK + chequeo de `CursoRepositoryLocal`). `./gradlew assembleDebug testDebugUnitTest` en verde: 102/102 (96 − 1 movida + 7). README: árbol de carpetas y tabla de pruebas actualizados (también se agregó `ValidadorAuthTest` de M03, que faltaba).
- Decisiones: `CursoRepository.obtenerCursos()` es síncrona porque los datos están en memoria. **M11 debe cambiarla** a `suspend` + `Result<List<CursoGastronomico>>` (como los otros repositorios remotos) y agregar `cargando`/`error` a `CursosUiState`; las inscripciones y el progreso pasarán a venir de ms-cursos (ver la decisión "API de ms-cursos" arriba).
- Pendiente / problemas: no se probó la pantalla en un emulador (la verificación de la tarea es compilación + pruebas); el cambio de la UI es solo de dónde lee el estado. El 95% de cobertura del README es de la revisión original y no se volvió a medir.

### M11 — App conectada a ms-cursos (02-12-2026)
- Hecho: `CursoDto`, `LeccionDto`, `InscripcionRequest`, `InscripcionDto` en `Dtos.kt`; `CursoApiService` (listar, inscribir, inscripciones de usuario, completar lección); `ApiConfig.URL_MS_CURSOS` (8083) y `RetrofitClient.cursoApi`. `CursoRepository` pasa a `suspend` + `Result` con `obtenerCursos`, `obtenerInscripciones`, `inscribir`, `completarLeccion`; implementación `CursoRepositoryRemoto` con `llamadaSegura`, y `repository/CursoMapper.kt` convierte DTO → modelo (precio 7990 → "$7.990 CLP", "#RRGGBB" → Long ARGB, nombre de imagen → drawable con un `when` explícito). Modelo nuevo `InscripcionCurso` en `GastronomiaModels.kt`.
- `CursosViewModel`: `CursosUiState` con `cargando`, `error`, `mensaje`, `inscripciones` (por curso), `usuarioId` y `pedirLogin`; `inscritos` se deriva de las inscripciones. Las lecciones completadas del servidor se fusionan en el catálogo, así `CursosScreen` casi no cambió. Las escrituras pasan por un `Mutex`: abrir una lección inscribe y "Marcar como completada" espera a que termine (sin 409 por doble inscripción); completar sin inscripción previa inscribe primero. Si inscribir falla (p. ej. 409) se recargan las inscripciones. Al terminar un curso se muestra "¡Felicitaciones! Terminaste el curso.".
- Pantalla: estados de carga, error con "Reintentar" (reutiliza `EstadoError` de `RecetarioNubeScreen`) y vacío; mensajes con Toast; diálogo "Inicia sesión" para invitados que lleva a `Screen.Login`. `comprarCurso(cursoId, activarPro)` ahora activa Pro dentro del ViewModel y solo con sesión (antes un invitado podía activar Pro).
- Pruebas: `CursoRepositoryRemotoTest` (9: 200 con conversión, inscripciones, 201, 404, 409, sin conexión ×2, mapper) y `CursosViewModelTest` reescrito con mocks de la interfaz (15). `./gradlew assembleDebug testDebugUnitTest` en verde: 119/119 (102 − 7 anteriores de cursos + 15 + 9).
- Verificación contra el servidor real: no hay emulador (AVD) creado en este equipo, así que la prueba manual en emulador **no se hizo**. En su lugar, con ms-cursos corriendo (perfil h2) se ejecutó una prueba temporal (ya borrada) con `CursoRepositoryRemoto` + Retrofit/Gson reales: 7 cursos y 38 lecciones bien convertidos (precios, especialidades, colores, imágenes), inscripción al curso 4, completar 401 y 402, 409 al repetir, y con un repositorio nuevo (= app reabierta) las inscripciones traen `[401, 402]`.
- Decisiones: se **borró `CursoRepositoryLocal`**; los datos viven solo en la semilla de ms-cursos (`V2__datos_iniciales.sql`) para no mantener dos copias. Sin servidor, la pantalla muestra el error con "Reintentar", igual que el Recetario Martini.
- Pendiente / problemas: hacer la prueba manual en emulador (inscribirse, completar 2 lecciones, cerrar y abrir la app). La membresía Pro no se guarda (se pierde al cerrar la app); si debe persistir, guardarla en DataStore o en ms-usuarios. `PerfilFotoScreen` no muestra cursos (no lo hacía antes); M14 podría mostrar ahí los terminados.

### M12 — Diseño de la pantalla de cursos (02-12-2026)
- Hecho (`ui/screens/CursosScreen.kt`, la lógica de estado y navegación no cambió):
  - Catálogo: encabezado "Master Martini Academy", carrusel horizontal (`LazyRow`) "Mis cursos en progreso" con barra de progreso, buscador con ícono y filtro de especialidad como fila de `FilterChip` (antes un menú desplegable). Tarjeta: portada con badge circular de siglas en el color del curso (`colorBadgeHex`) y badge "Gratis" / `descuentoBadge` / "Pro"; fondo `colorFondoCardHex`; chips de especialidad; chef; estrellas con media estrella + reseñas ("4,8 (2.431 reseñas)"); nivel, duración y `leccionesCount` con íconos; precio con `precioOriginal` tachado.
  - Detalle: portada con badges, título, valoración, ficha (chef, nivel, duración/lecciones, insumo clave), aviso "Curso terminado" si la inscripción está terminada, "Sobre este curso" con `descripcionDetallada` y lecciones con ícono de estado (candado / play / check).
  - Animaciones: `animateFloatAsState` en la barra de progreso; al completar una lección, el botón se convierte en un sello "Lección completada" con rebote (`AnimatedContent` + `spring`), y el ícono de la lección cambia con escala y fundido.
  - Colores solo del tema: `MaterialTheme.colorScheme` (primary/secondary/containers, que en `Theme.kt` son los Martini) más `MartiniGoldAccent` (estrellas) y `MartiniWhite` (siglas). Los únicos `Color(...)` envuelven los colores que vienen en los datos del curso. Modo oscuro: el fondo de tarjeta pasa a un tinte del color del badge sobre `surface` (el pastel claro no se leería); se detecta con la luminancia del fondo del tema porque la app tiene su propio interruptor de modo oscuro.
- Datos: nueva migración `ms-cursos/V3__ratings_y_portadas.sql` (V2 intacta): ratings 4,3–5,0 todos distintos, portadas propias `curso_gelato_orasi` (curso 4) y `curso_mousse_bravocrem` (curso 7), imágenes que ya existían sin usarse, y `precio_original` 14.290 para el curso 5 ("30% OFF"). `CursosIntegracionTest` lo verifica.
- Verificación: `./gradlew assembleDebug testDebugUnitTest` en verde (119/119); `mvn test` de ms-cursos 47/47.
- Pendiente / problemas:
  - **Capturas no tomadas**: no hay emulador (AVD) en este equipo; faltan las 6 capturas (catálogo, detalle y lección, claro y oscuro) en `docs/capturas/`. La pantalla no se ha visto corriendo, solo compilada.
  - El curso 2 sigue usando `receta_ricette_hero` (foto de receta): no hay imagen propia para Decor Up.
  - "Compra de demostración." en el diálogo de compra se mantuvo (es una compra simulada).

### M13 — Contenido, módulos y quiz de los cursos (02-12-2026)
- Hecho (backend, `ms-cursos`): migración nueva `V4__modulos_contenido_y_quiz.sql` (V1–V3 intactas):
  - Tabla `modulos` (2–3 por curso; el curso 4 tiene 2 porque solo tiene 4 lecciones) y columnas `lecciones.modulo` y `lecciones.video`.
  - Texto real en las 38 lecciones con el formato `# Objetivo` / `# Insumos` / `# Paso a paso` / `# Errores comunes`, en contexto de productos Martini (Ariba, Decor Up, Maxime, OraSì, Mirall, Bravo Crem). La lección 403 cambia de título a "Mantecación y Endurecimiento a -14°C" para calzar con el texto.
  - Un video por curso (lecciones 103, 203, 304, 403, 502, 603, 703).
  - Tabla `preguntas` con 5 preguntas de 4 opciones por curso. La respuesta correcta está repartida en las 4 posiciones.
  - `inscripciones.quiz_aprobado` y `quiz_porcentaje`; las inscripciones que ya estaban terminadas quedan con el quiz aprobado.
- Backend, lógica:
  - Entidades `Modulo` (`@Embeddable`) y `Pregunta`.
  - `CorreccionQuiz`: corrige solo en el servidor, aprueba con `correctas * 100 >= 60 * total`, sin redondeos.
  - Endpoint `POST /api/inscripciones/{id}/quiz`: 409 si faltan lecciones, 400 si las respuestas no calzan con las preguntas, 404 si la inscripción no existe. Guarda el mejor porcentaje.
  - **Regla de término nueva:** todas las lecciones completadas y el quiz aprobado. Se aplica tanto al completar la última lección como al rendir el quiz.
  - `CursoResponse` incluye `modulos` y `preguntas` sin la respuesta correcta.
  - `CursoRequest` acepta `modulos` opcionales, y cada lección acepta `modulo` y `video`.
- Hecho (app):
  - Datos: DTOs y modelos `ModuloCurso`, `PreguntaQuiz`, `ResultadoQuiz`, más campos de quiz en `InscripcionCurso`. `videoLeccion()` mapea el nombre del video a `R.raw` con un `when` explícito.
  - Repositorio: `CursoRepository.enviarQuiz`.
  - `model/QuizCurso.kt`: `QuizEnCurso` y `ValidadorQuiz` (preguntas sin responder → `Map<campo, mensaje>`; respuestas en orden).
  - `model/ContenidoLeccion.kt`: `bloquesLeccion()` divide el texto en títulos, viñetas, pasos y párrafos.
  - `CursosViewModel`: `abrirQuiz`, `elegirRespuesta`, `enviarQuiz`, `reintentarQuiz` y `cerrarQuiz`. El mensaje "¡Felicitaciones! Terminaste el curso." ahora sale al aprobar el quiz; al completar la última lección se avisa que falta el quiz.
- Pantalla (`CursosScreen.kt`):
  - Detalle: lecciones agrupadas por módulo, tarjeta "Quiz final" (bloqueado / disponible / aprobado con %) y botón "Rendir quiz final" cuando no quedan lecciones.
  - Lección: el texto se dibuja con formato. "Marcar como completada" se habilita al llegar al final del contenido (scroll) o al reproducir el video; a `MartiniVideoPlayer` se le agregó el callback `onReproducir`. Se quitó el texto "en preparación".
  - Quiz: pantalla con opciones de radio, error por pregunta sin responder y resultado aprobado o reprobado con el detalle por pregunta, más "Intentar de nuevo" o "Repasar lecciones".
- Pruebas y verificación:
  - `mvn test` de ms-cursos: 75/75 (antes 47).
    - Nuevo `CorreccionQuizTest` (8): 100%, 3/5 = 60% aprueba, 2/5 reprueba, 0%, límite con 3 preguntas, 400 y 409.
    - Servicio (+7 de inscripción, +5 de módulos) y controller (+5 del quiz, +2 de módulos; se verifica que `respuestaCorrecta` no sale en el JSON).
    - La integración revisa la semilla V4 (módulos, 5 preguntas y contenido sin "en preparación") y el flujo lecciones → quiz reprobado → aprobado → terminado y guardado.
  - `./gradlew assembleDebug testDebugUnitTest`: 137/137 (antes 119).
    - `CursosQuizViewModelTest` (8), `QuizYContenidoTest` (6) y +4 en `CursoRepositoryRemotoTest`.
  - Prueba con curl contra un servidor real (otra instancia en el puerto 8093 con H2 en memoria): 7 cursos con 2–3 módulos, 5 preguntas y 1 video cada uno, y contenido de 785 a 1.045 caracteres por lección. En el curso 4: quiz antes de las lecciones → 409, respuestas incompletas → 400, 40% → no aprobado, 3/5 = 60% → aprobado y `terminada: true` guardado.
- Decisiones:
  - Las respuestas correctas nunca llegan a la app: la app valida que todo esté respondido y el servidor corrige. Así no se puede aprobar leyendo el JSON.
  - El quiz se puede repetir sin límite y se guarda el mejor porcentaje; reprobar después de aprobar no quita la aprobación.
  - Los módulos se guardan en una tabla aparte y no como columna de la lección, para que tengan título propio.
  - El quiz no se edita por la API (viene de la migración), para no ampliar el CRUD de cursos más allá de la tarea.
- Pendiente / problemas:
  - **Videos:** la app solo tiene dos videos en `res/raw` y ambos son recetas (Kuchen de Nuez y Huevos Marinados de Don Saco Roto). Se usa el de kuchen como "video de referencia de técnica de pastelería" en una lección por curso, y la pantalla lo dice. Falta grabar o conseguir un video propio por curso (agregar el `.mp4` a `res/raw`, su caso en `videoLeccion()` y una migración que actualice `lecciones.video`).
  - El texto de las lecciones es contenido didáctico general de pastelería redactado para el proyecto. Temperaturas y dosis son orientativas y la lección remite a la ficha técnica del producto; conviene que alguien del grupo lo revise.
  - La base H2 de `ms-cursos/data/` aplica V4 al reiniciar ms-cursos.
  - La prueba manual completando un curso entero en el emulador queda para el grupo.

### M07 — Roles en ms-usuarios (02-12-2026)
- Hecho (`microservicios/ms-usuarios`):
  - Enum `model/Rol` (`CLIENTE`, `CHEF`, `ADMIN`) y campo `rol` en `Usuario` (`@Enumerated(STRING)`, por defecto `CLIENTE`) y en `UsuarioResponse`, así el login y todas las respuestas traen el rol.
  - Migración nueva `V3__agregar_rol.sql` (V1 y V2 intactas): columna `rol VARCHAR(20) NOT NULL DEFAULT 'CLIENTE'`, Ana Pérez pasa a `CHEF`, demo queda `CLIENTE` explícito y se agrega `admin@mastermartini.cl` (`ADMIN`, hash BCrypt de `Admin2026`).
  - `UsuarioService.crear` fija `CLIENTE` siempre. `UsuarioRequest` no tiene campo `rol`, así que un `"rol"` en el JSON se ignora.
  - Endpoint `PUT /api/usuarios/{id}/rol` (`CambioRolRequest` con `@NotNull Rol`), `UsuarioService.cambiarRol(id, solicitanteId, req)`, excepción nueva `AccesoDenegadoException` → 403, y `MissingRequestHeaderException` → 401 en `GlobalExceptionHandler`.
  - Postman: 8 peticiones nuevas en `ms-usuarios` (login admin y login chef, que guardan `adminId`/`chefId` en variables de la colección, y cambio de rol 200/403/404/409/401/400). README de la raíz (tabla de endpoints y usuarios de prueba por rol) y `microservicios/README.md` (semilla con rol, tabla de roles, reglas del endpoint, curl) actualizados.
- Pruebas: `mvn test` con JDK 17 → **42/42** (antes 25).
  - `UsuarioServiceTest` +7: registro crea CLIENTE, login devuelve rol, admin cambia rol (200), no admin (403), solicitante inexistente (403), usuario inexistente (404), admin cambia su propio rol (409).
  - `UsuarioControllerTest` +8: rol enviado al registrarse se ignora, login con `rol`, 200, 403, 404, 409, sin cabecera 401, rol inválido o vacío 400.
  - Nueva `UsuariosIntegracionTest` (2, H2 en memoria + Flyway V1–V3): cada cuenta semilla inicia sesión con su clave del README y tiene su rol; registro → CLIENTE, un CHEF no puede cambiar roles y el admin lo cambia a CHEF.
- Verificación contra el servidor real: con una **copia** de `ms-usuarios/data/mastermartini_usuarios.mv.db` (perfil h2, puerto 8091), V3 se aplicó sobre la base existente y con curl: lista con roles; login admin con `"rol":"ADMIN"`; registro con `"rol":"ADMIN"` → creado como CLIENTE; cambio a CHEF 200; no admin 403; inexistente 404; propio 409; sin cabecera 401; `"JEFE"` 400. En esa base el admin quedó con **id 33** (no 4) porque ya había ids usados; por eso Postman toma el id del login.
- Decisiones:
  - Identificación del solicitante con la cabecera `X-Usuario-Id` (lo pide la tarea como opción simple). Sin la cabecera es 401 (no se sabe quién pide); con un id que no existe es 403 (no es un admin).
  - Un admin no puede cambiar su propio rol (409): evita dejar el sistema sin administradores. No se agregó una regla de "último admin" porque con esto basta.
  - Demo sigue siendo CLIENTE (es el usuario de prueba documentado para usar la app como cuenta normal); el admin es una cuenta aparte.
- Pendiente / problemas:
  - La base H2 local `ms-usuarios/data/` aplica V3 la próxima vez que se levante ms-usuarios (no se tocó el archivo original).
  - Los demás endpoints (`PUT`/`DELETE /api/usuarios/{id}`, listar usuarios) siguen sin control por rol; la tarea no lo pedía. M08 usará el `rol` del login en la app (ya existe un `_rolUsuario` de texto en `MainViewModel`, hoy con "Modo Invitado"; revisar si conviene reemplazarlo).
  - No se probó con MySQL real (solo H2 en modo MySQL); `ALTER TABLE ... ADD COLUMN ... NOT NULL DEFAULT` es válido en MySQL 8.

### M15 — Pruebas de persistencia local (02-12-2026)
- Hecho:
  - `EstadoDataStore` recibe un `DataStore<Preferences>` por constructor; el constructor secundario `EstadoDataStore(context)` usa el `Context.dataStore` de siempre (archivo `preferencias_usuario`, mismas claves), así no se pierde lo guardado.
  - `EstadoViewModel(application, estadoDataStore)` + constructor secundario `EstadoViewModel(application)`, que es el que busca `viewModel()`: `MainActivity`, `SettingsScreen`, `PerfilFotoScreen` y `LoginRegistroScreen` no cambiaron.
- Pruebas: `./gradlew assembleDebug testDebugUnitTest createDebugUnitTestCoverageReport` en verde con JDK 17, **154/154** (137 + 17).
  - Nuevo `data/EstadoDataStoreTest` (8): DataStore real con `PreferenceDataStoreFactory.create` sobre un archivo de `TemporaryFolder`. Valores por defecto, guardar sesión, guardar sesión con datos vacíos (mantiene los anteriores), cerrar sesión (borra datos e id), modo especial, escala y onboarding, datos que sobreviven a cerrar y abrir el DataStore, y nombres de clave sin cambios (si alguien renombra una clave, la prueba falla).
  - Nuevo `viewmodel/EstadoViewModelTest` (9) con `EstadoDataStore` mockeado (Flows = `MutableStateFlow`): carga por defecto, carga de lo guardado, sigue cambios, `guardarSesion` (iniciar y cerrar), `alternarEstado` (en ambos sentidos; el mensaje se oculta a los 2 s con `advanceTimeBy`), `guardarEscalaFuente` y `marcarOnboardingFuenteMostrado`.
- Cobertura de líneas (JaCoCo): paquete `data` sin `data/remote` **89,1%** (49/55); `EstadoViewModel` (todas sus clases) **≈92%**; lógica (`viewmodel`+`repository`+`model`+`ui/utils`) **98,5%**. Lo que queda sin cubrir es `Context.dataStore` y los constructores que reciben `Context`/`Application` (necesitan Android real) y la línea de cierre de los `collect` que nunca terminan.
- Decisiones: se mantuvo `AndroidViewModel` con constructor secundario en vez de una Factory para no tocar las 4 pantallas que lo obtienen con `viewModel()`. Las pruebas del DataStore usan `runBlocking` y un scope `Dispatchers.IO` propio (se cancela en `@After`), porque DataStore permite una sola instancia activa por archivo.
- Pendiente / problemas: no se probó en emulador (no hay AVD), pero la app usa el mismo archivo y las mismas claves, y la prueba de nombres de clave lo cubre. El README ahora dice 98,5% (medido hoy) en vez del 95% de la revisión original.

### M14 — Certificados (02-12-2026)
- Hecho (backend, `ms-cursos`):
  - Migración nueva `V5__certificados.sql` (V1–V4 intactas): tabla `certificados` con `codigo` único, `inscripcion_id` único (así no se duplica), usuario, nombre, curso, chef, horas y fecha de emisión.
  - Entidad `Certificado`, `CertificadoRepository`, `CertificadoService` (emitir, listar, verificar) y `CertificadoController`. Endpoints `GET /api/certificados?usuarioId=` y `GET /api/certificados/{codigo}` (verificación pública: 404 si no existe, acepta minúsculas).
  - `InscripcionService` emite el certificado cada vez que una inscripción queda terminada, tanto al aprobar el quiz como en el caso raro de completar la última lección con el quiz ya aprobado. `ResultadoQuizResponse` trae `certificado`, que es null si el curso no está terminado. `QuizRequest` acepta `usuarioNombre` opcional (máx. 100 caracteres).
  - Horas: se redondea la duración del curso ("3h 20m" → 3, "5h 30m" → 6, mínimo 1). Código `MM-XXXX-XXXX` con `SecureRandom`, sin caracteres confundibles; si sale repetido se genera otro.
  - Postman: el "Quiz aprobado" manda el nombre y guarda `codigoCertificado`. Se agregaron listar (200), verificar (200), código inexistente (404) y listar sin `usuarioId` (400). README de la raíz y `microservicios/README.md` actualizados.
- Hecho (app):
  - `CertificadoDto` y el campo `certificado` en `ResultadoQuizDto`; `CursoApiService.certificadosDeUsuario`; `CursoRepository.obtenerCertificados`, y `enviarQuiz` con `usuarioNombre`.
  - Modelo `model/Certificado.kt` con `FormatoCertificado` (fecha en español, horas, nombre seguro del PDF).
  - `CursosViewModel`: `certificados`, `cargandoCertificados`, `errorCertificados`, `certificadoNuevo` y `nombreUsuario`; funciones `cargarCertificados`, `establecerNombre` y `cerrarFelicitacion`. Los certificados se cargan al iniciar sesión y se limpian al cerrarla. La felicitación sale solo la primera vez que el curso queda terminado.
  - `ui/screens/CertificadosUi.kt`:
    - `PantallaFelicitacion`: trofeo con rebote (`Animatable` + `spring`), confeti en `Canvas` con `rememberInfiniteTransition`, y el certificado entra con `AnimatedVisibility`.
    - `TarjetaCertificado`: estilo diploma, con los colores de marca.
    - `SeccionMisCertificados`: carga, error con "Reintentar", estado vacío con "Ver cursos", y un diálogo con "Compartir PDF".
  - `CursosScreen` muestra la felicitación antes que el quiz; el botón atrás la cierra. `PerfilFotoScreen` recibe `cursosViewModel` y muestra «Mis certificados» bajo el encabezado (solo con sesión); al abrir el perfil se refrescan los certificados.
  - `ui/utils/CertificadoPdf.kt`: PDF A4 horizontal con `PdfDocument` (marco verde y dorado, logo `R.drawable.logo`, nombre, curso, chef, horas, fecha, sello y código). Se guarda en `cacheDir/certificados/` y se comparte con `Intent.ACTION_SEND` usando el `FileProvider` existente (`cache-path "."` ya lo cubría, sin cambios en el manifiesto).
- Pruebas y verificación:
  - `mvn test` de ms-cursos (JDK 17): **94/94** (antes 75).
    - Nuevo `CertificadoServiceTest` (9): creación con datos, no duplicado, nombre por defecto, código repetido, listado que completa los que faltan, verificación 200/404 y horas.
    - Nuevo `CertificadoControllerTest` (5): 200, lista vacía, 400 sin `usuarioId`, verificación 200 y 404.
    - `InscripcionServiceTest` +3 (emite al aprobar con el nombre; no emite al reprobar ni sin terminar) y `InscripcionControllerTest` +2 (sin nombre → null; nombre > 100 → 400).
    - La integración comprueba V5, emisión, no duplicado, listado y verificación.
  - `./gradlew assembleDebug testDebugUnitTest` (JDK 17): **171/171** (antes 154). Nuevos `CertificadosViewModelTest` (8) y `CertificadoTest` (4), más 5 en `CursoRepositoryRemotoTest`.
  - Contra un servidor real (instancia temporal en el puerto 8093 con H2 en memoria, ya detenida): Flyway aplicó V1–V5. En el curso 4:
    - Quiz con lecciones pendientes → 409; reprobado → sin certificado; aprobado → certificado con "Ana Pérez", 3 horas y código `MM-…`.
    - Repetir el quiz con otro nombre → mismo código y mismo nombre. Listar → 1.
    - Verificar → 200 (también en minúsculas); `MM-0000-0000` → 404; sin `usuarioId` → 400; nombre de 101 caracteres → 400.
- Decisiones:
  - El nombre lo manda la app en el quiz, porque ms-cursos no llama a ms-usuarios (decisión de M10). Queda el nombre del primer envío que termina el curso; un cambio de nombre posterior no modifica certificados ya emitidos.
  - Los cursos terminados antes de M14 reciben su certificado al listar (`GET /api/certificados?usuarioId=`), con el nombre por defecto. Por eso ese GET puede escribir; es idempotente.
  - La verificación pública es solo por API (sin página web). El PDF indica la ruta del endpoint junto al código.
- Pendiente / problemas:
  - **No se probó en emulador** (no hay AVD): faltan la prueba manual (terminar un curso, ver la felicitación, ver el certificado en el perfil y compartir el PDF) y ver el PDF generado. El código de UI y PDF solo está compilado.
  - La base H2 local `ms-cursos/data/` aplicará V5 la próxima vez que se levante ms-cursos; no se tocó el archivo.
  - Si un usuario se registra con otro nombre después de terminar un curso, el certificado conserva el nombre anterior (no hay endpoint para reemitirlo).

### M09 — Recuperación de contraseña (02-12-2026)

- Hecho (backend, ms-usuarios):
  - Migración `V4__codigo_recuperacion.sql`: tabla `codigo_recuperacion` (usuario con FK `ON DELETE CASCADE`, código, expiración, usado, intentos).
  - Entidad `CodigoRecuperacion`, `CodigoRecuperacionRepository`, DTOs `RecuperarClaveRequest`, `RestablecerClaveRequest` (código `\d{6}`, clave 6–72 caracteres) y `MensajeResponse`.
  - `RecuperacionClaveService`: `solicitar` (código con `SecureRandom`, invalida los anteriores, lo imprime en el log) y `restablecer` (valida vigencia, uso e intentos; guarda la clave con BCrypt). `@Transactional(noRollbackFor = ValidacionException.class)` para que el intento fallido quede guardado aunque se lance el 400.
  - Nuevo `RelojConfig` (bean `Clock`) para poder simular códigos expirados en las pruebas.
  - `UsuarioController`: `POST /api/usuarios/recuperar` (202) y `POST /api/usuarios/restablecer` (200).
- Hecho (app):
  - `RecuperarClaveRequest`, `RestablecerClaveRequest` y `MensajeDto`; `UsuarioApiService.recuperarClave/restablecerClave`; `UsuarioRepository.solicitarRecuperacion/restablecerClave` (devuelven el mensaje del servidor).
  - `ValidadorAuth.validarCorreoRecuperacion` y `validarRestablecer` (constante nueva `CODIGO`; la clave usa las mismas reglas que el registro).
  - Nuevo `RecuperarClaveViewModel` con `PasoRecuperacion` (`CORREO` → `CODIGO` → `LISTO`): valida con `ValidadorAuth`, expone errores por campo y el error del servidor; `reenviarCodigo` y `volverAlCorreo`.
  - Nuevo `ui/screens/RecuperarClaveDialogo.kt` (reemplaza el diálogo informativo de `LoginRegistroScreen`): pide el correo (precargado con el del login), luego el código (solo dígitos, máx. 6) con la nueva clave y su confirmación, y termina con "Ir a iniciar sesión". El texto le indica al usuario que el código está en la consola del servidor. `AuthTextField` pasó de `private` a `internal` para reutilizarlo.
- Pruebas y verificación:
  - `mvn test` de ms-usuarios (JDK 17): **59/59** (antes 42). Nuevo `RecuperacionClaveServiceTest` (10: código generado, invalida anteriores, correo inexistente, válido, expirado, justo al límite, ya usado, incorrecto, 5 intentos, correo inexistente al restablecer) y `RecuperacionClaveControllerTest` (5). `UsuariosIntegracionTest` +2 (flujo completo con H2 y el intento fallido que se guarda). `UsuarioControllerTest` solo suma el `@MockitoBean` del servicio nuevo.
  - `./gradlew testDebugUnitTest assembleDebug` (JDK 17): **187/187** (antes 171). Nuevo `RecuperarClaveViewModelTest` (10), +3 en `ValidadorAuthTest` y +3 en `UsuarioRepositoryTest`.
  - Contra un servidor real (jar en el puerto 8091 con H2 en memoria, ya detenido): Flyway aplicó V1–V4. Recuperar demo → 202 y el código en la consola; correo inexistente → 202 con el mismo mensaje y sin código; código incorrecto → 400; correcto → 200; reusar el código → 400; login con la clave nueva → 200 y con la anterior → 401; formato inválido → 400 por campo; borrar un usuario con códigos pendientes → 204.
  - README de la raíz, `microservicios/README.md` (endpoints, sección del flujo, curl) y Postman (5 peticiones nuevas y la variable `codigoRecuperacion`) actualizados.
- Decisiones:
  - Mismo 400 y mismo mensaje para todos los fallos, y 202 siempre al pedir el código, para no revelar qué correos existen.
  - Límite de 5 intentos por código (no lo pedía la tarea): sin él, 6 dígitos se adivinan por fuerza bruta.
  - Se hizo un `RecuperarClaveViewModel` aparte en vez de crecer `AuthViewModel`; el ViewModel valida con `ValidadorAuth` y la pantalla solo muestra los errores.
  - La petición "Restablecer clave (200)" de Postman pone `Martini123` como clave nueva para que la cuenta demo siga funcionando.
- Pendiente / problemas:
  - **No se probó en emulador** (no hay AVD): falta la prueba manual de la pauta (recuperar la clave del demo desde la app y entrar con la nueva). Se hizo el mismo flujo con curl contra el servidor.
  - La base H2 local `ms-usuarios/data/` aplicará V4 la próxima vez que se levante ms-usuarios; no se tocó el archivo.
  - No hay límite de pedidos de código por correo ni por IP (alguien podría pedir códigos repetidamente para invalidar el del usuario).

### M06 — Dividir el resto de MainViewModel (02-12-2026)
- Hecho: `MainViewModel` (1.226 → 212 líneas, sin datos iniciales) queda con navegación, sesión/cuenta local, catálogo de productos, producto destacado y modo inicial de "+". Nuevos ViewModels, cada uno con `StateFlow<XUiState>`:
  - `RecetasDescubreViewModel`: recetas de Descubre, borrador, `publicarRecetaDesdeBorrador(autor)`, `eliminarMiReceta`, `sincronizarConUsuario`.
  - `ColeccionesViewModel`: recetas guardadas y carpetas; `olvidarReceta` las quita de ambas.
  - `ComunidadViewModel`: publicaciones, likes, reposts, guardados, likes de respuestas, comentarios, hilos de recetas, `publicarEnForoComunidad(..., autor, rolAutor)`, `sincronizarConUsuario`.
  - `ConfiguracionViewModel`: unidades, idioma, háptica, notificaciones y privacidad.
- Datos iniciales a repositorios locales (patrón M04): `RecetasDescubreRepository`/`...Local`, `ComunidadRepository`/`...Local` (también los likes, reposts y likes de respuestas iniciales) y `ColeccionesRepository`/`...Local` (guardadas y carpetas). Se movieron tal cual con un script, sin editarlos a mano.
- Pantallas: `MainActivity` crea los 4 ViewModels a nivel de Activity (como `cursosViewModel`) y los pasa a Home, Recetas, Productos, Crear receta, Perfil, Detalle de receta y Perfil de creador. Las pantallas siguen recibiendo `MainViewModel` para navegar y leer la sesión.
- Decisiones:
  - Los ViewModels nuevos no se conocen entre sí. Lo que antes cruzaba funcionalidades dentro de `MainViewModel` ahora va así:
    - **Recetas/publicaciones "propias":** `MainViewModel.propietarioContenido` (`null` = aún sin sesión resuelta, `""` = nadie, o el nombre) se actualiza donde antes se llamaba `sincronizarPublicacionesYRecetasConUsuario`. Un `LaunchedEffect` en `MainActivity` llama a `sincronizarConUsuario` de Recetas y Comunidad (mismo patrón que `cursosViewModel.establecerUsuario`).
    - **Autor:** se pasa al llamar, porque `CrearRecetaScreen` inicia sesión y publica en el mismo clic (un efecto llegaría tarde). Receta: `autor = mainViewModel.nombreUsuario.value`. Comentarios: `mainViewModel.nombreParaComentar()` (usuario con sesión, o "Invitado Master Martini" como antes).
    - **Eliminar receta propia:** `PerfilFotoScreen` llama a `recetasViewModel.eliminarMiReceta` y a `coleccionesViewModel.olvidarReceta`.
    - **Hilo de una receta:** `ComunidadViewModel.obtenerOCrearHiloDeReceta(receta)` recibe la receta en vez del id. Se quitó el cálculo de `nombresProductos`, que no se usaba.
  - Se agregó `RecetasDescubreViewModel`, que la tarea no nombraba: sin él, recetas y borrador dejaban a `MainViewModel` sobre 300 líneas.
  - Miembros que ninguna pantalla usa (idioma, unidades, háptica, notificación de foro, reposts, `registrarNuevoUsuario`, `abrirCrearConModo`, `navigateUp`) se conservaron con sus pruebas; borrarlos no era parte de la tarea.
- Pruebas: `MainViewModelTest` reescrito (8) y nuevos `RecetasDescubreViewModelTest` (8), `ColeccionesViewModelTest` (7), `ComunidadViewModelTest` (7), `ConfiguracionViewModelTest` (3). `./gradlew assembleDebug testDebugUnitTest createDebugUnitTestCoverageReport` en verde: **204/204** (187 − 16 anteriores de `MainViewModelTest` + 33). Cobertura de líneas de `viewmodel`: **98,7%** (todos los ViewModels nuevos al 100%); `repository`: 98,2%. README: árbol, tabla de pruebas y cifra de cobertura actualizados.
- Pendiente / problemas:
  - **Prueba manual en emulador no hecha** (no hay AVD en este equipo). El criterio "ningún flujo visible cambia" se cubrió revisando cada llamada y con las pruebas. Conviene probar: guardar/quitar receta en Descubre y verla en Perfil; crear receta como invitado ("Acceder y publicar") y ver que aparece en "Subidas" con tu nombre; comentar en el detalle de una receta; crear, editar y borrar carpetas; eliminar una receta propia; switches de "Tu cuenta".
  - `ComunidadScreen` y `PostDetalleScreen` **no están registradas en el `NavHost`** (ya era así antes de M06): no se puede llegar a ellas. Se migraron igual para que compilen.
  - Paso 4 opcional no hecho: extraer componentes de `PerfilFotoScreen` (~2.750 líneas) y `ComunidadScreen` (~1.620) a `ui/components/`.
  - La cobertura total de la lógica en el README bajó de 98,5% a 94,7% por `ui/utils/CertificadoPdf.kt` (M14, 0%: usa `PdfDocument` de Android). Sin ese archivo da 98,6%.
  - Sin git: antes de empezar se dejó una copia completa en `avance/backups/MasterMartini_Grupo9-antes-M06-20261202-0940/`.
  - M08: `entrarComoInvitado` y el rol de la sesión siguen en `MainViewModel`; los permisos por rol deberían aplicarse en las llamadas de `ComunidadViewModel` y `RecetasDescubreViewModel`.

### M08 — Roles en la app (02-12-2026)
- Hecho:
  - `model/Rol.kt`: `enum class Rol` (`INVITADO`, `CLIENTE`, `CHEF`, `ADMIN`) con todos los permisos y `Rol.desdeTexto` (nulo/desconocido → `CLIENTE`, nunca más privilegios). Las pantallas solo preguntan al rol.
  - Datos: `rol` en `UsuarioDto`; `CambioRolRequest`; `UsuarioApiService.listar()` y `cambiarRol(id, @Header("X-Usuario-Id"), body)`; `UsuarioRepository.listarUsuarios()` y `cambiarRol(id, rol, solicitanteId)`.
  - Persistencia: clave nueva `rol_usuario` en `EstadoDataStore` (`guardarSesion(..., rol)`, `obtenerRol()`, se borra al cerrar sesión). `LoginRegistroScreen` la guarda tras el login y `MainActivity` la lee al restaurar la sesión.
  - `MainViewModel`: `rol: StateFlow<Rol>` (sin sesión siempre `INVITADO`; una sesión nunca queda como invitado; registrar → `CLIENTE`, como el servidor). `rolUsuario` → `especialidadUsuario` y el parámetro `rol` de `iniciarSesionConDatos` → `especialidad`, porque era el tipo de negocio y se confundía con el rol. Se quitó `nombreParaComentar()`: un invitado ya no comenta.
  - ViewModels que revisan el permiso (aunque la pantalla esconda el botón): `ComunidadViewModel.agregarComentario/agregarComentarioAReceta/publicarEnForoComunidad(..., rol)`, nuevos `eliminarComentario` (solo moderador; también borra las respuestas a ese comentario) y `eliminarPublicacion` (propia o moderador). `RecetasDescubreViewModel.publicarRecetaDesdeBorrador(autor, rol)` devuelve `null` si no puede publicar y marca la receta como oficial solo si se pidió (`BorradorReceta.publicarComoOficial`) y el rol lo permite; nuevo `eliminarReceta(id, rol)`.
  - Nuevo `AdministracionViewModel` (listar cuentas, `cambiarRol` con el id del admin; si el rol local no es ADMIN no llama al servidor) y `ui/screens/AdministracionRolesDialogo.kt` (lista con menú de rol por cuenta; la propia cuenta queda deshabilitada).
  - UI, una acción distinta por rol:
    - **INVITADO:** en el detalle de receta, "Inicia sesión para comentar" (lleva al login) en vez del campo de comentario.
    - **CLIENTE:** campo de comentario; botón eliminar (papelera) en el detalle de sus propias recetas.
    - **CHEF:** en "+ Crear receta", el interruptor "Publicar como receta oficial" (la receta sale con el sello verificado).
    - **ADMIN:** papelera en cada comentario y en recetas ajenas no oficiales (con confirmación); en Perfil → Tu cuenta, la sección "Administración" → "Gestionar roles".
    - El rol se muestra como insignia bajo el nombre en el Perfil y en "Tu cuenta".
- Pruebas: `./gradlew assembleDebug testDebugUnitTest createDebugUnitTestCoverageReport` en verde: **228/228** (antes 204, +24):
  - `RolTest` (9): tabla de permisos de los 4 roles, que los 4 sean distintos, `puedeEliminarReceta` y `desdeTexto`.
  - `AdministracionViewModelTest` (5): listar, sin conexión, cambio de rol con éxito y con 403, no llama al servidor sin ser admin.
  - Otras: +3 en `UsuarioRepositoryTest` (login con rol, listar + cambiar rol con la cabecera, 403); +1 en `EstadoDataStoreTest` (el rol sobrevive a reabrir y se borra al cerrar sesión); +3 en `RecetasDescubreViewModelTest` y +3 en `ComunidadViewModelTest` (permisos en publicar, comentar y eliminar). `MainViewModelTest` revisa el rol en cada flujo de sesión.
  - Cobertura de líneas: `viewmodel` 98,8%, `model` 99,7% (`Rol.kt` 100%), `data` 90%.
- Verificación contra el servidor real (no hay emulador/AVD en este equipo, así que **la prueba manual en emulador no se hizo**):
  - Se recompiló el jar de ms-usuarios (JDK 17) y se levantó en el puerto 8091 con H2 **en memoria** (Flyway V1–V4; la base `ms-usuarios/data/` no se tocó). Luego una prueba temporal (ya borrada) usó el `UsuarioRepositoryRemoto` real con Retrofit/Gson.
  - Login de las 4 cuentas semilla: demo y pedro → `CLIENTE`, ana.perez → `CHEF`, admin → `ADMIN` (id 4). Cada una dio la tabla de permisos esperada.
  - Cambios de rol: admin cambia a pedro a `CHEF` → 200 (y pedro inicia sesión como `CHEF`); demo (`CLIENTE`) intenta cambiar un rol → 403 "Solo un administrador puede cambiar roles"; admin cambia su propio rol → 409; id inexistente → 404. El servidor se detuvo al terminar.
- Decisiones:
  - Lo que puede hacer el invitado se limitó a lo que pedía la tarea (comentar y publicar). **Guardar recetas** sigue permitido para el invitado aunque la decisión dice "solo lectura"; cambiarlo toca 4 pantallas y no estaba en la lista de la tarea.
  - El diálogo "Acceder y publicar" de "+ Crear receta" (login local con nombre y correo, sin servidor, ya existía) deja la sesión como `CLIENTE`.
  - Moderación: un ADMIN no borra recetas **oficiales** ajenas (las administra Master Martini), solo recetas de usuarios y comentarios.
  - El rol guardado en DataStore es el del último login: si un admin cambia el rol de alguien, el cambio se ve cuando esa persona vuelve a iniciar sesión. El servidor siempre decide (un rol local viejo recibe 403).
- Pendiente / problemas:
  - Prueba manual en emulador con cada usuario semilla (credenciales en el README): revisar la insignia del Perfil, comentar como invitado/cliente, el interruptor de receta oficial como chef, y como admin borrar un comentario y cambiar un rol en "Gestionar roles". Con ms-usuarios en 8081.
  - `ComunidadScreen`/`PostDetalleScreen` siguen fuera del `NavHost` (ver M06): sus llamadas pasan el rol, pero no tienen botones de moderación (`eliminarPublicacion` existe en el ViewModel y está probado).
  - Una sesión guardada antes de M08 no tiene rol en DataStore y se restaura como `CLIENTE` (un admin debe volver a iniciar sesión).
  - Los demás endpoints de ms-usuarios (`PUT`/`DELETE /api/usuarios/{id}`, listar) siguen sin control por rol en el servidor (anotado en M07).
  - Sin git: copia previa en `avance/backups/MasterMartini_Grupo9-antes-M08-20261202-0950/`.

### M16 — Permisos por rol en ms-recetas (07-12-2026)
- Hecho (`microservicios/ms-recetas`, rama `mejora/M16`):
  - Cabecera `X-Usuario-Id` obligatoria en `POST`, `PUT` y `DELETE` (`MissingRequestHeaderException` → 401 en `GlobalExceptionHandler`, igual que ms-usuarios). Excepciones nuevas `AccesoDenegadoException` (403) y `ServicioNoDisponibleException` (503).
  - Paquete nuevo `cliente/` con `UsuariosCliente` (`RestClient`, timeouts de 2 s de conexión y 5 s de lectura): `GET /api/usuarios/{id}` → `UsuarioRemoto(id, nombre, rol)`. 404 → 403 "El usuario N no existe"; cualquier otro error o servicio apagado → 503. Enum `model/Rol` (`CLIENTE`, `CHEF`, `ADMIN`, `publicaOficial()`); un rol desconocido se trata como `CLIENTE`.
  - `V3__receta_oficial.sql`: columna `oficial BOOLEAN NOT NULL DEFAULT FALSE`; las 5 recetas semilla quedan oficiales (identificadas por título y fecha de creación, para no marcar recetas creadas por usuarios en una base existente).
  - `RecetaService`: `crear(req, usuarioId)` fija autor y `oficial` desde ms-usuarios; `actualizar`/`eliminar(id, …, usuarioId)` exigen autor o ADMIN. `RecetaRequest` ya no tiene `autorId`/`autorNombre`. `RecetaResponse` trae `oficial`.
  - Postman: `Login demo` guarda `clienteId`; la carpeta ms-recetas tiene 11 escrituras nuevas (crear como cliente/chef, 401, 403 usuario inexistente, 400, editar propia/ajena, eliminar 403/401/204 admin/404) con variables `clienteId` y `recetaId`. README de `microservicios/` (permisos, códigos, que ms-recetas necesita a ms-usuarios para escribir, `MS_USUARIOS_URL`, curl) y README raíz (tabla de endpoints).
- Pruebas: `./mvnw test` con JDK 17 → **46/46** (antes 19). `RecetaServiceTest` 21 (crear CLIENTE → `oficial=false`, CHEF y ADMIN → `true`; editar/eliminar propia, ajena como CHEF y CLIENTE → 403, ajena como ADMIN; usuario inexistente; ms-usuarios caído; receta inexistente sin consultar ms-usuarios), `RecetaControllerTest` 20 (401 sin cabecera en los tres métodos, 403, 503, 404, 204, cabecera no numérica → 400, campos de autor del cuerpo ignorados) y `UsuariosClienteTest` 5 (`MockRestServiceServer`: rol, rol desconocido, 404 → 403, 500 → 503, puerto cerrado → 503).
- Verificación contra servidores reales (jars recompilados, perfil h2 con **H2 en memoria** en los puertos 8091 y 8092; las bases de `data/` no se tocaron): Flyway aplicó V3 y las 5 semillas salen `oficial: true`. `DELETE /api/recetas/1` sin cabecera → 401; demo (3) sobre la receta 1 de Ana → 403; Ana (CHEF) sobre la receta 3 de Pedro → 403; usuario 999 → 403; admin (4) → 204; otra vez → 404. `POST` como demo → `oficial:false`, autor "Demo Martini" (aunque el cuerpo traía `autorId:4`, `oficial:true`); como Ana → `oficial:true`. `PUT` propia 200, ajena como chef 403; demo borra la suya 204. Con ms-usuarios apagado → 503 con el mensaje claro. Servidores detenidos al terminar.
- Decisiones:
  - En `PUT`/`DELETE` se busca primero la receta (404) y después el usuario: una receta inexistente no llama a ms-usuarios.
  - El cliente HTTP va en un paquete propio `cliente/` (no es repositorio JPA ni lógica de negocio). M17 puede copiar el mismo patrón en ms-cursos.
  - Las recetas semilla 4 y 5 son de Demo (CLIENTE) y quedan oficiales igual (lo pedía el ticket); demo puede editarlas o borrarlas por ser su autor.
- Pendiente / problemas:
  - **La app todavía no manda `X-Usuario-Id`** (`ApiServices.kt`): desde ahora crear, editar y eliminar desde el Recetario Martini responde 401 hasta que se haga M18. Los `GET` siguen igual.
  - No se probó con MySQL real (solo H2 en modo MySQL); `ALTER TABLE ... ADD COLUMN ... BOOLEAN NOT NULL DEFAULT FALSE` es válido en MySQL 8 (ms-cursos ya usa lo mismo en V4).
  - La colección Postman se revisó por estructura, no se ejecutó en Postman (los mismos casos se probaron con curl).

### M17 — Permisos por rol en ms-cursos (07-12-2026)
- Hecho (`microservicios/ms-cursos`, rama `mejora/M17`, creada desde `mejora/M16` con M16 ya en su commit):
  - Copia del patrón de M16 (duplicado a propósito): paquete `cliente/` con `UsuariosCliente` (`RestClient`, timeouts 2 s/5 s; 404 → 403, otro error o apagado → 503), `dto/UsuarioRemoto`, `model/Rol` (`creaCursos()` en vez de `publicaOficial()`), `AccesoDenegadoException` (403), `ServicioNoDisponibleException` (503) y `MissingRequestHeaderException` → 401 en `GlobalExceptionHandler`.
  - `V6__autor_curso.sql`: `autor_id BIGINT NULL`; los 7 cursos semilla quedan en `NULL`. Campo `autorId` en `Curso` y `CursoResponse`.
  - `CursoService`: `crear(req, usuarioId)` exige CHEF/ADMIN, fija `autorId` y usa el nombre del autor si no viene `chef`; `actualizar`/`eliminar(id, …, usuarioId)` exigen autor o ADMIN (curso sin autor: solo ADMIN, con mensaje propio "Los cursos de Master Martini solo los puede … un administrador"). Las validaciones de números de lección repetidos corren antes de consultar ms-usuarios.
  - Postman: escrituras de cursos rehechas (crear como chef guarda `cursoId`, como cliente 403, sin cabecera 401, inválido 400, editar propio 200, editar/eliminar semilla como chef 403, eliminar sin cabecera 401, eliminar como admin 204, 409 con cabecera de admin); variable nueva `cursoId`. README de `microservicios/` (tabla, sección de permisos, `chef` opcional, `autorId`, curl, pruebas) y README raíz (tabla de endpoints).
- Pruebas: `./mvnw test` con JDK 17 → **126/126** (antes 94). `CursoServiceTest` 30 (crear CHEF/ADMIN/CLIENTE 403/usuario inexistente/ms-usuarios caído/sin chef usa el nombre; editar propio, ajeno como CHEF y CLIENTE 403, ajeno como ADMIN conserva autor, semilla CHEF 403 y ADMIN 200; eliminar propio, ajeno 403 sin mirar inscripciones, semilla ADMIN, 409, 503; curso inexistente sin consultar ms-usuarios), `CursoControllerTest` 29 (401 en los tres métodos, cabecera no numérica 400, 403, 503, `chef` opcional, `autorId` en la respuesta), `UsuariosClienteTest` 5 y `CursosIntegracionTest` 4 (V6 aplicada, semillas con `autorId` null, crear como chef guarda el autor, semilla: chef 403 y admin edita).
- Verificación contra servidores reales (jars recompilados, perfil h2 con **H2 en memoria**, ms-usuarios en 8091 y ms-cursos en 8093; las bases de `data/` no se tocaron): Flyway aplicó V6 y los 7 cursos salen con `autorId: null`. `POST` sin cabecera 401; demo (3) 403; usuario 99 403; Ana (1, CHEF) sin `chef` → 201 con `autorId:1` y `chef:"Ana Pérez"`. `PUT` propio 200, mismo curso como demo 403, semilla 2 como Ana 403, como admin (4) 200 manteniendo `autorId:1`. `DELETE` semilla 7 como Ana 403, sin cabecera 401, admin 204, otra vez 404; Ana borra el suyo 204. Con ms-usuarios apagado → 503 y los `GET` siguen en 200. Servidores detenidos.
- Decisiones:
  - En `PUT`/`DELETE` se busca primero el curso (404) y después el usuario; en `DELETE` los permisos se revisan antes que las inscripciones (un CHEF ajeno recibe 403, no 409).
  - `chef` dejó de ser obligatorio en el request (lo pedía el ticket: "se toma del nombre en ms-usuarios si no viene").
- Pendiente / problemas:
  - El 409 (borrar curso con inscripciones) no se probó con curl (la petición de inscripción usó una ruta equivocada); está cubierto por `CursoServiceTest` y `CursoControllerTest`.
  - No se probó con MySQL real; `ALTER TABLE ... ADD COLUMN autor_id BIGINT NULL` es válido en MySQL 8. Postman revisado por estructura, no ejecutado.
  - La app no escribe cursos todavía (solo lista e inscribe), así que nada se rompe; M24 debe mandar `X-Usuario-Id` y puede omitir `chef`.

### M18 — La app respeta los permisos de recetas (07-12-2026)
- Hecho (`app/`, rama `mejora/M18`):
  - `Rol.kt`: `puedeEliminarReceta(esPropia, esOficial)` → `puedeEditarReceta(esPropia)` / `puedeEliminarReceta(esPropia)` (autor con sesión o ADMIN; el admin ya puede con recetas oficiales). Ajustados `RecetasDescubreViewModel` y `RecetaDetalleScreen` (recetas locales: el admin ahora también borra las oficiales, igual que el servidor).
  - `RecetaApiService` (`@Header("X-Usuario-Id")` en `crear`, `actualizar`, `eliminar`), `RecetaRepository`/`RecetaRepositoryRemoto` con `usuarioId`; `RecetaDto.oficial`; `RecetaRequest` sin campos de autor (el servidor los ignora desde M16) y `RecetaFormulario.aRequest()` sin parámetros. `RecetaFormScreen` ya no recibe autor.
  - `RecetasRemotasViewModel`: `establecerSesion(usuarioId, rol)` (desde `MainActivity`, con `mainViewModel.usuarioIdRemoto` y `mainViewModel.rol`); `RecetasUiState.puedeCrear`, `puedeEditar(receta)`, `puedeEliminar(receta)`. `guardarReceta()` y `eliminarReceta()` no llaman al servidor si no está permitido y muestran `MENSAJE_SIN_PERMISO_RECETA`; los errores del servidor (403 incluido) llegan al snackbar con su `mensaje`.
  - `RecetarioNubeScreen`: editar/eliminar solo si el estado lo permite; "Nueva receta" solo con sesión y id remoto; chip "✓ Martini" en recetas `oficial`.
- Pruebas: `./gradlew testDebugUnitTest assembleDebug` (JDK 17) en verde: **235/235** (antes 228). `RolTest` con tabla rol × propia/ajena para editar y eliminar; `RecetaRepositoryTest` verifica (MockK) que el id llega a la API en crear/editar/eliminar y el mensaje de un 403; `RecetasRemotasViewModelTest` +6 (ajena sin permiso no llama a `eliminarReceta`, invitado/sin id no crea ni borra, admin borra oficial ajena, chef no edita ajena, 403 como mensaje, permisos visibles).
- Decisiones: ver "Permisos de recetas (M16)" y "Roles en la app (M08)" arriba (actualizadas). Resuelve el pendiente de M16 "la app todavía no manda `X-Usuario-Id`".
- Pendiente / problemas: **prueba manual no hecha** (ya existe el AVD `Pixel_7`, pero no se levantaron emulador + ms-usuarios + ms-recetas en esta sesión): falta comprobar que como CLIENTE no aparece eliminar en recetas ajenas y como admin sí.

### M19 — Región y comuna desde una lista (07-12-2026)
- Hecho (rama `mejora/M19`):
  - **ms-usuarios:** `V5__direccion.sql` (`region`, `comuna`, `direccion`, opcionales); campos nuevos en `Usuario` (al final, después de `rol`), `UsuarioRequest` (con `@Size`) y `UsuarioResponse`; `crear` los guarda y `actualizar` los cambia si no vienen `null`. `microservicios/README.md` actualizado.
  - **App, datos:** `assets/regiones_comunas.json` (16 regiones, 346 comunas; fuente anotada en el README y dentro del JSON). `model/Region.kt` (`Region`, `BuscadorOpciones.filtrar` sin mayúsculas ni tildes) y `RegionesRepositoryLocal` (lee el JSON con Gson una sola vez).
  - **App, validación:** `ValidadorAuth.validarDireccion(region, comuna, direccion, comunasDeRegion)` — "Elige tu región", "Elige tu comuna", "La comuna no pertenece a la región elegida", "Ingresa calle y número"; `validarRegistro` recibe además `region`, `comuna` y `comunasDeRegion`.
  - **App, pantallas:** `SelectorDireccion` (dos `ExposedDropdownMenuBox`: región de solo lectura y comuna con búsqueda al escribir, deshabilitada hasta elegir región; lo escrito solo busca, la comuna cambia al elegirla) en el registro (`LoginRegistroScreen`, el campo "Calle, número y comuna" pasa a "Calle y número") y en "Gestión de la cuenta" del perfil (`PerfilFotoScreen`, solo con id remoto). `AuthViewModel.registrar` manda los tres campos y `actualizarCuenta` los recibe con valor por defecto `""` (= no cambiar).
- Pruebas: `./mvnw test` de ms-usuarios en verde, **64/64** (antes 59): servicio guarda y actualiza los tres campos, el controlador los devuelve y rechaza una comuna de más de 60 caracteres, e integración con H2 + Flyway (registro → login los devuelve; usuario semilla en `null`). App: `./gradlew testDebugUnitTest assembleDebug` (JDK 17) en verde, **257/257** (antes 235): `RegionesRepositoryLocalTest` (lee el JSON real: 16/346, Providencia en la RM y no en Valparaíso), `BuscadorOpcionesTest`, `DireccionViewModelTest` (9), `ValidadorAuthTest` (falta región, falta comuna, comuna de otra región) y `AuthViewModelTest` (registro y PUT con dirección). Además, ms-usuarios levantado con perfil `h2`: `POST /api/usuarios` con dirección y luego login la devuelven; el usuario demo la trae en `null`.
- Decisiones: ver "Dirección (M19)" arriba (actualizada).
- Pendiente / problemas: **prueba manual en el emulador no hecha** (registrarse eligiendo región y comuna, cerrar sesión, entrar y verlas en "Gestión de la cuenta"). La lista de comunas se armó con los nombres de uso común de la división vigente (ej. "La Calera", "Paiguano", "Llaillay", "Trehuaco", "Cholchol"); los totales por región se comprueban en las pruebas, pero los nombres no se compararon uno a uno con el archivo oficial de SUBDERE/INE.

### M20 — Subida de fotos y videos (07-12-2026)
- Hecho (rama `mejora/M20`, mismo código en `ms-recetas` y `ms-cursos`, solo cambia el paquete):
  - `MediaController` (`POST /api/media`, `GET /media/{archivo}`), `MediaService` (valida tipo y tamaño, guarda con nombre UUID, valida el nombre al descargar y que la ruta quede dentro de la carpeta), `MediaResponse`, enum `TipoMedia` (`IMAGEN`, `VIDEO`) y excepciones `TipoArchivoNoPermitidoException` (415), `ArchivoMuyGrandeException` (413) y `ArchivoInvalidoException` (400) en `GlobalExceptionHandler`, que además pasa `MaxUploadSizeExceededException` a 413 y `MultipartException`/`MissingServletRequestPartException` a 400.
  - El soporte de `Range` es el de Spring al devolver un `Resource` (responde 206 con `Content-Range` y `Accept-Ranges: bytes`).
  - `application.properties`: `app.media.dir`, `spring.servlet.multipart.max-file-size=100MB`, `max-request-size=101MB`. `uploads/` en `microservicios/.gitignore`.
  - README (sección "Fotos y videos" y ejemplos curl) y Postman (7 peticiones por servicio, variables `mediaRecetas` y `mediaCursos`).
- Pruebas: `./mvnw test` en verde en ms-recetas (**66/66**, antes 46) y ms-cursos (**146/146**, antes 126): `MediaServiceTest` (10, con `@TempDir`) y `MediaControllerTest` (10, `@WebMvcTest` con el servicio real sobre una carpeta temporal: imagen y video 201 y en disco, 415, 401, 413, 400 sin archivo, descarga 200 con su tipo, `Range` 206 con el trozo exacto, 404, `..`). Además, ms-recetas levantado con perfil `h2` y probado con curl: video de 3 MB subido y descargado idéntico, `Range` 206, 401, 415, PNG de 11 MB → 413, MP4 de 110 MB → 413 (el límite de Tomcat responde JSON), 404, `..%2F` → 400 de Tomcat, `..secreto.mp4` → 400.
- Decisiones: ver "Archivos multimedia (M20)" arriba (completada con la API).
- Pendiente / problemas: ms-cursos no se levantó con curl (mismo código, sus pruebas en verde). No se abrió la URL en un navegador ni en ExoPlayer (eso llega con M21/M22). El `..%2F` lo rechaza Tomcat con su página HTML de error, no con el JSON del servicio. La colección de Postman se revisó por estructura, no se ejecutó.

### M21 — Videos verticales, horizontales y pantalla completa (07-12-2026)
- Hecho (rama `mejora/M21`, solo `app/`):
  - `model/ProporcionVideo.kt`: `proporcion(ancho, alto, rotacionSinAplicar, proporcionPixel)` (intercambia ancho y alto si la rotación es 90°/270°; 16:9 si el tamaño no es válido), `altoContenedor(anchoDisponible, proporcion, altoMaximo)` y `orientacionPantallaCompleta(proporcion)` → `OrientacionVideo.HORIZONTAL`/`VERTICAL` (cuadrado = vertical).
  - `MartiniVideoPlayer`: `RESIZE_MODE_FIT` con fondo negro, alto según `onVideoSizeChanged` con tope `altoMaximo`, botón de pantalla completa. La pantalla completa es un `Dialog` a toda la ventana que usa **el mismo** `ExoPlayer` (la vista normal suelta el player mientras tanto). Oculta las barras del sistema, gira la actividad (`SENSOR_LANDSCAPE` o `PORTRAIT`) y al salir, con atrás o con el botón, devuelve la orientación anterior. Se mantienen la pausa en `ON_PAUSE`, el silencio y el play/pausa táctil (también en pantalla completa).
  - Pantallas: detalle de receta (tope 75% de la pantalla; se quitó el bloque de título superpuesto al video, porque tapaba el video ahora más bajo y el título ya está debajo), Subir receta (tope 320 dp) y lección de curso (sin `aspectRatio` fijo).
  - `AndroidManifest.xml`: `configChanges` en `MainActivity` (ver decisión arriba).
- Pruebas: `ProporcionVideoTest` (11). `./gradlew testDebugUnitTest` en verde, **268/268**; `assembleDebug` compila.
- Prueba manual (emulador Pixel_7, API 36):
  - Video del APK `R.raw` (kuchen): sin recortar, al 75% de alto y con franjas negras a los lados. En pantalla completa queda vertical, sin barras del sistema y centrado; atrás vuelve sin reiniciar el video.
  - Clip **horizontal** 2400×1080 (grabado con `screenrecord` con la pantalla girada) elegido en Subir receta (`content://`): contenedor 2,22:1 sin recorte. En pantalla completa gira a `ROTATION_90`; el botón de salir vuelve a `ROTATION_0` y el formulario conserva el video.
- Pendiente / problemas:
  - **Los dos videos de `res/raw` son verticales** (576×1024), no horizontales como suponía el ticket. Lo horizontal se probó con un clip grabado.
  - En el emulador, el decodificador H.264 por hardware (`c2.goldfish.h264.decoder`) falla (`Decoder failed`) y el video queda negro. Hay que arrancarlo con `emulator -avd Pixel_7 -gpu swiftshader_indirect -feature -HardwareDecoder`. Es del emulador, no de la app.
  - No se probó: una URL `http://…/media/…` (la app todavía no recibe URLs de video; llega con M22/M23, mismo `MediaItem.fromUri`), la lección de curso (necesita ms-cursos levantado) ni un celular físico.

### M22 — ms-recetas con foto, video y las recetas de la app (07-12-2026)
- Hecho (rama `mejora/M22`, solo `microservicios/ms-recetas`, Postman y docs):
  - `V4__multimedia_y_productos.sql`: columnas `imagen`, `video` (200), `productos` (300) y `receta_del_dia` (`BOOLEAN NOT NULL DEFAULT FALSE`); `producto_martini` pasa a su id del catálogo con un `CASE` (un nombre desconocido queda `NULL`) y se elimina la columna.
  - `V5__recetas_de_la_app.sql`: las 10 recetas de `RecetasDescubreRepositoryLocal` con ids 100–109 (todos sus ingredientes y pasos, uno por línea) y `imagen` para las 5 de V2 (identificadas por título y fecha, como V3).
  - `Receta`, `RecetaRequest` (validación con `@Pattern`/`@Size`, también por elemento de `productos`), `RecetaResponse` (`productos` como lista) y `RecetaService` (une los productos sin repetidos; editar no toca `recetaDelDia`).
  - Postman: los cuerpos de recetas usan `productos`/`imagen`/`video` y hay una petición nueva "Crear receta con foto, video o productos inválidos (400)". README de `microservicios/` (semilla, request, validaciones, ejemplos curl con el id 110) y de la raíz.
- Pruebas: `./mvnw test` en verde en ms-recetas, **78/78** (antes 66): `RecetasIntegracionTest` (4, `@SpringBootTest` + H2 en memoria con `ddl-auto=validate`: 15 recetas con imagen, productos convertidos, datos de las recetas de la app, receta del día, crear dos recetas da ids > 109), `RecetaServiceTest` (+4) y `RecetaControllerTest` (+4: recurso, `/media` y `null` aceptados; URL completa, extensión cambiada, `..`, vacío y productos inválidos → 400).
- Prueba manual: jar con perfil `h2` y base nueva → `curl localhost:8082/api/recetas` devuelve 15 recetas, todas con imagen, 102 y 103 con video; un POST con imagen/video/productos inválidos → 400 con los tres errores. También se migró una **copia** de la base H2 local que ya existía (en V3) a V5 sin errores: 15 recetas y los productos de las 5 originales convertidos.
- Pendiente / problemas:
  - **No se probó en MySQL** (no hay MySQL ni Docker en este equipo). Las migraciones usan SQL que MySQL acepta (`ALTER TABLE … ADD/DROP COLUMN`, `CASE`) y MySQL sube el `AUTO_INCREMENT` solo después de los ids explícitos; en una base MySQL que ya tuviera recetas creadas con id 100–109 la V5 fallaría por clave duplicada (no es el caso de una base nueva ni de la semilla).
  - Hasta M23 la app sigue enviando `productoMartini` (el servidor lo ignora) y el Recetario Martini ya no muestra el chip de producto (la respuesta no lo trae). No rompe nada; M23 borra esa pantalla.
  - La colección de Postman se revisó por estructura, no se ejecutó.
