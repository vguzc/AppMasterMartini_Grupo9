# Master Martini Chile — Aplicación Móvil Profesional
> **Proyecto Semestral · Desarrollo de Aplicaciones Móviles (DSY1105)**  
> **Duoc UC — Grupo 9**

[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-blue.svg?logo=kotlin)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4.svg?logo=android)](https://developer.android.com/jetpack/compose)
[![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%2B%20UDF-brightgreen.svg)]()
[![Backend](https://img.shields.io/badge/Backend-Spring%20Boot%204-6DB33F.svg?logo=springboot)]()
[![Platform](https://img.shields.io/badge/Platform-Android%20(API%2024%2B)-success.svg?logo=android)](https://www.android.com)

Aplicación móvil nativa para Android desarrollada con **Jetpack Compose** y arquitectura **MVVM (Model-View-ViewModel)** para **Master Martini Chile** ([mastermartini.cl](https://mastermartini.cl/)), filial oficial del Grupo Unigrà líder en soluciones e insumos vegetales para chocolatería, pastelería, panadería y heladería profesional.

El proyecto fusiona la experiencia de un catálogo técnico B2B con un ecosistema comunitario y formativo inspirado en el dinamismo visual de **Pinterest** y la interacción técnica de **Threads**.

---

## 👥 Integrantes — Grupo 9
* **Guillermo Manríquez**
* **Apolo Vallejos**
* **Vicente Guzmán**

---

## 📌 Planificación y Gestión del Proyecto
El flujo de trabajo, las historias de usuario y la distribución de tareas se gestionaron mediante metodología ágil en **Trello**:

🔗 **[Tablero de Planificación en Trello — Master Martini Grupo 9](https://trello.com/b/LjtchmiV/master-martini)**

* 📋 **Por hacer (To Do):** Requisitos técnicos, arquitectura base y diseño de pantallas.
* ⏳ **En curso (Doing):** Implementación de módulos, validaciones y conexión de recursos nativos.
* ✅ **Finalizado (Done):** Pruebas unitarias, optimización de ciclo de vida, persistencia y documentación.
* 🆕 **EP4:** Microservicios Spring Boot (`ms-usuarios`, `ms-recetas`), integración Retrofit, API externa TheMealDB, pruebas con MockK y APK firmado.

---

## 📱 Módulos y Funcionalidades Principales

### 1. 🌟 Recetas (una sola sección, conectada a `ms-recetas`)
* **Todas las recetas vienen del microservicio `ms-recetas`** (15 recetas semilla, incluidas las de Don Saco Roto con su video): oficiales verificadas (*Sello ✓ Martini*) y creaciones de la comunidad en el mismo mosaico, con estados de carga, error con **"Reintentar"** y lista vacía.
* **Publicar, editar y eliminar desde la app:** "Añadir receta" abre el formulario *Subir receta*; la foto y el video elegidos se suben primero a `POST /api/media` (con el paso en curso: *Subiendo foto…*, *Subiendo video…*) y luego se crea la receta. Un **cliente** publica como comunidad y un **chef o admin** como oficial (lo decide el servidor). Editar (mismo formulario, precargado) y eliminar aparecen en el detalle solo para el autor o un admin; si el servidor responde 403, se muestra su mensaje. Un invitado solo lee.
* **Reproductor de Video Integrado:** Integración con **AndroidX Media3 (ExoPlayer)** para recetas con formato audiovisual HD (como las recetas del creador invitado *Don Saco Roto*), con soporte táctil de play/pausa, silenciador flotante y pausa automática vinculada al ciclo de vida del dispositivo (`ON_PAUSE`).
* **Filtros por categoría técnica:** Chocolatería, Pastelería, Bollería, Gelato y Salados, junto con búsqueda reactiva en tiempo real por título, autor o ingredientes.

### 2. 📦 Catálogo Profesional de Productos
* Fichas interactivas expandibles de las principales líneas de insumos de Grupo Unigrà:
  * **Ariba:** Coberturas y chocolates puros de manteca de cacao seleccionada.
  * **Caravella:** Cremas anhidras y sucedáneas untables para relleno y horneo.
  * **Decor Up:** Crema vegetal UHT de alto rendimiento para montado y vitrina.
  * **OraSì:** Bebidas vegetales barista para latte art y heladería 100% plant-based.
  * **Maxime:** Margarinas técnicas en placa para hojaldres y masas laminadas.
* Vinculación bidireccional entre cada producto y las recetas oficiales donde se utiliza.

### 3. ➕ Creador de Contenido (Receta o Consulta de Taller)
* Selector intuitivo de doble propósito:
  * **Subir Receta:** Formulario completo para registrar nombre, descripción, porciones, insumos utilizados, tiempo y pasos de elaboración.
  * **Consulta Técnica / Foro:** Publicación ágil para resolver dudas sobre puntos de batido, temperaturas de cristalización o rendimiento en obrador.
* Carga de portada y video mediante cámara fotográfica nativa o selector de galería local.

### 4. 🎓 Master Martini Academy (Cursos y Capacitación)
* Catálogo de cursos gastronómicos clasificados en módulos gratuitos y de especialización (*Academy Pro*).
* Indicador visual de progreso porcentual por curso (`LinearProgressIndicator`).
* Detalle de lecciones interactivas con marcado dinámico de clases completadas y persistencia en memoria.
* **Crear y editar cursos desde la app (M24):** un **chef o admin** ve el botón *Crear curso* y la sección *Mis cursos* (el chef, los suyos; el admin, todos). El formulario pide título, resumen, descripción, especialidades, nivel, duración, precio (0 = gratis), insumo clave, portada (galería o cámara) y módulos con lecciones (título, duración, texto con `# Objetivo / # Insumos / # Paso a paso / # Errores comunes` y video MP4 opcional). La portada y los videos se suben primero a `POST /api/media` de ms-cursos (*Subiendo portada…*, *Subiendo video de la lección 1…*). Editar usa el mismo formulario precargado; eliminar pide confirmación y, si el curso tiene alumnos, muestra el 409 del servidor. Los cursos de Master Martini (semilla) solo los edita un admin.
* **Quiz del curso (M25):** al final del formulario, la sección *Quiz final* permite agregar, escribir, ordenar (subir/bajar) y quitar preguntas de 4 opciones y marcar la correcta (3 a 20 preguntas). Es opcional: **un curso sin quiz termina, con certificado, al completar todas sus lecciones**. Cambiar el quiz no borra el progreso ni los certificados ya entregados; un curso que ya tiene quiz no puede quedarse sin él.

### 5. 💬 Comunidad & Foro Técnico de Pasteleros
* Muro de conversación con hilos de respuestas continuas conectadas por una guía visual vertical (estilo Threads).
* Acciones sociales reactivas: Me gusta (`Like`), republicar (`Repost`), guardar en colecciones y compartir mediante el menú nativo del sistema operativo (`Intent.ACTION_SEND`).
* Filtros rápidos entre *"Para ti"* y *"Siguiendo"* (donde destacan maestros pasteleros y chefs técnicos oficiales).

### 6. 👤 Mi Espacio (Perfil de Usuario y Colecciones)
* Visualización de recetas propias subidas y recetas guardadas.
* **Colecciones con vista previa deslizable (*Swipeable Nested Carousel*):** Carrusel horizontal interno dentro de cada tarjeta de carpeta para previsualizar recetas guardadas sin necesidad de ingresar.
* **Integración nativa con Cámara:** Captura fotográfica segura con `FileProvider` (`ActivityResultContracts.TakePicture`) y selección desde almacenamiento local (`ActivityResultContracts.GetContent`).
* **Panel de Configuración:** Ajustes de cuenta, preferencias de unidades métricas, permisos de la app en Android y alternancia de Modo Oscuro.

### 7. 🔐 Autenticación y Registro con Validación Robusta
* **Modo Login y Modo Registro** con transición animada fluida (`AnimatedContent`).
* **Validaciones desacopladas por campo:**
  * Nombre y `@handle` con verificación de caracteres y formato.
  * Correo electrónico con validación de sintaxis estándar (`Patterns.EMAIL_ADDRESS`).
  * Contraseñas con longitud mínima de seguridad y comprobación estricta de coincidencia.
  * Teléfono con filtro numérico.
  * Región y comuna elegidas de listas (`ExposedDropdownMenuBox`; la comuna se filtra por la región y se busca al escribir) y calle con número aparte. Se guardan en `ms-usuarios` y se editan en "Gestión de la cuenta" del perfil. Las 16 regiones y 346 comunas están en `app/src/main/assets/regiones_comunas.json`. **Fuente:** división político-administrativa de Chile vigente (SUBDERE) y Códigos Únicos Territoriales del INE, con la Región de Ñuble (Ley 21.033, 2018).
* **Retroalimentación visual accesible:** Campos con iluminación en tono de alerta suave (`#FFF6F6`), bordes en color de error del sistema y mensajes descriptivos bajo el campo afectado.
* Opciones de recuperación de contraseña simulada y acceso rápido con perfiles sociales.

### 8. ☁️ Recetas en el microservicio propio `ms-recetas`
* **CRUD completo contra el backend Spring Boot** desde la sección Recetas (módulo 1): listar (GET), publicar (POST), editar (PUT), eliminar (DELETE) y subir fotos y videos (`POST /api/media`, multipart).
* Formulario validado en `model/RecetaFormulario.kt` (`ValidadorReceta`, mismas reglas que el backend con `@Valid`) antes de llamar al servidor; confirmación antes de eliminar.

### 9. 🌍 Postres del Mundo (API externa TheMealDB)
* Consumo de la API pública **TheMealDB** con Retrofit: grilla de postres internacionales con imagen (Coil), buscador y detalle con instrucciones.
* Es **solo lectura** y usa su propia instancia de Retrofit, por lo que no interfiere con los datos locales (DataStore) ni con los microservicios propios.

### 10. 👤 Cuentas reales en el servidor (Microservicio propio `ms-usuarios`)
* **Login** (`POST /api/usuarios/login`) y **registro** (`POST /api/usuarios`) validados contra la base de datos (clave guardada con BCrypt).
* Registro con **tipo de negocio** (Pastelería, Panadería, Chocolatería...) para la **segmentación de clientes** que pide el caso.
* Editar cuenta (`PUT`) y eliminar cuenta (`DELETE`) desde *Mi Espacio → Configuración*.
* **Recuperar contraseña** desde *¿Olvidaste tu contraseña?* en el login: se pide el correo, ms-usuarios genera un **código de 6 dígitos válido por 15 minutos** y luego se ingresa el código con la nueva clave. Como no hay servidor de correo, **el código se imprime en la consola de ms-usuarios** (línea `[RECUPERACION] Código para ...`).

### 📸 Capturas (APK release firmado en emulador, conectado a los microservicios)
| Home | Recetario (POST → 201, captura de la EP4) | Postres del mundo (API externa) |
|---|---|---|
| <img src="docs/capturas/app-home.png" width="230"> | <img src="docs/capturas/app-recetario-post.png" width="230"> | <img src="docs/capturas/app-postres-api-externa.png" width="230"> |

---

## 🏛️ Arquitectura del Software (MVVM + Repository + Microservicios)

```
 ┌──────────────── App Android (Kotlin + Compose) ────────────────┐
 │  UI (Screens)  ──observa StateFlow──▶  ViewModel  ──▶ Repository │
 │                                                      │          │
 │                                   Retrofit (OkHttp + Gson)       │
 └──────────────────────────────────────┬──────────┬────┬──────────┘
                                        │          │    │
                     http://10.0.2.2:8081   :8082  │    https://www.themealdb.com
                                        ▼          ▼    ▼
                               ms-usuarios   ms-recetas   API externa
                               (Spring Boot) (Spring Boot) (TheMealDB)
                                     │            │
                                     ▼            ▼
                     MySQL: mastermartini_usuarios / mastermartini_recetas
```

```
app/src/main/java/com/example/appmastermartini_grupo9/
├── data/
│   ├── EstadoDataStore.kt         # Persistencia local (DataStore): sesión, modo oscuro, tamaño de letra
│   └── remote/
│       ├── RetrofitClient.kt      # ApiConfig (URLs) + una instancia de Retrofit por servidor
│       ├── ApiServices.kt         # Interfaces Retrofit: UsuarioApiService, RecetaApiService, PostresApiService
│       └── dto/Dtos.kt            # Clases que representan el JSON (request / response / error)
├── model/                         # Modelos de UI + ValidadorReceta, ArchivoParaSubir y Rol (permisos por rol)
├── navigation/                    # Rutas tipadas (Screen) y eventos de navegación
├── repository/
│   ├── LlamadaSegura.kt           # Convierte Response HTTP -> Result (éxito / error legible)
│   ├── RecetaRepository.kt        # ms-recetas (RecetaRepositoryRemoto: CRUD + subida multipart a /api/media)
│   ├── RecetaMapper.kt            # RecetaDto -> RecetaOficial (recurso del APK o URL /media con el host)
│   ├── LectorArchivos.kt          # Foto/video elegido (content://) -> ArchivoParaSubir
│   ├── UsuarioRepository.kt       # ms-usuarios
│   ├── PostresRepository.kt       # API externa TheMealDB
│   ├── ProductRepository.kt       # Catálogo local de productos
│   ├── ComunidadRepository.kt, ColeccionesRepository.kt
│   │                              # Datos iniciales en memoria (implementaciones ...Local)
│   └── CursoRepository.kt         # ms-cursos (CursoRepositoryRemoto + CursoMapper: DTO -> modelo, MediaCurso: recurso del APK o URL /media)
├── ui/
│   ├── components/  screens/  theme/
│   ├── screens/CertificadosUi.kt  # Felicitación al terminar un curso, tarjeta del certificado y "Mis certificados"
│   ├── screens/EditorCursoScreen.kt # Formulario Crear / Editar curso (chef y admin)
│   └── utils/
│       ├── ValidacionesChile.kt   # RUT (módulo 11), teléfono y correo
│       └── CertificadoPdf.kt      # PDF del certificado (PdfDocument) y compartir vía FileProvider
└── viewmodel/
    ├── MainViewModel.kt           # Navegación, sesión/cuenta local y catálogo de productos
    ├── RecetasDescubreViewModel.kt# Recetas (ms-recetas): carga, publicar con foto/video, editar, eliminar
    ├── ColeccionesViewModel.kt    # Recetas guardadas y carpetas
    ├── ComunidadViewModel.kt      # Foro: publicaciones, likes, comentarios e hilos de recetas
    ├── ConfiguracionViewModel.kt  # Preferencias, notificaciones y privacidad
    ├── AdministracionViewModel.kt # Panel de roles (solo ADMIN): listar cuentas y cambiar rol (ms-usuarios)
    ├── CursosViewModel.kt         # Cursos (ms-cursos): catálogo, inscripción, progreso, quiz final, certificados, membresía Pro
    ├── EditorCursoViewModel.kt    # Crear, editar y eliminar cursos (sube portada y videos a /api/media)
    ├── AuthViewModel.kt           # Login / registro / cuenta (ms-usuarios)
    ├── RecuperarClaveViewModel.kt # Recuperar contraseña con código de 6 dígitos (ms-usuarios)
    ├── PostresViewModel.kt        # API externa
    └── EstadoViewModel.kt, UsuarioViewModel.kt, PerfilViewModel.kt

microservicios/
├── ms-usuarios/   # Spring Boot 4 · puerto 8081 · controller / service / repository / model / dto / exception
├── ms-recetas/    # Spring Boot 4 · puerto 8082 · mismas capas + migraciones Flyway
└── ms-cursos/     # Spring Boot 4 · puerto 8083 · cursos, módulos, lecciones, quiz, inscripciones, progreso y certificados
```

### ¿Por qué MVVM?
* **View (Compose):** solo dibuja el estado y avisa eventos (clic, texto). No sabe de HTTP.
* **ViewModel:** guarda el estado (`StateFlow`) y la lógica; sobrevive a la rotación de pantalla.
* **Repository:** único lugar que habla con Retrofit. Recibe la API por constructor → en las pruebas se reemplaza por un **mock**.
* **Flujo unidireccional (UDF):** la UI llama funciones del ViewModel → el ViewModel actualiza `uiState` → la UI se redibuja.

### Diferencia entre consumir la API externa y nuestros microservicios
| | Microservicios propios | API externa (TheMealDB) |
|---|---|---|
| Quién lo controla | Nosotros (código en `/microservicios`) | Un tercero |
| Operaciones | CRUD completo (GET/POST/PUT/DELETE) | Solo lectura (GET) |
| Datos | Nuestra base de datos MySQL | Datos públicos del proveedor |
| URL | `http://10.0.2.2:8081/` y `:8082/` (red local, HTTP) | `https://www.themealdb.com/api/json/v1/1/` |
| Formato | JSON definido por nosotros (DTO) | JSON definido por el proveedor (`{"meals":[...]}`) |

---

## 🔗 Endpoints utilizados

### Microservicio `ms-usuarios` (puerto 8081)
| Método | Endpoint | Uso en la app |
|---|---|---|
| POST | `/api/usuarios/login` | Iniciar sesión (200 usuario con su `rol` / 401) |
| POST | `/api/usuarios` | Crear cuenta (201 / 400 validación / 409 correo repetido) |
| GET | `/api/usuarios` · `/api/usuarios/{id}` | Listar / ver perfil |
| GET | `/api/usuarios/segmento?tipoNegocio=Pastelería` | Clientes segmentados por tipo de negocio |
| PUT | `/api/usuarios/{id}` | Editar cuenta (Configuración) |
| DELETE | `/api/usuarios/{id}` | Eliminar cuenta (Configuración) |
| POST | `/api/usuarios/recuperar` `{"correo":"..."}` | Generar código de recuperación (siempre 202; el código se imprime en la consola del servidor) |
| POST | `/api/usuarios/restablecer` `{"correo","codigo","nuevaClave"}` | Cambiar la clave con el código (200 / 400 código incorrecto, expirado o ya usado) |
| PUT | `/api/usuarios/{id}/rol` | Cambiar rol (`{"rol":"CHEF"}`); solo un ADMIN, identificado con la cabecera `X-Usuario-Id` (200 / 400 / 401 / 403 / 404 / 409) |

### Microservicio `ms-recetas` (puerto 8082)
Guarda 15 recetas semilla: las 5 originales (ids 1–5) y, desde M22, las 10 que la app tenía escritas en el código (ids 100–109, con las de Don Saco Roto y su video). Cada receta trae `imagen` y `video` (nombre de un recurso del APK o un archivo subido con `POST /api/media`), `productos` (ids del catálogo de la app) y `recetaDelDia`. Detalle en `microservicios/README.md`.

| Método | Endpoint | Uso en la app |
|---|---|---|
| GET | `/api/recetas` · `/api/recetas?categoria=Gelato` | Lista y filtro del Recetario Martini |
| GET | `/api/recetas/{id}` | Detalle |
| POST | `/api/recetas` + cabecera `X-Usuario-Id` | Publicar receta (oficial si es CHEF o ADMIN) |
| PUT | `/api/recetas/{id}` + cabecera `X-Usuario-Id` | Editar receta (autor o ADMIN) |
| DELETE | `/api/recetas/{id}` + cabecera `X-Usuario-Id` | Eliminar receta (autor o ADMIN) |

### Microservicio `ms-cursos` (puerto 8083)
Guarda el catálogo de cursos (7 cursos en 2–3 módulos cada uno, 38 lecciones con objetivo, insumos Martini, paso a paso y errores comunes, y un quiz final de 5 preguntas por curso) y las inscripciones con su progreso, así el avance se mantiene al cerrar la app. Un curso se termina al completar todas sus lecciones **y aprobar el quiz (≥ 60%)** (un curso sin quiz, solo con las lecciones); la corrección se hace en el servidor. La app usa el id del usuario logueado (guardado en DataStore); un invitado ve el catálogo, pero para inscribirse se le pide iniciar sesión. Sin ms-cursos encendido, la pantalla de cursos muestra el error con "Reintentar".

| Método | Endpoint | Uso |
|---|---|---|
| GET | `/api/cursos` · `/api/cursos/{id}` | Catálogo con lecciones / detalle de un curso |
| POST | `/api/cursos` + cabecera `X-Usuario-Id` | Crear curso (solo CHEF o ADMIN) |
| PUT · DELETE | `/api/cursos/{id}` + cabecera `X-Usuario-Id` | Editar o eliminar curso (autor o ADMIN; los cursos semilla solo ADMIN; DELETE da 409 si tiene inscripciones) |
| GET · PUT | `/api/cursos/{id}/preguntas` + cabecera `X-Usuario-Id` | Leer (con la respuesta correcta) o reemplazar el quiz del curso (autor o ADMIN; 3 a 20 preguntas de 4 opciones) |
| POST | `/api/cursos/{id}/inscripciones` `{"usuarioId":3}` | Inscribirse (201 / 404 curso / 409 ya inscrito) |
| GET | `/api/inscripciones?usuarioId=3` | Cursos del usuario con su progreso |
| PUT | `/api/inscripciones/{id}/lecciones/{leccionId}?usuarioNombre=...` | Marcar lección completada; con todas, se habilita el quiz (o, si el curso no tiene quiz, termina y emite el certificado) |
| POST | `/api/inscripciones/{id}/quiz` `{"respuestas":[0,3,2,1,0],"usuarioNombre":"..."}` | Corrige el quiz (409 si faltan lecciones); al aprobar fija `fechaTermino` y emite el certificado |
| GET | `/api/certificados?usuarioId=3` | Certificados del usuario ("Mis certificados" en el perfil) |
| GET | `/api/certificados/{codigo}` | Verificación pública de un certificado (404 si el código no existe) |

**Certificados (M14):** al terminar un curso la app muestra una pantalla de felicitación con el certificado (nombre, curso, chef, horas, fecha y código de verificación). Se puede compartir como PDF con la marca Master Martini, y queda en el perfil en «Mis certificados». Cada curso terminado tiene un solo certificado: rendir el quiz otra vez no crea otro.

### API externa TheMealDB
| Método | Endpoint | Uso en la app |
|---|---|---|
| GET | `https://www.themealdb.com/api/json/v1/1/filter.php?c=Dessert` | Grilla "Postres del mundo" |
| GET | `https://www.themealdb.com/api/json/v1/1/lookup.php?i={id}` | Detalle con instrucciones |

---

## 🧪 Pruebas Unitarias (JUnit 4 + MockK + kotlinx-coroutines-test)

**315 pruebas** (M24) **· 94,9% de cobertura de líneas en la lógica** (medida con 235 pruebas, antes de M19–M23; se vuelve a medir en el cierre) (paquetes `viewmodel`, `repository`, `model`, `ui/utils`; 98,6% sin `CertificadoPdf.kt`, que usa `PdfDocument` de Android y no corre en la JVM; `viewmodel` sola: 98,8%) **y 89% en la persistencia local** (paquete `data`, sin `data/remote`).

| Archivo | Qué prueba | Qué se mockea |
|---|---|---|
| `RecetaRepositoryTest` | 200/201/204, cabecera `X-Usuario-Id` en crear/editar/eliminar, subida multipart (campo `archivo`, tipo, contenido) y 415, errores 400/403/404/500 y sin conexión | `RecetaApiService` (Retrofit) con MockK |
| `RecetaMapperTest` | `RecetaDto` → `RecetaOficial`: recurso del APK, camino `/media` a URL completa, oficial, propia (`autorId`), datos opcionales | — |
| `UsuarioYPostresRepositoryTest` | Login 401 (y con `rol`), registro 409, listar usuarios y cambio de rol 200/403 con la cabecera `X-Usuario-Id`, recuperar clave 202 y restablecer 200/400, `meals: null` de TheMealDB | `UsuarioApiService`, `PostresApiService` |
| `RecetasDescubreViewModelTest` | Carga, error y reintentar, vacío, recetas propias; publicar subiendo foto y video (y si falla la subida), portada del APK, editar conservando o quitando archivos, eliminar con y sin permiso, 403 como mensaje | `RecetaRepository`, `LectorArchivos` |
| `AuthYPostresViewModelTest` | Login, registro (con región, comuna y dirección), PUT/DELETE de cuenta, búsqueda de postres | `UsuarioRepository`, `PostresRepository` |
| `AdministracionViewModelTest` | Panel de roles: listar, cambio de rol con éxito y con 403, sin conexión, no llama al servidor si no es admin | `UsuarioRepository` |
| `RolTest` | Permisos de los 4 roles, eliminar receta propia/ajena/oficial, crear y editar cursos, conversión del texto del servidor | — |
| `CursoRepositoryRemotoTest` | 200 (conversión DTO → modelo: precio, colores, imagen, módulos, video, preguntas; portada y video desde `/media`, orden por módulo, curso → borrador de edición), quiz 200/409 (con y sin certificado), certificados 200/500/sin conexión, crear/editar/eliminar con cabecera (403, 409), subida multipart, 404 y sin conexión | `CursoApiService` |
| `CursosViewModelTest` | Carga/error/reintentar, invitado pide login, progreso del servidor, inscribir, comprar, completar (y terminar) curso, Pro, "Mis cursos" por rol | `CursoRepository` |
| `EditorCursoViewModelTest` | Crear subiendo portada y video (y si falla la subida o el archivo no se lee), inválido, sin permiso, 403; editar precargado conservando o quitando archivos, chef sin permiso sobre semilla o ajeno, admin edita semilla; eliminar, 409, sin permiso | `CursoRepository`, `LectorArchivos` |
| `ValidadorCursoTest` | Reglas del formulario de cursos, precio, plantilla vacía, limpieza del contenido, siglas y armado del request (numeración y datos que se conservan al editar) | — |
| `CursosQuizViewModelTest` | Quiz bloqueado con lecciones pendientes, preguntas sin responder, aprobado (termina el curso), reprobado y reintentar, error del servidor | `CursoRepository` |
| `CertificadosViewModelTest` | Carga de "Mis certificados", error y reintentar, felicitación al aprobar (con el nombre enviado), sin repetirla al volver a rendir, cerrar sesión | `CursoRepository` |
| `CertificadoTest` | Fecha en español, horas en singular/plural y nombre seguro del PDF | — |
| `QuizYContenidoTest` | `ValidadorQuiz` y el formato del texto de las lecciones (títulos, viñetas, pasos) | — |
| `MainViewModelTest` | Navegación (eventos para la Activity), sesión, invitado, registro, edición y eliminación de cuenta, autor de comentarios | — |
| `ColeccionesViewModelTest`, `ComunidadViewModelTest`, `ConfiguracionViewModelTest` | Guardadas y carpetas; likes, comentarios, hilos de recetas y publicar en el foro; preferencias | `ColeccionesRepository`, `ComunidadRepository` |
| `UsuarioYPerfilViewModelTest` | Formulario de registro local y foto de perfil | — |
| `RecuperarClaveViewModelTest` | Recuperar contraseña: pedir código (éxito, correo inválido, sin conexión), restablecer (éxito, código inválido, datos inválidos), reenviar y cambiar correo | `UsuarioRepository` |
| `ValidadorAuthTest` | Validaciones de login, registro (falta región, falta comuna, comuna de otra región) y recuperación de contraseña | — |
| `DireccionViewModelTest` | Región filtra comunas y cambiarla vacía la comuna, validación en registro y perfil, cargar la dirección guardada | `RegionesRepository`, `UsuarioRepository` |
| `RegionesRepositoryLocalTest` | Lee `regiones_comunas.json`: 16 regiones, 346 comunas, comuna de ejemplo en su región | archivo real de `assets/` |
| `BuscadorOpcionesTest` | Búsqueda de comunas sin mayúsculas ni tildes | — |
| `ValidacionesTest` | Validador de recetas, RUT módulo 11, teléfono y correo | — |
| `EstadoDataStoreTest` | DataStore real en un archivo temporal: valores por defecto, guardar/cerrar sesión, modo, tamaño de letra, onboarding, datos y rol que sobreviven a reabrir la app y nombres de clave sin cambios | — (archivo temporal con `TemporaryFolder`) |
| `EstadoViewModelTest` | Carga inicial, seguir cambios del DataStore, `guardarSesion`, `alternarEstado` (mensaje de 2 s), escala de fuente y onboarding | `EstadoDataStore` |

* `MainDispatcherRule` reemplaza `Dispatchers.Main` (que no existe en la JVM) para poder probar `viewModelScope`.
* Ejecutar: `./gradlew testDebugUnitTest` · Reporte de cobertura: `./gradlew createDebugUnitTestCoverageReport` → `app/build/reports/coverage/test/debug/index.html`

---

## 🔐 APK Firmado

* **APK:** [`apk/MasterMartini-v2.0-release-firmado.apk`](apk/MasterMartini-v2.0-release-firmado.apk)
* **Llave:** `keystore/mastermartini-release.jks` · alias `mastermartini` · RSA 2048 · validez 10.000 días. **No está en este repositorio** (es público): se entrega aparte con la evaluación. Para compilar el release, copiarla en `keystore/` (el `.gitignore` excluye los `.jks`).
* **Configuración:** `signingConfigs { release { ... } }` en [`app/build.gradle.kts`](app/build.gradle.kts)

![Verificación del APK firmado y la llave .jks](docs/capturas/apk-firmado-y-jks.png)

**Cómo se generó:**
1. Crear la llave con `keytool` (incluido en el JDK) — equivalente a *Build → Generate Signed Bundle / APK → Create new...* en Android Studio:
   ```bash
   keytool -genkeypair -v -keystore keystore/mastermartini-release.jks -storetype JKS \
     -alias mastermartini -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Declarar `signingConfigs.release` en `app/build.gradle.kts` y asignarla al `buildType release`.
3. Compilar (con la llave copiada en `keystore/`): `./gradlew assembleRelease` → `app/build/outputs/apk/release/app-release.apk` (R8 desactivado: la optimización parcial rompía clases de Kotlin; `keepRules/rules.keep` queda listo por si se activa).
4. Verificar la firma:
   ```
   apksigner verify --print-certs apk/MasterMartini-v2.0-release-firmado.apk
   Verifies
   Verified using v2 scheme (APK Signature Scheme v2): true
   Signer #1 certificate DN: CN=Grupo 9 Master Martini, OU=DSY1105, O=Duoc UC, L=Santiago, ST=RM, C=CL
   ```

> ⚠️ El archivo `.jks` no se publica en GitHub; se entrega aparte. Las claves de la llave siguen escritas en `app/build.gradle.kts` por tratarse de un proyecto académico; en un proyecto real irían en variables de entorno o `local.properties`.

---

## 🎨 Sistema de Diseño Visual e Identidad

* **Paleta de Colores Corporativa:**
  * `MartiniGreen` (`#004D42`): Verde institucional principal.
  * `MartiniDarkKhaki` (`#B69F58`) / `MartiniKhaki` (`#FDF69E`): Dorados y tonos cálidos del emblema oficial.
  * `MartiniFloralWhite` (`#F8F8F2`): Fondo cálido limpio para interfaces gastronómicas.
  * Soporte nativo para **Tema Claro y Modo Oscuro**.
* **Tipografías:**
  * **Plus Jakarta Sans:** Títulos, encabezados y elementos de marca con curvas geométricas modernas.
  * **DM Sans:** Lectura descansada para descripciones, ingredientes y buscadores.
* **Animaciones Funcionales:**
  * `Animatable` para la secuencia de inicio en `SplashScreen` (zoom del emblema, fade in y despliegue de línea dorada).
  * `AnimatedContent` para transiciones suaves entre login y registro.
  * `animateColorAsState` para transiciones de estado en la barra de navegación flotante.
  * `AnimatedVisibility` para mensajes de confirmación y visibilidad de controles.

---

## 🛠️ Requisitos del Entorno y Pasos para Ejecutar

### Requisitos
* **Android Studio** Ladybug (2024.2.1) o superior · **JDK 17+** (app) · **Maven** · Android SDK `minSdk 24` / `targetSdk 37`.
* **Microservicios: JDK 17 o 21.** Con JDK 25 o superior Lombok no compila y `mvn` falla con `ExceptionInInitializerError`. En Mac se puede elegir la versión con `export JAVA_HOME=$(/usr/libexec/java_home -v 17)` antes de `mvn`.
* **MySQL** corriendo en `localhost:3306` (XAMPP: usuario `root` sin clave). Las bases de datos se crean solas (`createDatabaseIfNotExist=true`) y las tablas + datos de ejemplo las crea **Flyway**.
* Emulador Android (ej. Pixel 7, API 34+) o celular físico en la misma red Wi-Fi que el PC.

### 1. Levantar los microservicios (primero)
```bash
cd microservicios/ms-usuarios
mvn spring-boot:run          # http://localhost:8081

cd microservicios/ms-recetas
mvn spring-boot:run          # http://localhost:8082

cd microservicios/ms-cursos
mvn spring-boot:run          # http://localhost:8083
```
* Si MySQL tiene clave: definir las variables de entorno `DB_USER` y `DB_PASS` antes de `mvn spring-boot:run`.
* **Sin MySQL** (base de datos H2 en archivo): `mvn spring-boot:run -Dspring-boot.run.profiles=h2`
* Probar: abrir `http://localhost:8082/api/recetas` en el navegador o importar `microservicios/MasterMartini.postman_collection.json` en Postman.
* Usuario de prueba: **demo@mastermartini.cl / Martini123**
* Usuarios de prueba por rol (ms-usuarios; el registro desde la app siempre crea `CLIENTE`):

  | Rol | Correo | Clave |
  |---|---|---|
  | `CLIENTE` | demo@mastermartini.cl | `Martini123` |
  | `CLIENTE` | pedro.soto@panaderiasoto.cl | `Panadero2026` |
  | `CHEF` | ana.perez@pasteleriadulce.cl | `Chefana2026` |
  | `ADMIN` | admin@mastermartini.cl | `Admin2026` |
  | `INVITADO` | (sin cuenta: "Explorar como invitado" en la app) | — |

  Qué cambia en la app según el rol (permisos en `model/Rol.kt`; el rol se muestra en el Perfil y se guarda en DataStore):

  | Rol | Puede | Dónde se ve |
  |---|---|---|
  | `INVITADO` | Solo leer | Detalle de receta: "Inicia sesión para comentar" en vez del campo de comentario |
  | `CLIENTE` | Comentar, publicar recetas propias, borrar las suyas | Campo de comentario; botón eliminar en sus recetas |
  | `CHEF` | Además publicar recetas oficiales | "+ Crear receta": interruptor "Publicar como receta oficial" (sello verificado) |
  | `ADMIN` | Además moderar y cambiar roles | Borrar comentarios y recetas ajenas (no oficiales); Perfil → Tu cuenta → Administración → "Gestionar roles" |

### 2. Ejecutar la app
1. `git clone https://github.com/vguzc/AppMasterMartini_Grupo9.git` y abrir la carpeta en Android Studio (**File > Open**).
2. Sincronizar Gradle y presionar **Run 'app'** (`Shift + F10`) con el emulador seleccionado.
3. **Emulador:** no hay que cambiar nada (`10.0.2.2` = localhost del PC). **Celular físico:** cambiar `ApiConfig.HOST` en `data/remote/RetrofitClient.kt` por la IP del PC (`ipconfig`).
4. Iniciar sesión con el usuario de prueba o crear una cuenta → Home → **Recetas** (CRUD contra ms-recetas, con fotos y videos) y **Postres del mundo** (API externa).
5. **Android 17 (API 37):** al abrir la app aparece el permiso *"dispositivos cercanos / red local"* → **Permitir**. Android 17 bloquea las conexiones a la red local (donde corren los microservicios) si no se concede `ACCESS_LOCAL_NETWORK`. En Android 16 o anterior no aparece.

### 3. Pruebas y APK
```bash
./gradlew testDebugUnitTest                 # pruebas unitarias de la app
./gradlew createDebugUnitTestCoverageReport # reporte de cobertura
./gradlew assembleRelease                   # APK firmado
cd microservicios/ms-recetas && mvn test    # pruebas del backend (igual en ms-usuarios y ms-cursos)
```

---

## 📄 Licencia y Contexto
Proyecto desarrollado exclusivamente con fines formativos y académicos para la asignatura de **Desarrollo de Aplicaciones Móviles (DSY1105)** en **Duoc UC**. Todos los derechos de marca, logotipos y nombres de productos pertenecen a **Master Martini Chile / Grupo Unigrà**.
