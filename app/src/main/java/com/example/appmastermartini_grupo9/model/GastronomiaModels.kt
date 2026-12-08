package com.example.appmastermartini_grupo9.model

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

data class RecetaOficial(
    val id: Int,
    val titulo: String,
    val subtitulo: String,
    val categoria: String,
    val tiempo: String,
    val nivel: String,
    val porciones: String,
    /** Portada del APK; también se muestra mientras carga [imagenUrl] o si falla. */
    @param:DrawableRes val imagenRes: Int,
    /** URL completa de una foto subida a ms-recetas (`http://…/media/…`). */
    val imagenUrl: String? = null,
    val videoRes: Int = 0,
    val videoUrl: String? = null,
    val autor: String = "Master Martini Oficial",
    val autorId: Long? = null,
    val esOficialMartini: Boolean = true,
    val esPropiaUsuario: Boolean = false,
    val esRecetaDelDia: Boolean = false,
    val haceCuanto: String = "Oficial",
    val ingredientes: List<String>,
    val pasos: List<String>,
    val productosAsociadosIds: List<String>,
    val colorCategoriaBg: Color,
    val colorCategoriaTexto: Color
)

data class ComentarioComunidad(
    val id: Int,
    val autor: String,
    val haceCuanto: String,
    val texto: String,
    val esOficialMartini: Boolean = false,
    val likesCount: Int = 0,
    val parentComentarioId: Int? = null
)

data class PublicacionComunidad(
    val id: Int,
    val tipoPublicacion: String = "Consulta técnica",
    val autor: String,
    val rolAutor: String,
    val esOficialMartini: Boolean = false,
    val esPropiaUsuario: Boolean = false,
    val haceCuanto: String,
    val titulo: String,
    val descripcion: String,
    val productosUtilizados: List<String> = emptyList(),
    @param:DrawableRes val imagenRes: Int = 0,
    val imagenUri: Uri? = null,
    val videoRes: Int = 0,
    val videoUri: Uri? = null,
    val likesBase: Int = 1,
    val repostsBase: Int = 0,
    val recetaOficialId: Int? = null,
    val comentarios: List<ComentarioComunidad> = emptyList()
)

data class LeccionCurso(
    val id: Int,
    val numero: Int,
    val titulo: String,
    val duracionTexto: String,
    val completada: Boolean = false,
    val contenido: String = "",
    @param:androidx.annotation.RawRes val videoRes: Int = 0,
    val videoUri: Uri? = null,
    val modulo: Int = 1,
    /** URL completa de un video subido a ms-cursos (`http://…/media/….mp4`); null si no hay. */
    val videoUrl: String? = null
)

data class ModuloCurso(
    val numero: Int,
    val titulo: String
)

data class PreguntaQuiz(
    val id: Long,
    val numero: Int,
    val enunciado: String,
    val opciones: List<String>
)

enum class EspecialidadCurso(val etiqueta: String) {
    CHOCOLATERIA("Chocolatería"),
    PASTELERIA_VITRINA("Pastelería de vitrina"),
    HELADERIA("Heladería"),
    BOLLERIA("Bollería"),
    MASAS_DE_HOJA("Masas de hoja"),
    GALLETAS("Galletas"),
    EMPANADAS("Empanadas"),
    PRODUCTOS_DE_HORNEO("Productos de horneo")
}

data class CursoGastronomico(
    val id: Int,
    val moduloNumero: Int,
    val especialidades: Set<EspecialidadCurso>,
    val titulo: String,
    val nivel: String,
    val chef: String,
    val duracion: String,
    val leccionesCount: Int,
    val insumoClave: String,
    val resumen: String,
    val descripcionDetallada: String = resumen,
    @param:DrawableRes val imagenRes: Int,
    val esGratuito: Boolean = true,
    val precioTexto: String = "Gratis",
    val precioOriginal: String? = null,
    val rating: Float = 4.9f,
    val reviewsCount: Int = 1240,
    val siglasBadge: String = "MM",
    val colorBadgeHex: Long = 0xFF5C3828L,
    val colorFondoCardHex: Long = 0xFFFFF7F2L,
    val descuentoBadge: String? = null,
    val lecciones: List<LeccionCurso> = emptyList(),
    val modulos: List<ModuloCurso> = emptyList(),
    val preguntas: List<PreguntaQuiz> = emptyList(),
    /** URL completa de una portada subida a ms-cursos; si es null se usa [imagenRes]. */
    val imagenUrl: String? = null,
    /** Id en ms-usuarios de quien lo creó; null = curso de Master Martini. */
    val autorId: Long? = null
)

data class InscripcionCurso(
    val id: Long,
    val cursoId: Int,
    val leccionesCompletadas: Set<Int> = emptySet(),
    val terminada: Boolean = false,
    val fechaTermino: String? = null,
    val quizDisponible: Boolean = false,
    val quizAprobado: Boolean = false,
    val quizPorcentaje: Int? = null
)

data class ResultadoQuiz(
    val correctas: Int,
    val total: Int,
    val porcentaje: Int,
    val aprobado: Boolean,
    val detalle: List<Boolean>,
    val inscripcion: InscripcionCurso,
    val certificado: Certificado? = null
)

data class CarpetaRecetas(
    val id: Int,
    val nombre: String,
    val recetasOficialesIds: List<Int> = emptyList(),
    val postsComunidadIds: List<Int> = emptyList(),
    val esPrivada: Boolean = false,
    val esGrupo: Boolean = false,
    val actualizadoHace: String = "Ahora"
)

data class BorradorReceta(
    val nombre: String = "",
    val descripcion: String = "",
    val categoria: String = "Pastelería",
    val tiempo: String = "35'",
    val ingredientes: String = "",
    val pasos: String = "",
    val productosSeleccionados: Set<String> = setOf("Ariba Chocolate Puro"),
    @param:DrawableRes val imagenRes: Int = 0,
    val imagenUri: Uri? = null,
    val videoRes: Int = 0,
    val videoUri: Uri? = null,
    /** Porciones como texto del formulario (opcional). */
    val porciones: String = "",
    /** Se conserva al editar (el formulario no la muestra). */
    val dificultad: String? = null,
    /** Al editar: id de la receta y los valores `imagen`/`video` que ya tiene en el servidor. */
    val idEdicion: Int? = null,
    val imagenActual: String? = null,
    val videoActual: String? = null
) {
    val esEdicion: Boolean get() = idEdicion != null
}
