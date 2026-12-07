# M26 — Cierre para la entrega

## Contexto
Última tarea antes de la entrega (fecha en `docs/PROGRESO.md`). Se hace cuando M16–M25 están marcadas, o con lo que alcance si se acaba el tiempo (anotar qué quedó fuera).

## Qué hacer
1. Correr todas las pruebas (app y los tres servicios) y arreglar lo que falle.
2. Prueba completa en emulador o celular con los tres servicios encendidos, con un usuario de cada rol: registro con región/comuna, recetas (ver, publicar con foto y video, editar, borrar según rol), video vertical y horizontal en pantalla completa, crear un curso con quiz, tomarlo y obtener el certificado. Capturas nuevas en `docs/capturas/`.
3. README (raíz y `microservicios/`): módulos actualizados, endpoints nuevos, cabecera `X-Usuario-Id`, carpeta `uploads/`, que ms-recetas y ms-cursos necesitan a ms-usuarios, tabla de pruebas.
4. Colección Postman al día.
5. Generar el APK release firmado nuevo en `apk/` (versión subida en `build.gradle.kts`).
6. **Push final sin `CLAUDE.md` (lo pidió el dueño del repo, 07-12-2026):** `CLAUDE.md` no debe aparecer en GitHub, ni en el último commit ni en el historial. Al 07-12-2026 nunca se ha subido (`origin/master` llega hasta `a9b5164`), pero está en commits locales desde `2d33241`. Antes del push: sacarlo del índice (`git rm --cached CLAUDE.md`, se conserva el archivo local), agregarlo a `.gitignore` y limpiar los commits locales que aún no se han subido para que no lo contengan (por ejemplo con `git filter-repo --path CLAUDE.md --invert-paths --refs origin/master..master`, o rehaciendo esos commits). Reescribir el historial y hacer el push se hace **solo con confirmación** del dueño; después revisar con `git log origin/master --all -- CLAUDE.md` que no aparezca.

## Criterios de aceptación
- Todas las pruebas en verde; recorrido manual hecho y anotado en `PROGRESO.md` con lo que falló o quedó pendiente.
- `CLAUDE.md` no está en GitHub (ni en el historial subido) y sigue existiendo en la copia local.

## Verificación
`./gradlew assembleDebug testDebugUnitTest`, `./mvnw test` en los tres servicios, y el APK release instala y abre.
