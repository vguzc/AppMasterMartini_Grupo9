# M24 — Chefs y admins crean y editan cursos desde la app

## Contexto
Desde M17 ms-cursos deja crear, editar y borrar cursos solo a CHEF/ADMIN (autor o admin). La app no tiene ninguna pantalla para hacerlo, y la portada (`imagen`) y el video de lección (`video`) son nombres de recursos del APK. El quiz queda para M25.

## Qué hacer
1. **ms-cursos:** aceptar en `imagen` y en `lecciones[].video` también una URL de M20 (`/media/…`), con la misma validación que M22. Revisar que `CursoRequest` permita mandar módulos y lecciones con su contenido (texto) en el alta y en la edición; si falta algo, agregarlo con pruebas.
2. **App, entrada:** en Cursos, para CHEF/ADMIN, botón "Crear curso" y sección "Mis cursos" (los de `autorId` = usuario; el admin ve y puede editar todos).
3. **Formulario de curso** (pantalla propia + ViewModel propio): título, resumen, descripción, especialidades, nivel, duración, insumo clave, precio (0 = gratis), portada (galería o cámara, se sube a `/api/media`), módulos y lecciones (título, duración, texto en el formato `# Objetivo / # Insumos / # Paso a paso / # Errores comunes`, video opcional subido a `/api/media`). Validaciones fuera de la UI (como `ValidadorAuth`).
4. Editar con el mismo formulario precargado; eliminar con confirmación (mostrar el 409 si tiene inscripciones).
5. `CursoMapper`: portada y video desde recurso o desde URL `/media` (hoy es un `when` con nombres fijos). Los videos de lección se ven con `MartiniVideoPlayer`.

## Criterios de aceptación
- Pruebas: validador del formulario, ViewModel (crear con subida de portada, editar, eliminar, 403, 409), mapper con URL, backend acepta `/media` y rechaza valores inválidos.
- Un curso creado desde la app aparece en el catálogo para todos y se puede tomar (inscribirse y completar lecciones).

## Verificación
`./gradlew assembleDebug testDebugUnitTest` y `cd microservicios/ms-cursos && ./mvnw test` en verde. Prueba manual: como chef crear un curso con portada y una lección con video, verlo como cliente y completar la lección; el chef no puede editar un curso semilla y el admin sí.
