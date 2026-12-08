-- M25: un curso sin preguntas termina al completar todas sus lecciones (sin quiz).
-- Se aplica a las inscripciones que ya cumplían eso antes de la regla (cursos creados desde la app en M24).
-- El certificado de estas inscripciones se emite al listar (GET /api/certificados?usuarioId=, como en M14).
UPDATE inscripciones
SET fecha_termino = CURRENT_TIMESTAMP
WHERE fecha_termino IS NULL
  AND NOT EXISTS (SELECT 1 FROM preguntas p WHERE p.curso_id = inscripciones.curso_id)
  AND EXISTS (SELECT 1 FROM lecciones l WHERE l.curso_id = inscripciones.curso_id)
  AND NOT EXISTS (
      SELECT 1 FROM lecciones l
      WHERE l.curso_id = inscripciones.curso_id
        AND NOT EXISTS (
            SELECT 1 FROM inscripcion_lecciones il
            WHERE il.inscripcion_id = inscripciones.id AND il.leccion_id = l.id));
