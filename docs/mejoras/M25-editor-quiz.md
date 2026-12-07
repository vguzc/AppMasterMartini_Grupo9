# M25 — Editor del quiz de un curso

## Contexto
Desde M13 cada curso tiene un quiz (tabla `preguntas`, 4 opciones, corrección en el servidor, aprueba con 60%) y el curso solo termina con el quiz aprobado. Un curso creado en M24 no tiene preguntas, así que **nunca se podría terminar**: hay que decidir y documentar ese caso.

## Qué hacer
1. **ms-cursos:** endpoints para leer (con la respuesta correcta, solo para el autor o ADMIN) y reemplazar las preguntas de un curso, p. ej. `GET/PUT /api/cursos/{id}/preguntas` con `X-Usuario-Id` y los permisos de M17. Validar: al menos 3 preguntas, 4 opciones no vacías, una correcta.
2. Regla para curso sin preguntas: el curso termina al completar todas las lecciones (sin quiz). Ajustar la lógica de término y el certificado; anotar la decisión en `PROGRESO.md`.
3. Cambiar las preguntas de un curso con inscripciones no borra el progreso ni los certificados ya emitidos.
4. **App:** en el formulario de curso de M24, sección "Quiz": agregar, editar, ordenar y quitar preguntas, marcar la correcta. Validador fuera de la UI.

## Criterios de aceptación
- Pruebas backend: guardar preguntas (200), no autor (403), inválidas (400), curso sin preguntas termina al completar lecciones, curso con preguntas sigue exigiendo el quiz.
- Pruebas app: validador y ViewModel del editor.

## Verificación
`./mvnw test` en ms-cursos y `./gradlew testDebugUnitTest` en verde. Prueba manual: crear curso con 3 preguntas, tomarlo como cliente, aprobar y recibir certificado.
