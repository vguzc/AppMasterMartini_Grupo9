# M26 — Cierre para la entrega

## Contexto
Última tarea antes de la entrega (fecha en `docs/PROGRESO.md`). Se hace cuando M16–M25 están marcadas, o con lo que alcance si se acaba el tiempo (anotar qué quedó fuera).

## Qué hacer
1. Correr todas las pruebas (app y los tres servicios) y arreglar lo que falle.
2. Prueba completa en emulador o celular con los tres servicios encendidos, con un usuario de cada rol: registro con región/comuna, recetas (ver, publicar con foto y video, editar, borrar según rol), video vertical y horizontal en pantalla completa, crear un curso con quiz, tomarlo y obtener el certificado. Capturas nuevas en `docs/capturas/`.
3. README (raíz y `microservicios/`): módulos actualizados, endpoints nuevos, cabecera `X-Usuario-Id`, carpeta `uploads/`, que ms-recetas y ms-cursos necesitan a ms-usuarios, tabla de pruebas.
4. Colección Postman al día.
5. Generar el APK release firmado nuevo en `apk/` (versión subida en `build.gradle.kts`).

## Criterios de aceptación
- Todas las pruebas en verde; recorrido manual hecho y anotado en `PROGRESO.md` con lo que falló o quedó pendiente.

## Verificación
`./gradlew assembleDebug testDebugUnitTest`, `./mvnw test` en los tres servicios, y el APK release instala y abre.
