package com.example.appmastermartini_grupo9.data.remote.dto



data class RecetaDto(
    val id: Long,
    val titulo: String,
    val descripcion: String? = null,
    val categoria: String,
    val porciones: Int? = null,
    val tiempoMinutos: Int? = null,
    val dificultad: String? = null,
    val ingredientes: String,
    val pasos: String,
    /** Ids del catálogo de la app (ej. "ariba-choc"). */
    val productos: List<String>? = emptyList(),
    /** Nombre de un recurso del APK o camino `/media/…` de ms-recetas; null = sin archivo. */
    val imagen: String? = null,
    val video: String? = null,
    val autorNombre: String? = null,
    val autorId: Long? = null,
    val oficial: Boolean = false,
    val recetaDelDia: Boolean = false,
    val fechaCreacion: String? = null,
    val fechaActualizacion: String? = null
)

data class RecetaRequest(
    val titulo: String,
    val descripcion: String,
    val categoria: String,
    val porciones: Int?,
    val tiempoMinutos: Int?,
    val dificultad: String?,
    val ingredientes: String,
    val pasos: String,
    val productos: List<String> = emptyList(),
    val imagen: String? = null,
    val video: String? = null
)

/** Respuesta de `POST /api/media`: camino relativo (`/media/<uuid>.<ext>`) y `IMAGEN` o `VIDEO`. */
data class MediaDto(
    val url: String,
    val tipo: String? = null
)


data class UsuarioDto(
    val id: Long,
    val nombre: String,
    val handle: String? = null,
    val correo: String,
    val telefono: String? = null,
    val rut: String? = null,
    val tipoNegocio: String? = null,
    val tamanoNegocio: String? = null,
    val intereses: String? = null,
    val fechaRegistro: String? = null,
    val rol: String? = null,
    val region: String? = null,
    val comuna: String? = null,
    val direccion: String? = null
)

data class UsuarioRequest(
    val nombre: String,
    val handle: String? = null,
    val correo: String,
    val clave: String? = null,
    val telefono: String? = null,
    val rut: String? = null,
    val tipoNegocio: String? = null,
    val tamanoNegocio: String? = null,
    val intereses: String? = null,
    val region: String? = null,
    val comuna: String? = null,
    val direccion: String? = null
)

data class CambioRolRequest(
    val rol: String
)

data class LoginRequest(
    val correo: String,
    val clave: String
)

data class RecuperarClaveRequest(
    val correo: String
)

data class RestablecerClaveRequest(
    val correo: String,
    val codigo: String,
    val nuevaClave: String
)

data class MensajeDto(
    val mensaje: String? = null
)

data class ErrorResponse(
    val status: Int? = null,
    val mensaje: String? = null,
    val errores: Map<String, String>? = null
)


data class CursoDto(
    val id: Long,
    val moduloNumero: Int,
    val titulo: String,
    val especialidades: List<String> = emptyList(),
    val nivel: String,
    val chef: String,
    val duracion: String? = null,
    val insumoClave: String? = null,
    val resumen: String,
    val descripcionDetallada: String? = null,
    val imagen: String? = null,
    val precio: Int = 0,
    val precioOriginal: Int? = null,
    val esGratuito: Boolean = true,
    val rating: Double? = null,
    val reviewsCount: Int? = null,
    val siglasBadge: String? = null,
    val colorBadge: String? = null,
    val colorFondoCard: String? = null,
    val descuentoBadge: String? = null,
    /** null = curso de Master Martini (solo ADMIN lo edita, M17). */
    val autorId: Long? = null,
    val leccionesCount: Int = 0,
    val lecciones: List<LeccionDto> = emptyList(),
    val modulos: List<ModuloDto> = emptyList(),
    val preguntas: List<PreguntaDto> = emptyList()
)

data class ModuloDto(
    val numero: Int,
    val titulo: String
)

/**
 * Cuerpo de `POST`/`PUT /api/cursos` (M24). [imagen] y [LeccionRequest.video] son el nombre de un
 * recurso del APK o el camino `/media/…` que devolvió `POST /api/media`; null = sin archivo.
 * [chef] va null: el servidor usa el nombre del autor al crear y conserva el actual al editar.
 */
data class CursoRequest(
    val moduloNumero: Int,
    val titulo: String,
    val especialidades: List<String>,
    val nivel: String,
    val chef: String? = null,
    val duracion: String? = null,
    val insumoClave: String? = null,
    val resumen: String,
    val descripcionDetallada: String? = null,
    val imagen: String? = null,
    val precio: Int,
    val precioOriginal: Int? = null,
    val rating: Double? = null,
    val reviewsCount: Int? = null,
    val siglasBadge: String? = null,
    val colorBadge: String? = null,
    val colorFondoCard: String? = null,
    val descuentoBadge: String? = null,
    val modulos: List<ModuloDto>,
    val lecciones: List<LeccionRequest>
)

data class LeccionRequest(
    val numero: Int,
    val titulo: String,
    val duracionTexto: String? = null,
    val contenido: String? = null,
    val modulo: Int,
    val video: String? = null
)

data class PreguntaDto(
    val id: Long,
    val numero: Int,
    val enunciado: String,
    val opciones: List<String> = emptyList()
)

/** Pregunta con su respuesta correcta (M25): solo la reciben el autor del curso o un ADMIN. */
data class PreguntaEditorDto(
    val id: Long? = null,
    val numero: Int,
    val enunciado: String,
    val opciones: List<String> = emptyList(),
    val respuestaCorrecta: Int
)

/** Una pregunta de `PUT /api/cursos/{id}/preguntas`: 4 opciones y el índice (0–3) de la correcta. */
data class PreguntaRequest(
    val enunciado: String,
    val opciones: List<String>,
    val respuestaCorrecta: Int
)

/** Cuerpo de `PUT /api/cursos/{id}/preguntas` (M25): reemplaza todo el quiz, en este orden (3 a 20 preguntas). */
data class PreguntasRequest(
    val preguntas: List<PreguntaRequest>
)

data class LeccionDto(
    val id: Long,
    val numero: Int,
    val titulo: String,
    val duracionTexto: String? = null,
    val contenido: String? = null,
    val modulo: Int = 1,
    val video: String? = null
)

data class InscripcionRequest(
    val usuarioId: Long
)

data class InscripcionDto(
    val id: Long,
    val usuarioId: Long,
    val cursoId: Long,
    val cursoTitulo: String? = null,
    val fechaInscripcion: String? = null,
    val leccionesCompletadas: List<Long> = emptyList(),
    val totalLecciones: Int = 0,
    val porcentaje: Int = 0,
    val terminada: Boolean = false,
    val fechaTermino: String? = null,
    val quizDisponible: Boolean = false,
    val quizAprobado: Boolean = false,
    val quizPorcentaje: Int? = null
)

data class QuizRequest(
    val respuestas: List<Int>,
    val usuarioNombre: String? = null
)

data class ResultadoQuizDto(
    val correctas: Int,
    val total: Int,
    val porcentaje: Int,
    val aprobado: Boolean,
    val detalle: List<Boolean> = emptyList(),
    val inscripcion: InscripcionDto,
    val certificado: CertificadoDto? = null
)

data class CertificadoDto(
    val codigo: String,
    val usuarioId: Long,
    val usuarioNombre: String,
    val cursoId: Long,
    val cursoTitulo: String,
    val chef: String,
    val horas: Int,
    val fechaEmision: String
)


data class PostresResponse(
    val meals: List<PostreDto>? = null
)

data class PostreDto(
    val idMeal: String,
    val strMeal: String,
    val strMealThumb: String? = null,
    val strArea: String? = null,
    val strCategory: String? = null,
    val strInstructions: String? = null
)
