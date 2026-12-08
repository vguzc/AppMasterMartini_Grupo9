# Microservicios Master Martini

Backend de la app Android **Master Martini** (Duoc UC, DSY1105). Son tres microservicios Spring Boot independientes, y cada uno tiene su propia base de datos:

| Servicio      | Puerto | Base de datos (MySQL)      | Responsabilidad                                   |
|---------------|--------|----------------------------|---------------------------------------------------|
| `ms-usuarios` | 8081   | `mastermartini_usuarios`   | Perfiles de clientes/prospectos, segmentación, login |
| `ms-recetas`  | 8082   | `mastermartini_recetas`    | Recetas técnicas publicadas desde la app          |
| `ms-cursos`   | 8083   | `mastermartini_cursos`     | Cursos, módulos, lecciones y quiz; inscripciones, progreso y certificados |

**Tecnologías:** Spring Boot 4.0.6, Java 17, Maven, Spring Web MVC, Spring Data JPA, Bean Validation, Flyway, MySQL (y H2 opcional), Lombok, BCrypt (`spring-security-crypto`), JUnit 5, Mockito y MockMvc.

## Estructura de cada servicio

```
src/main/java/mastermartini/<servicio>/
├── controller/   Endpoints REST (reciben y responden JSON)
├── service/      Lógica de negocio
├── repository/   Acceso a datos (Spring Data JPA)
├── model/        Entidades JPA (tablas)
├── dto/          Objetos de entrada/salida (Request, Response, ErrorResponse)
├── exception/    Excepciones propias + GlobalExceptionHandler (@RestControllerAdvice)
├── cliente/      (solo ms-recetas) cliente HTTP a ms-usuarios para saber el rol de quien escribe
└── config/       (solo ms-usuarios) bean BCryptPasswordEncoder
src/main/resources/
├── application.properties      MySQL (por defecto)
├── application-h2.properties   Perfil h2 (base en archivo, sin MySQL)
└── db/migration/               V1__crear_tabla_*.sql y V2__datos_iniciales.sql (Flyway)
```

Flyway crea las tablas y carga los datos de ejemplo la primera vez que arranca el servicio. Hibernate solo **valida** el esquema (`ddl-auto=validate`).

> **ms-recetas y ms-cursos necesitan a ms-usuarios encendido para crear, editar o eliminar recetas y cursos** (consultan el rol de quien lo pide). Los `GET`, las inscripciones, el quiz y los certificados funcionan sin él. La URL de ms-usuarios se configura con la variable de entorno `MS_USUARIOS_URL` (por defecto `http://localhost:8081`).

## Cómo ejecutarlos

Requisitos: JDK 17 o superior. Maven no es obligatorio, porque cada servicio trae el wrapper `mvnw`.

### Opción A: con MySQL (XAMPP)

1. Encender MySQL en XAMPP. Por defecto se usa el usuario `root` sin clave. **No hace falta crear las bases**: la URL usa `createDatabaseIfNotExist=true`.
2. En una terminal por servicio:

```bash
cd ms-usuarios
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run

cd ms-recetas
./mvnw spring-boot:run

cd ms-cursos
./mvnw spring-boot:run
```

Si tu MySQL tiene otro usuario o clave, defínelos con variables de entorno antes de ejecutar:

```bash
# Git Bash / Linux / macOS
DB_USER=root DB_PASS=miClave ./mvnw spring-boot:run
# PowerShell
$env:DB_USER="root"; $env:DB_PASS="miClave"; .\mvnw.cmd spring-boot:run
```

### Opción B: sin MySQL (perfil h2)

La base queda guardada en la carpeta `./data/` de cada servicio.

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2                 # Git Bash / Linux / macOS
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=h2"           # PowerShell (con comillas)
java -jar target/ms-recetas-0.0.1-SNAPSHOT.jar --spring.profiles.active=h2   # con el .jar
```

Consola H2: http://localhost:8081/h2-console, http://localhost:8082/h2-console y http://localhost:8083/h2-console
(JDBC URL `jdbc:h2:file:./data/mastermartini_<usuarios|recetas|cursos>;MODE=MySQL;DATABASE_TO_LOWER=TRUE`, usuario `sa`, clave vacía).

### Con el .jar

```bash
./mvnw clean package
java -jar target/ms-usuarios-0.0.1-SNAPSHOT.jar                              # MySQL
java -jar target/ms-recetas-0.0.1-SNAPSHOT.jar --spring.profiles.active=h2   # H2
```

### Tests

```bash
./mvnw test
```

Cada servicio tiene tests unitarios del Service (JUnit 5 + Mockito, con el repository simulado) y tests del Controller (`@WebMvcTest` + MockMvc, con el service simulado). No necesitan MySQL. En `ms-recetas`, el service se prueba con el cliente de ms-usuarios simulado (permisos por rol) y `UsuariosClienteTest` prueba ese cliente con `MockRestServiceServer` (404 → 403, error o servicio apagado → 503). `ms-usuarios` tiene una prueba de integración (`UsuariosIntegracionTest`) que aplica las migraciones en H2 en memoria, comprueba que cada cuenta semilla inicia sesión con su rol y recorre la recuperación de contraseña (pedir código → restablecer → login con la clave nueva → el código no sirve dos veces). En `ms-cursos` pasa lo mismo con `CursoService` y su `UsuariosClienteTest` (permisos de cursos, M17). `ms-recetas` tiene una prueba de integración (`RecetasIntegracionTest`, con el cliente de ms-usuarios simulado) que aplica las migraciones Flyway en H2 en memoria con `ddl-auto=validate`, comprueba las 15 recetas semilla (foto, video, productos, autor, receta del día) y que una receta nueva no choca con los ids explícitos 100–109. `ms-cursos` además tiene una prueba de integración (`CursosIntegracionTest`, con el cliente de ms-usuarios simulado) que aplica las migraciones Flyway en H2 en memoria, comprueba que los cursos semilla no tienen autor y que solo un ADMIN los edita, y recorre el flujo inscripción → completar todas las lecciones → quiz reprobado → quiz aprobado (curso terminado) → certificado emitido una sola vez y verificable por su código.

Usar **JDK 17 o 21**: con JDK 25 o superior Lombok falla con `ExceptionInInitializerError`.

### Desde la app Android

El emulador de Android ve el computador en `10.0.2.2`, así que las URLs base de Retrofit son:

- `http://10.0.2.2:8081/` (usuarios)
- `http://10.0.2.2:8082/` (recetas)
- `http://10.0.2.2:8083/` (cursos)

Como son HTTP (sin HTTPS), la app necesita `android:usesCleartextTraffic="true"` o una `network_security_config`.

## Datos de ejemplo

**Usuarios** (`ms-usuarios`). Las claves se guardan como hash BCrypt.

| id | nombre        | handle         | correo                         | clave            | tipoNegocio | rol         |
|----|---------------|----------------|--------------------------------|------------------|-------------|-------------|
| 1  | Ana Pérez     | @chefana       | ana.perez@pasteleriadulce.cl   | `Chefana2026`    | Pastelería  | **CHEF**    |
| 2  | Pedro Soto    | @panaderosoto  | pedro.soto@panaderiasoto.cl    | `Panadero2026`   | Panadería   | **CLIENTE** |
| 3  | Demo Martini  | @demomartini   | **demo@mastermartini.cl**      | **`Martini123`** | Emprendedor | **CLIENTE** |
| 4* | Admin Martini | @adminmartini  | admin@mastermartini.cl         | `Admin2026`      | Emprendedor | **ADMIN**   |

\* El admin lo agrega `V3__agregar_rol.sql`: en una base nueva queda con id 4; en una base que ya tenía usuarios creados toma el siguiente id libre (verlo con `GET /api/usuarios` o en la respuesta del login).

**Roles** (M07). En la base se guardan `CLIENTE`, `CHEF` y `ADMIN` (`INVITADO` existe solo en la app, para quien entra sin cuenta):

| Rol | Privilegios |
|---|---|
| `CLIENTE` | Cuenta normal: publica en la comunidad, guarda recetas y toma cursos. Es el rol de toda cuenta nueva. |
| `CHEF` | Lo de CLIENTE + publica recetas oficiales y cursos. |
| `ADMIN` | Lo de CHEF + modera la comunidad y cambia roles. |

**Recetas** (`ms-recetas`): 15 recetas.
- Ids 1–5 (`V2__datos_iniciales.sql`): Chocolatería, Pastelería, Bollería, Gelato y Salados. Son **oficiales** (`V3__receta_oficial.sql`) y su `autorId` coincide con ms-usuarios: recetas 1 y 2 de Ana (id 1), 3 de Pedro (id 2), 4 y 5 de Demo (id 3).
- Ids 100–109 (`V5__recetas_de_la_app.sql`, M22): las 10 que la app tenía escritas en `RecetasDescubreRepositoryLocal`. Las de "Master Martini Oficial" son oficiales y sin `autorId` (solo un `ADMIN` las edita o borra); las de Don Saco Roto (102, 103, 104) y Valentina Soto (107) son de la comunidad, también sin `autorId`. La 100 (Torta Bianca) es la receta del día. 102 y 103 traen video.
- Todas traen `imagen` (y las que tienen video, `video`) como nombre de un recurso del APK.

**Cursos** (`ms-cursos`): los 7 cursos y 38 lecciones que usa la pantalla de cursos de la app, con los mismos ids (cursos 1–7, lecciones 101–106, 201–205, …, 701–705), ratings, reseñas, precios y colores. `V3__ratings_y_portadas.sql` (M12) da un rating distinto a cada curso, portadas propias a los cursos 4 y 7 y precio original al curso con 30% de descuento. `V4__modulos_contenido_y_quiz.sql` (M13) agrega 2–3 módulos por curso, el texto completo de las 38 lecciones (objetivo, insumos, paso a paso y errores comunes), un video de referencia por curso y un quiz de 5 preguntas por curso. No hay inscripciones iniciales.

## Endpoints

### ms-usuarios (http://localhost:8081)

| Método | Ruta                                          | Respuestas            |
|--------|-----------------------------------------------|-----------------------|
| GET    | `/api/usuarios`                               | 200 lista             |
| GET    | `/api/usuarios/{id}`                          | 200, 404              |
| GET    | `/api/usuarios/segmento?tipoNegocio=Pastelería` | 200 lista (sin importar mayúsculas) |
| POST   | `/api/usuarios`                               | 201, 400, 409         |
| PUT    | `/api/usuarios/{id}`                          | 200, 400, 404, 409    |
| DELETE | `/api/usuarios/{id}`                          | 204, 404              |
| POST   | `/api/usuarios/login`                         | 200 (incluye `rol`), 401 |
| PUT    | `/api/usuarios/{id}/rol` + cabecera `X-Usuario-Id` | 200, 400, 401, 403, 404, 409 |
| POST   | `/api/usuarios/recuperar`                     | 202 (siempre, exista o no el correo), 400 |
| POST   | `/api/usuarios/restablecer`                   | 200, 400              |

Request (`POST`/`PUT`):

```json
{"nombre":"Sofía Muñoz","handle":"","correo":"sofia@correo.cl","clave":"Helado2026",
 "telefono":"+56977778888","rut":"18.765.432-1","tipoNegocio":"Heladería",
 "tamanoNegocio":"Micro","intereses":"Gelato,Decoración",
 "region":"Región de Valparaíso","comuna":"Viña del Mar","direccion":"Av. Libertad 123"}
```

- `nombre` y `correo` son obligatorios, y el correo debe tener formato válido.
- `clave`: al crear es obligatoria y debe tener al menos 6 caracteres. Al editar, si viene vacía o `null`, se mantiene la clave anterior.
- `handle`: es opcional. Si viene vacío se genera desde el nombre (`"Sofía Muñoz"` → `@sofiamunoz`, y `@sofiamunoz2` si ya existe). Si no empieza con `@`, se le agrega. Al editar, si viene vacío se mantiene el actual.
- Correo o handle ya usados por otro usuario → **409**.
- En PUT, los campos opcionales que vengan `null` (o no se envíen) **mantienen su valor actual**; así la app puede mandar solo lo que se editó. Para borrar un dato, enviar `""`.
- `region` y `comuna` (hasta 60 caracteres) y `direccion` (calle y número, hasta 150) son opcionales en el servidor (migración `V5__direccion.sql`; los usuarios anteriores quedan en `null`). La app las exige al registrarse y elige región y comuna de una lista; el servidor no revisa que la comuna sea de la región.
- El registro (`POST /api/usuarios`) **siempre crea `CLIENTE`**: si el JSON trae `"rol"`, se ignora. `PUT /api/usuarios/{id}` tampoco cambia el rol.

Cambio de rol (`PUT /api/usuarios/{id}/rol`, cuerpo `{"rol":"CHEF"}`): quien lo pide manda **su propio id en la cabecera `X-Usuario-Id`** (el `id` que devolvió su login) y debe ser `ADMIN`.

- Sin la cabecera → **401**. El solicitante no existe o no es `ADMIN` → **403**. El usuario `{id}` no existe → **404**.
- Un `ADMIN` no puede cambiar su propio rol → **409** (así no se queda el sistema sin administrador por error).

**Recuperación de contraseña.** No hay servidor de correo: **el código se imprime en la consola (log) de ms-usuarios**.

1. `POST /api/usuarios/recuperar` con `{"correo":"demo@mastermartini.cl"}` → **202** con un mensaje. Responde igual aunque el correo no exista, para no revelar qué cuentas hay. Si existe, en la consola aparece:
   ```
   [RECUPERACION] Código para demo@mastermartini.cl: 619712 (válido hasta 2026-12-02T09:51:15)
   ```
2. `POST /api/usuarios/restablecer` con `{"correo":"demo@mastermartini.cl","codigo":"619712","nuevaClave":"NuevaMartini1"}` → **200**, y la clave nueva queda guardada con BCrypt.

- El código tiene 6 dígitos, vale **15 minutos** y sirve **una sola vez**. Pedir otro código invalida el anterior.
- Código incorrecto, expirado, ya usado o correo inexistente → **400** con el mismo mensaje (`errores.codigo`). Tras **5 intentos fallidos** el código deja de servir y hay que pedir otro.
- `nuevaClave` debe tener entre 6 y 72 caracteres, y `codigo` exactamente 6 dígitos (si no, 400 con el detalle por campo).
- Los códigos se guardan en la tabla `codigo_recuperacion` (migración `V4__codigo_recuperacion.sql`).
- `rol` vacío o distinto de `CLIENTE`/`CHEF`/`ADMIN` → **400**.
- Es una autorización simple para el proyecto (no hay token): la cabecera se puede falsificar. Ver "Decisiones" en `docs/PROGRESO.md`.

Respuesta (`UsuarioResponse`, nunca incluye la clave):

```json
{"id":3,"nombre":"Demo Martini","handle":"@demomartini","correo":"demo@mastermartini.cl",
 "telefono":"+56955556666","rut":"11.111.111-1","tipoNegocio":"Emprendedor",
 "tamanoNegocio":"Micro","intereses":"Gelato,Chocolatería,Pastelería",
 "fechaRegistro":"2026-11-01T10:00:00","rol":"CLIENTE",
 "region":null,"comuna":null,"direccion":null}
```

### ms-recetas (http://localhost:8082)

| Método | Ruta                               | Respuestas         |
|--------|------------------------------------|--------------------|
| GET    | `/api/recetas` (opcional `?categoria=Gelato`) | 200 lista, de la más nueva a la más antigua |
| GET    | `/api/recetas/{id}`                | 200, 404           |
| POST   | `/api/recetas` + cabecera `X-Usuario-Id` | 201, 400, 401, 403, 503 |
| PUT    | `/api/recetas/{id}` + cabecera `X-Usuario-Id` | 200, 400, 401, 403, 404, 503 |
| DELETE | `/api/recetas/{id}` + cabecera `X-Usuario-Id` | 204, 401, 403, 404, 503 |

**Permisos (M16).** Los `GET` son públicos. Para escribir, quien lo pide manda **su propio id en la cabecera `X-Usuario-Id`** (como el cambio de rol de ms-usuarios) y ms-recetas consulta su rol con `GET /api/usuarios/{id}` en ms-usuarios:

- **Crear:** cualquier usuario registrado. El servidor fija `autorId` (la cabecera), `autorNombre` (el nombre en ms-usuarios) y `oficial`: `true` si es `CHEF` o `ADMIN` (receta oficial), `false` si es `CLIENTE` (receta de la comunidad). Si el JSON trae esos campos, se ignoran.
- **Editar y eliminar:** solo el autor o un `ADMIN` (el admin puede con cualquiera, también las oficiales). Editar no cambia el autor ni `oficial`.
- Sin la cabecera → **401**. El usuario no existe en ms-usuarios → **403**. No es el autor ni `ADMIN` → **403**. La receta no existe → **404** (se revisa antes que el usuario). ms-usuarios apagado o con error → **503** `"No se pudo verificar el usuario: ms-usuarios no está disponible. Intenta más tarde."`.
- Es la misma autorización simple sin token que el cambio de rol: la cabecera se puede falsificar.

Request:

```json
{"titulo":"Macarons de maracuyá","descripcion":"...","categoria":"Pastelería",
 "porciones":24,"tiempoMinutos":150,"dificultad":"Avanzada",
 "ingredientes":"150 g de harina de almendra\n110 g de claras",
 "pasos":"Tamizar.\nHornear a 150 °C.",
 "productos":["ariba-choc","decor-up"],
 "imagen":"/media/3f2b1c0e-7a.jpg","video":"video_don_saco_roto_1"}
```

Validaciones:

- `titulo`: obligatorio, entre 3 y 120 caracteres.
- `categoria`, `ingredientes` y `pasos`: obligatorios.
- `porciones` y `tiempoMinutos`: deben ser al menos 1.
- Largos máximos: `categoria` 50, `dificultad` 20.
- `productos` (opcional): ids del catálogo de la app (`ariba-choc`, `caravella-cream`, `decor-up`, `orasi-barista`, `maxime-butter`), hasta 8, cada uno con minúsculas, dígitos y `-`. Los repetidos se guardan una vez.
- `imagen` y `video` (opcionales, `null` = sin foto o sin video): o el **nombre de un recurso de la app** (minúsculas, dígitos y `_`, ej. `receta_cioccolato`, `video_don_saco_roto_1`) o el **camino que devolvió `POST /api/media`** (`/media/<uuid>.jpg|png|webp` para la imagen, `/media/<uuid>.mp4` para el video). Una URL completa, otra extensión o un texto vacío → **400** con el error en `errores.imagen` / `errores.video`. Los recursos de la app no se comprueban en el servidor (el nombre lo resuelve la app).
- `ingredientes` y `pasos` se escriben uno por línea (`\n`).

La respuesta trae los mismos campos más `id`, `autorId`, `autorNombre`, `oficial` (true/false), `recetaDelDia` (true/false), `fechaCreacion` y `fechaActualizacion`, con formato `"2026-11-30T12:00:00"`. `productos` siempre es una lista (vacía si no hay). `recetaDelDia` lo fija solo la semilla: si viene en el request, se ignora.

Desde M22 (`V4__multimedia_y_productos.sql`) ya no existe `productoMartini`: el nombre que tenía cada receta pasó a su id en `productos` (Ariba → `ariba-choc`, Caravella → `caravella-cream`, Decor Up → `decor-up`, OraSì → `orasi-barista`, Maxime → `maxime-butter`).

### ms-cursos (http://localhost:8083)

| Método | Ruta                                          | Respuestas              |
|--------|-----------------------------------------------|-------------------------|
| GET    | `/api/cursos`                                 | 200 lista (por `moduloNumero`), cada curso con sus lecciones |
| GET    | `/api/cursos/{id}`                            | 200, 404                |
| POST   | `/api/cursos` + cabecera `X-Usuario-Id`       | 201, 400, 401, 403, 503 |
| PUT    | `/api/cursos/{id}` + cabecera `X-Usuario-Id`  | 200, 400, 401, 403, 404, 503 |
| DELETE | `/api/cursos/{id}` + cabecera `X-Usuario-Id`  | 204, 401, 403, 404, 409 (tiene inscripciones), 503 |
| GET    | `/api/cursos/{id}/preguntas` + cabecera `X-Usuario-Id` | 200 quiz **con** la respuesta correcta (autor o ADMIN), 401, 403, 404, 503 |
| PUT    | `/api/cursos/{id}/preguntas` + cabecera `X-Usuario-Id` | 200 quiz guardado, 400, 401, 403, 404, 503 |
| POST   | `/api/cursos/{id}/inscripciones`              | 201, 400, 404, 409 (ya inscrito) |
| GET    | `/api/inscripciones?usuarioId=3`              | 200 lista, 400 sin `usuarioId` |
| PUT    | `/api/inscripciones/{id}/lecciones/{leccionId}?usuarioNombre=` | 200, 400 (nombre > 100), 404 (inscripción inexistente o lección de otro curso) |
| POST   | `/api/inscripciones/{id}/quiz`                | 200 resultado (con `certificado` si el curso quedó terminado), 400 (faltan respuestas, opción inválida o nombre > 100), 404, 409 (lecciones pendientes) |
| GET    | `/api/certificados?usuarioId=3`               | 200 lista (los más nuevos primero), 400 sin `usuarioId` |
| GET    | `/api/certificados/{codigo}`                  | 200 (verificación pública), 404 código inexistente |

**Permisos de cursos (M17, migración `V6__autor_curso.sql`).** Los `GET`, las inscripciones, el quiz y los certificados no cambian. Para `POST`, `PUT` y `DELETE /api/cursos` quien lo pide manda **su propio id en la cabecera `X-Usuario-Id`** y ms-cursos consulta su rol en ms-usuarios (igual que ms-recetas):

- **Crear:** solo `CHEF` o `ADMIN` (`CLIENTE` → **403**). El servidor guarda `autorId` desde la cabecera; si el JSON no trae `chef`, se usa el nombre del usuario en ms-usuarios.
- **Editar y eliminar:** el autor o un `ADMIN`. Los 7 cursos semilla tienen `autorId: null` (son de Master Martini): solo un `ADMIN` los edita o borra. Editar no cambia el autor; si el `PUT` no trae `chef`, se conserva el actual. Borrar un curso con inscripciones sigue dando **409**.
- Sin la cabecera → **401**. El usuario no existe → **403**. No es el autor ni `ADMIN` → **403**. El curso no existe → **404** (se revisa antes que el usuario). ms-usuarios apagado o con error → **503**.
- Autorización simple sin token, como en ms-usuarios y ms-recetas: la cabecera se puede falsificar.

Request de curso (`POST`/`PUT`):

```json
{"moduloNumero":8,"titulo":"Galletas decoradas","especialidades":["GALLETAS"],
 "nivel":"Básico","chef":"Chef Ana","duracion":"1h 30m","insumoClave":"Decor Up",
 "resumen":"Glaseado real y decoración","descripcionDetallada":"...",
 "imagen":"curso_bombones_finitos","precio":4990,"precioOriginal":null,
 "rating":4.7,"reviewsCount":0,"siglasBadge":"Ga","colorBadge":"#5C3828",
 "colorFondoCard":"#FBF4F0","descuentoBadge":"Nuevo",
 "lecciones":[{"numero":1,"titulo":"Masa sablée","duracionTexto":"15 mins","contenido":"..."},
              {"numero":2,"titulo":"Glasé real","duracionTexto":"20 mins"}]}
```

- Obligatorios: `moduloNumero` (≥ 1), `titulo` (3 a 150), `especialidades` (al menos una), `nivel`, `resumen`, `precio` (≥ 0; **0 = gratis**) y `lecciones` (al menos una, cada una con `numero` ≥ 1 y `titulo`).
- `especialidades`: `CHOCOLATERIA`, `PASTELERIA_VITRINA`, `HELADERIA`, `BOLLERIA`, `MASAS_DE_HOJA`, `GALLETAS`, `EMPANADAS`, `PRODUCTOS_DE_HORNEO` (las de `EspecialidadCurso` en la app). Otro valor → 400.
- `rating` entre 0 y 5; colores con formato `#RRGGBB`.
- `imagen` (portada) y `lecciones[].video` (opcionales, `null` = sin archivo), desde M24 con la misma regla que ms-recetas: o el **nombre de un recurso de la app** (minúsculas, dígitos y `_`, ej. `curso_gelato_orasi`, `video_don_saco_roto_1`) o el **camino que devolvió `POST /api/media` de ms-cursos** (`/media/<uuid>.jpg|png|webp` para la portada, `/media/<uuid>.mp4` para el video). Una URL completa, otra extensión o un texto vacío → **400** con el error en `errores.imagen` / `errores['lecciones[0].video']`. Máximo 100 caracteres (largo de la columna).
- `chef` es opcional (máx. 100): sin él se usa el nombre del autor (al crear) o se conserva el actual (al editar).
- Dos lecciones con el mismo `numero` → 400.
- `modulos` (opcional): `[{"numero":1,"titulo":"Base"}, ...]`; cada lección puede indicar `modulo` (por defecto 1, debe existir), `contenido` (texto con `# Objetivo`, `# Insumos`, `# Paso a paso`, `# Errores comunes`) y `video` (ver arriba). Sin `modulos`, al crear se usa un módulo 1 y al editar se conservan los actuales. Este request no toca las preguntas del quiz: se editan con `PUT /api/cursos/{id}/preguntas` (M25, abajo).
- **PUT sincroniza las lecciones por `numero`:** las que ya existen se editan y conservan su id (y el progreso de los alumnos), las nuevas se crean y las que no vienen se eliminan.

La respuesta trae además `id`, `autorId` (`null` en los cursos de Master Martini), `esGratuito`, `leccionesCount`, cada lección con su `id`, `modulo` y `video`, los `modulos` y las `preguntas` del quiz (`id`, `numero`, `enunciado`, `opciones`) **sin la respuesta correcta**: la corrección se hace solo en el servidor.

**Editor del quiz (M25).** Mismos permisos que editar el curso (autor o `ADMIN`; los cursos semilla solo `ADMIN`), con la cabecera `X-Usuario-Id`:

- `GET /api/cursos/{id}/preguntas` → las preguntas **con** `respuestaCorrecta` (índice 0–3). Es la única ruta que la entrega; el catálogo sigue sin ella.
- `PUT /api/cursos/{id}/preguntas` **reemplaza todo el quiz**, en el orden de la lista (se numeran 1..n):

```json
{"preguntas":[
  {"enunciado":"¿Temperatura de trabajo de la cobertura oscura?","opciones":["45 °C","31 °C","20 °C","60 °C"],"respuestaCorrecta":1},
  {"enunciado":"...","opciones":["...","...","...","..."],"respuestaCorrecta":0},
  {"enunciado":"...","opciones":["...","...","...","..."],"respuestaCorrecta":3}]}
```

- Reglas (400 con el campo en `errores`, p. ej. `errores['preguntas[0].opciones[1]']`): de **3 a 20 preguntas**; `enunciado` obligatorio (máx. 300); **exactamente 4 opciones** no vacías (máx. 150, sin saltos de línea); `respuestaCorrecta` obligatoria entre 0 y 3. Opciones repetidas en una pregunta (sin distinguir mayúsculas) → 400 en `mensaje`. No se puede dejar un curso sin quiz por esta ruta.
- Cambiar el quiz **no toca inscripciones ni certificados**: quien ya aprobó o terminó lo conserva; quien no, rinde el quiz nuevo.

**Curso sin quiz (M25, migración `V7__curso_sin_quiz_termina.sql`).** Un curso sin preguntas (p. ej. recién creado desde la app) **termina al completar todas sus lecciones**: `quizDisponible` queda en `false` y el certificado se emite en el `PUT …/lecciones/{leccionId}` que completa la última. Para que lleve el nombre, ese `PUT` acepta `?usuarioNombre=` (opcional, máx. 100; sin él, "Estudiante Master Martini"). V7 termina las inscripciones que ya tenían todo completo en un curso sin preguntas; su certificado se emite al listar `GET /api/certificados?usuarioId=`.

Inscripción: `POST /api/cursos/4/inscripciones` con `{"usuarioId":3}` (el id de ms-usuarios; este servicio no lo consulta). Respuesta:

```json
{"id":1,"usuarioId":3,"cursoId":4,"cursoTitulo":"Gelatería Italiana & Formulación Plant-Based OraSì",
 "fechaInscripcion":"2026-12-02T00:44:35","leccionesCompletadas":[401,402,403,404],
 "totalLecciones":4,"porcentaje":100,"terminada":true,"fechaTermino":"2026-12-02T00:44:36"}
```

La respuesta incluye además `quizDisponible` (todas las lecciones completadas y el curso tiene quiz), `quizAprobado` y `quizPorcentaje` (mejor resultado; `null` si no lo ha rendido). Marcar una lección ya completada no cambia nada.

**Quiz final y término del curso (M13):** `POST /api/inscripciones/{id}/quiz` con `{"respuestas":[0,3,2,1,0]}` (índice de la opción elegida en cada pregunta, en orden). Solo se puede rendir con todas las lecciones completadas (409 si no). Se aprueba con **60% o más** (con 5 preguntas, 3 correctas aprueban); se puede repetir y se guarda el mejor porcentaje. Respuesta:

```json
{"correctas":3,"total":5,"porcentaje":60,"aprobado":true,"detalle":[true,true,true,false,false],
 "inscripcion":{"id":1,"porcentaje":100,"terminada":true,"quizAprobado":true,"quizPorcentaje":60,"...":"..."}}
```

El curso queda `terminada: true` (con `fechaTermino`) cuando están **todas las lecciones completadas y el quiz aprobado** (o, desde M25, todas las lecciones si el curso no tiene preguntas). Las inscripciones que ya habían terminado antes de V4 quedan con el quiz aprobado.

**Certificados (M14, migración `V5__certificados.sql`):** al terminar un curso se emite un certificado, **uno solo por inscripción**: rendir el quiz otra vez o volver a completar una lección devuelve el mismo. El quiz no consulta ms-usuarios (solo las escrituras de cursos lo hacen, M17), así que la app manda el nombre en el quiz (`"usuarioNombre"`, opcional, máx. 100); sin nombre se imprime "Estudiante Master Martini". El nombre que queda es el del primer envío que terminó el curso. El certificado guarda una copia de los datos (el título y el chef no cambian aunque después se edite el curso) y las horas se redondean desde la duración del curso ("3h 20m" → 3, "2h 30m" → 3, mínimo 1). Respuesta del quiz aprobado:

```json
{"aprobado":true,"porcentaje":100,"inscripcion":{"terminada":true,"...":"..."},
 "certificado":{"codigo":"MM-NMK8-V3AY","usuarioId":78,"usuarioNombre":"Ana Pérez","cursoId":4,
                "cursoTitulo":"Gelatería Italiana & Formulación Plant-Based OraSì","chef":"Maestro Paolo Conti",
                "horas":3,"fechaEmision":"2026-12-02T02:56:01"}}
```

El código (`MM-XXXX-XXXX`, sin 0/O ni 1/I/L para que no se confundan) es público: `GET /api/certificados/{codigo}` lo verifica sin iniciar sesión (acepta minúsculas). `GET /api/certificados?usuarioId=` emite en ese momento los certificados que falten de cursos terminados antes de M14, para que ningún curso terminado quede sin el suyo.

### Fotos y videos (ms-recetas y ms-cursos, M20)

Los dos servicios tienen el mismo par de endpoints; cada uno guarda sus archivos en su propia carpeta.

| Método | Ruta                                              | Respuestas                |
|--------|---------------------------------------------------|---------------------------|
| POST   | `/api/media` (multipart, campo `archivo`) + cabecera `X-Usuario-Id` | 201, 400, 401, 413, 415 |
| GET    | `/media/{archivo}` (acepta cabecera `Range`)      | 200, 206, 400, 404        |

- Tipos aceptados: `image/jpeg`, `image/png`, `image/webp` (hasta **10 MB**) y `video/mp4` (hasta **100 MB**). El tipo sale del `Content-Type` de la parte `archivo`. Otro tipo → **415**; más grande → **413**; sin archivo o vacío → **400**; sin la cabecera → **401** (no se consulta ms-usuarios).
- Respuesta 201: `{"url":"/media/0f8c…e1.mp4","tipo":"VIDEO"}` (`tipo` es `IMAGEN` o `VIDEO`). El archivo se guarda con un nombre UUID, nunca con el original.
- La `url` es un camino relativo: es lo que se guarda en la base (receta o curso) y la app le antepone el host del servicio (`http://10.0.2.2:8082` en el emulador).
- `GET /media/{archivo}` entrega el archivo con su `Content-Type` y, si la petición trae `Range: bytes=…`, responde **206** con solo ese trozo (así avanza ExoPlayer en el video). Archivo inexistente → **404**; un nombre con `..`, `/` o `\` → **400** o **404**.
- Carpeta: `app.media.dir` (variable de entorno `MEDIA_DIR`, por defecto `./uploads` dentro de la carpeta del servicio). `uploads/` está en el `.gitignore`.

### Formato de error (los tres servicios)

```json
{"status":404,"mensaje":"Receta con id 9 no encontrada","errores":null}
{"status":400,"mensaje":"Error de validación","errores":{"titulo":"El título es obligatorio"}}
```

`errores` solo trae datos en los 400 de validación. En los demás casos viene `null`.

## Ejemplos con curl

```bash
# Usuarios
curl http://localhost:8081/api/usuarios
curl http://localhost:8081/api/usuarios/1
curl "http://localhost:8081/api/usuarios/segmento?tipoNegocio=Pasteler%C3%ADa"
curl -X POST http://localhost:8081/api/usuarios/login -H "Content-Type: application/json" \
     -d '{"correo":"demo@mastermartini.cl","clave":"Martini123"}'
curl -X POST http://localhost:8081/api/usuarios -H "Content-Type: application/json" \
     -d '{"nombre":"Juan Rojas","correo":"juan@correo.cl","clave":"Clave123","tipoNegocio":"Restaurante","tamanoNegocio":"Grande"}'
# (cambiar 4 por el id que devolvió el POST)
curl -X PUT http://localhost:8081/api/usuarios/4 -H "Content-Type: application/json" \
     -d '{"nombre":"Juan Rojas","correo":"juan@correo.cl","clave":"","tipoNegocio":"Restaurante","tamanoNegocio":"Mediana"}'
curl -X DELETE http://localhost:8081/api/usuarios/4
# Roles: login del admin (devuelve "rol":"ADMIN" y su id) y cambio de rol de Pedro Soto (id 2) a CHEF
curl -X POST http://localhost:8081/api/usuarios/login -H "Content-Type: application/json" \
     -d '{"correo":"admin@mastermartini.cl","clave":"Admin2026"}'
# (cambiar 4 por el id del admin que devolvió el login)
curl -X PUT http://localhost:8081/api/usuarios/2/rol -H "X-Usuario-Id: 4" -H "Content-Type: application/json" \
     -d '{"rol":"CHEF"}'
# Recuperar contraseña: pedir el código (aparece en la consola de ms-usuarios) y restablecer con él.
# Ojo: después la cuenta demo entra con NuevaMartini1; repetir el flujo con "nuevaClave":"Martini123" para volver.
curl -X POST http://localhost:8081/api/usuarios/recuperar -H "Content-Type: application/json" \
     -d '{"correo":"demo@mastermartini.cl"}'
curl -X POST http://localhost:8081/api/usuarios/restablecer -H "Content-Type: application/json" \
     -d '{"correo":"demo@mastermartini.cl","codigo":"619712","nuevaClave":"NuevaMartini1"}'

# Recetas
curl http://localhost:8082/api/recetas
curl "http://localhost:8082/api/recetas?categoria=Gelato"
curl http://localhost:8082/api/recetas/1
# Escrituras: necesitan ms-usuarios encendido y la cabecera X-Usuario-Id (3 = demo, CLIENTE; 1 = Ana, CHEF; 4 = admin)
curl -X POST http://localhost:8082/api/recetas -H "X-Usuario-Id: 3" -H "Content-Type: application/json" \
     -d '{"titulo":"Brownie","categoria":"Pasteleria","porciones":12,"tiempoMinutos":45,"dificultad":"Facil","ingredientes":"Chocolate\nHuevos","pasos":"Mezclar\nHornear","productos":["ariba-choc"],"imagen":"receta_pasteleria"}'
# (cambiar 110 por el id que devolvió el POST; en una base nueva la primera receta creada es la 110; es de demo)
curl -X PUT http://localhost:8082/api/recetas/110 -H "X-Usuario-Id: 3" -H "Content-Type: application/json" \
     -d '{"titulo":"Brownie v2","categoria":"Pasteleria","porciones":10,"tiempoMinutos":40,"ingredientes":"Chocolate\nHuevos","pasos":"Mezclar\nHornear"}'
curl -X DELETE http://localhost:8082/api/recetas/1                          # 401: sin cabecera
curl -X DELETE http://localhost:8082/api/recetas/1 -H "X-Usuario-Id: 3"     # 403: demo no es autor de la receta 1
curl -X DELETE http://localhost:8082/api/recetas/110 -H "X-Usuario-Id: 4"   # 204: el admin borra cualquiera

# Fotos y videos (igual en ms-cursos, puerto 8083). Devuelve {"url":"/media/<uuid>.mp4","tipo":"VIDEO"}
curl -F archivo=@video.mp4 -H "X-Usuario-Id: 3" http://localhost:8082/api/media
curl -F "archivo=@foto.jpg;type=image/jpeg" -H "X-Usuario-Id: 3" http://localhost:8082/api/media
# abrir la url devuelta en el navegador, o pedir un trozo (206):
curl -H "Range: bytes=0-99" -o /dev/null -D - http://localhost:8082/media/<uuid>.mp4

# Cursos
curl http://localhost:8083/api/cursos
curl http://localhost:8083/api/cursos/4
curl -X DELETE http://localhost:8083/api/cursos/7 -H "X-Usuario-Id: 1"      # 403: curso semilla, solo un ADMIN
curl -X POST http://localhost:8083/api/cursos -H "X-Usuario-Id: 1" -H "Content-Type: application/json" \
  -d '{"moduloNumero":8,"titulo":"Galletas decoradas","especialidades":["GALLETAS"],"nivel":"Básico","resumen":"Glaseado real","precio":4990,"lecciones":[{"numero":1,"titulo":"Masa sablée"}]}'
curl -X POST http://localhost:8083/api/cursos/4/inscripciones -H "Content-Type: application/json" -d '{"usuarioId":3}'
curl "http://localhost:8083/api/inscripciones?usuarioId=3"
# (cambiar 1 por el id de la inscripción; completar 401 a 404 habilita el quiz)
curl -X PUT http://localhost:8083/api/inscripciones/1/lecciones/401
# quiz del curso 4: estas respuestas aprueban con 100% y terminan el curso
curl -X POST http://localhost:8083/api/inscripciones/1/quiz -H "Content-Type: application/json" -d '{"respuestas":[0,3,2,1,0],"usuarioNombre":"Valentina Soto"}'
# certificados del usuario y verificación pública (cambiar el código por el que devolvió el quiz)
curl "http://localhost:8083/api/certificados?usuarioId=3"
curl http://localhost:8083/api/certificados/MM-NMK8-V3AY
```

> En Windows, los textos con tildes en `curl` pueden llegar mal codificados. Para probar con tildes conviene usar Postman.

## Postman

Importa `MasterMartini.postman_collection.json`. Trae todos los endpoints de los tres servicios, incluidos los casos de error (400, 401, 403, 404, 409 y 415). Las URLs base están en las variables `baseUsuarios`, `baseRecetas` y `baseCursos`. Para las peticiones de cambio de rol, ejecutar primero **Login admin** y **Login chef**: guardan su id en las variables `adminId` y `chefId`. Las escrituras de ms-recetas usan además `clienteId` (lo guarda **Login demo**) y `recetaId` (lo guarda **Crear receta como cliente**); ejecutarlas en orden, con ms-usuarios encendido. Las escrituras de ms-cursos usan `chefId`, `clienteId` y `adminId`, y `cursoId` (lo guarda **Crear curso como chef**). Para **Subir foto o video**, elegir un archivo en la pestaña *Body → form-data* (campo `archivo`); la respuesta guarda su camino en `mediaRecetas` o `mediaCursos`, que usan las descargas siguientes. Para **Restablecer clave**, ejecutar antes **Recuperar clave**, copiar el código de la consola de ms-usuarios en la variable `codigoRecuperacion` y luego enviar la petición.
