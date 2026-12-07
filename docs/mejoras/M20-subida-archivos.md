# M20 — Subida de fotos y videos a los microservicios

## Contexto
Ningún servicio acepta archivos: las imágenes y videos de recetas y cursos son recursos dentro del APK (`R.drawable…`, `R.raw…`). Para que un chef o admin publique con foto y video, los archivos deben vivir en el microservicio. Decisión en `docs/PROGRESO.md` → "Archivos multimedia (M20)".

## Qué hacer (en `ms-recetas` y `ms-cursos`, mismo código en ambos)
1. `POST /api/media` (multipart, campo `archivo`), con `X-Usuario-Id` (401 sin ella). Acepta `image/jpeg`, `image/png`, `image/webp` (máx. 10 MB) y `video/mp4` (máx. 100 MB); otro tipo → 415, muy grande → 413. Responde 201 con `{"url": "/media/<uuid>.<ext>", "tipo": "IMAGEN" | "VIDEO"}`.
2. Guarda en una carpeta configurable (`app.media.dir`, por defecto `./uploads`) con nombre UUID (nunca el nombre original).
3. `GET /media/{archivo}` sirve el archivo con su `Content-Type` y **soporta peticiones `Range`** (ExoPlayer las usa para avanzar en el video). Archivo inexistente → 404; rechazar nombres con `..` o `/`.
4. `spring.servlet.multipart.max-file-size` y `max-request-size` acordes; `uploads/` en `.gitignore`.
5. README y Postman: cómo subir un archivo y usar la URL.

## Criterios de aceptación
- Pruebas: subir imagen y video (201 + archivo en disco, en carpeta temporal), tipo no permitido (415), sin cabecera (401), descargar (200 con tipo correcto), `Range` (206), inexistente (404), nombre con `..` (400 o 404).

## Verificación
`./mvnw test` en verde en los dos servicios. `curl -F archivo=@video.mp4 -H "X-Usuario-Id: 3" localhost:8082/api/media` y abrir la URL devuelta en el navegador.
