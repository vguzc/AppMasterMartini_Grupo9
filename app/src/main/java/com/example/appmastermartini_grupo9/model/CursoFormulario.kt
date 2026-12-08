package com.example.appmastermartini_grupo9.model

import android.net.Uri
import com.example.appmastermartini_grupo9.data.remote.dto.CursoDto
import com.example.appmastermartini_grupo9.data.remote.dto.CursoRequest
import com.example.appmastermartini_grupo9.data.remote.dto.LeccionRequest
import com.example.appmastermartini_grupo9.data.remote.dto.ModuloDto

/** Texto inicial de una lección nueva: los títulos del formato que lee `bloquesLeccion` (M13). */
const val PLANTILLA_CONTENIDO_LECCION = "# Objetivo\n\n\n# Insumos\n- \n\n# Paso a paso\n1. \n\n# Errores comunes\n- "

val NIVELES_CURSO = listOf("Básico", "Intermedio", "Avanzado")

/** Orden de los cursos creados desde la app: después de los 7 de la semilla. */
const val MODULO_NUMERO_CURSO_NUEVO = 100

data class BorradorLeccion(
    /** Identificador local (para la lista en pantalla), no es el id del servidor. */
    val clave: Long,
    /** Número de la lección en ms-cursos; null = lección nueva. Al editar se conserva (el servidor empareja por número). */
    val numero: Int? = null,
    val titulo: String = "",
    val duracion: String = "",
    val contenido: String = PLANTILLA_CONTENIDO_LECCION,
    /** Video nuevo elegido en el teléfono (se sube al guardar). */
    val videoUri: Uri? = null,
    /** Valor guardado en el servidor (recurso del APK o `/media/…`); se conserva si no se elige otro. */
    val videoActual: String? = null
) {
    val tieneVideo: Boolean get() = videoUri != null || videoActual != null
}

data class BorradorModulo(
    val clave: Long,
    val titulo: String = "",
    val lecciones: List<BorradorLeccion> = emptyList()
)

/** Estado del formulario "Crear curso" / "Editar curso" (M24). */
data class BorradorCurso(
    val titulo: String = "",
    val resumen: String = "",
    val descripcion: String = "",
    val especialidades: Set<EspecialidadCurso> = emptySet(),
    val nivel: String = "",
    val duracion: String = "",
    val insumoClave: String = "",
    /** Texto del campo; "0" = gratis. */
    val precio: String = "0",
    /** Portada nueva elegida en la galería o con la cámara. */
    val portadaUri: Uri? = null,
    /** Portada guardada en el servidor (recurso o `/media/…`); se conserva si no se elige otra. */
    val portadaActual: String? = null,
    val modulos: List<BorradorModulo> = emptyList(),
    /** Quiz final (M25), en el orden de la pantalla. Vacío = el curso termina al completar las lecciones. */
    val preguntas: List<BorradorPregunta> = emptyList(),
    /** El curso ya tenía preguntas en el servidor al abrirlo (el quiz se puede cambiar, no quitar). */
    val teniaQuiz: Boolean = false,
    /** Id del curso que se edita; null = curso nuevo. */
    val idEdicion: Int? = null
) {
    val esEdicion: Boolean get() = idEdicion != null
    val lecciones: List<BorradorLeccion> get() = modulos.flatMap { it.lecciones }
}

/** Reglas del formulario de cursos: las de ms-cursos (`CursoRequest`) más las propias de la app. */
object ValidadorCurso {

    const val PRECIO_MAXIMO = 10_000_000

    /** Primer error del borrador, o null si se puede guardar. */
    fun validar(b: BorradorCurso): String? {
        val titulo = b.titulo.trim()
        return when {
            titulo.length < 3 -> "Ingresa un título de al menos 3 caracteres."
            titulo.length > 150 -> "El título no puede superar 150 caracteres."
            b.resumen.trim().length < 10 -> "Escribe un resumen del curso (al menos 10 caracteres)."
            b.resumen.trim().length > 500 -> "El resumen no puede superar 500 caracteres."
            b.especialidades.isEmpty() -> "Elige al menos una especialidad."
            b.nivel.isBlank() -> "Elige el nivel del curso."
            b.nivel.trim().length > 40 -> "El nivel no puede superar 40 caracteres."
            b.duracion.trim().length > 20 -> "La duración no puede superar 20 caracteres (ej. 2h 30m)."
            b.insumoClave.trim().length > 100 -> "El insumo clave no puede superar 100 caracteres."
            precio(b.precio) == null -> "Indica el precio en pesos, sin decimales (0 = gratis)."
            b.modulos.isEmpty() -> "Agrega al menos un módulo."
            else -> validarModulos(b.modulos)
        }
    }

    private fun validarModulos(modulos: List<BorradorModulo>): String? {
        modulos.forEachIndexed { i, modulo ->
            val nombre = "módulo ${i + 1}"
            when {
                modulo.titulo.isBlank() -> return "Ponle un título al $nombre."
                modulo.titulo.trim().length > 150 -> return "El título del $nombre no puede superar 150 caracteres."
                modulo.lecciones.isEmpty() -> return "Agrega al menos una lección en el $nombre."
            }
            modulo.lecciones.forEachIndexed { j, leccion ->
                val cual = "la lección ${j + 1} del módulo ${i + 1}"
                when {
                    leccion.titulo.isBlank() -> return "Ponle un título a $cual."
                    leccion.titulo.trim().length > 150 -> return "El título de $cual no puede superar 150 caracteres."
                    leccion.duracion.trim().length > 20 -> return "La duración de $cual no puede superar 20 caracteres."
                    !tieneTexto(leccion.contenido) -> return "Escribe el contenido de $cual (objetivo, insumos, paso a paso…)."
                }
            }
        }
        return null
    }

    /** `"4990"`, `"4.990"`, `"$ 4.990"` → 4990; null si no es un entero entre 0 y [PRECIO_MAXIMO]. */
    fun precio(texto: String): Int? {
        val limpio = texto.trim().removePrefix("$").replace(".", "").replace(" ", "")
        if (limpio.isEmpty() || !limpio.all { it.isDigit() }) return null
        return limpio.toIntOrNull()?.takeIf { it in 0..PRECIO_MAXIMO }
    }

    /** true si hay algo escrito además de los títulos (`# …`) y las viñetas o pasos vacíos de la plantilla. */
    fun tieneTexto(contenido: String): Boolean =
        contenido.lines().map { it.trim() }.any { linea ->
            linea.isNotEmpty() && !linea.startsWith("#") && linea != "-" && !Regex("""^\d+\.$""").matches(linea)
        }

    private val PALABRAS_CORTAS = setOf("con", "del", "las", "los", "para", "por", "una", "sin")

    private val VINETA_O_PASO_VACIO = Regex("""^(-|\d+\.)$""")

    /**
     * Contenido listo para guardar: sin las viñetas o pasos vacíos que deja la plantilla
     * ("-", "1.") ni los títulos de sección que quedaron sin texto debajo.
     */
    fun limpiarContenido(contenido: String): String {
        val lineas = contenido.lines().map { it.trimEnd() }.filterNot { VINETA_O_PASO_VACIO.matches(it.trim()) }
        val resultado = mutableListOf<String>()
        lineas.forEachIndexed { i, linea ->
            val esTitulo = linea.trim().startsWith("#")
            val seccionVacia = esTitulo && lineas.drop(i + 1)
                .takeWhile { !it.trim().startsWith("#") }
                .all { it.isBlank() }
            if (!seccionVacia) resultado += linea
        }
        return resultado.joinToString("\n").replace(Regex("\n{3,}"), "\n\n").trim()
    }

    /** Siglas de la insignia de un curso nuevo: iniciales de las dos primeras palabras importantes ("Bombonería de Autor" → "BA"). */
    fun siglas(titulo: String): String {
        val palabras = titulo.trim().split(Regex("\\s+"))
            .filter { it.length > 2 && it.lowercase() !in PALABRAS_CORTAS }
        val siglas = palabras.take(2).joinToString("") { it.first().uppercase() }
        return siglas.ifEmpty { "MM" }
    }
}

/**
 * Cuerpo de `POST`/`PUT /api/cursos`. [imagen] y [videos] (clave de la lección → valor) ya son
 * nombres de recurso o caminos `/media/…`. Al editar, [base] es el curso tal como está en el servidor:
 * se conservan los datos que el formulario no muestra (orden, valoración, colores, descuento).
 * Los módulos se numeran 1, 2, 3… en el orden de la pantalla; las lecciones existentes conservan su
 * número y las nuevas toman números mayores que todos los que tuvo el curso (no se reutiliza el de una borrada).
 */
fun BorradorCurso.aRequest(imagen: String?, videos: Map<Long, String?>, base: CursoDto? = null): CursoRequest {
    var siguienteNumero = (lecciones.mapNotNull { it.numero } + base?.lecciones.orEmpty().map { it.numero })
        .maxOrNull()?.plus(1) ?: 1
    val leccionesRequest = modulos.flatMapIndexed { i, modulo ->
        modulo.lecciones.map { leccion ->
            LeccionRequest(
                numero = leccion.numero ?: siguienteNumero++,
                titulo = leccion.titulo.trim(),
                duracionTexto = leccion.duracion.trim().ifEmpty { null },
                contenido = ValidadorCurso.limpiarContenido(leccion.contenido),
                modulo = i + 1,
                video = videos[leccion.clave]
            )
        }
    }
    return CursoRequest(
        moduloNumero = base?.moduloNumero ?: MODULO_NUMERO_CURSO_NUEVO,
        titulo = titulo.trim(),
        especialidades = EspecialidadCurso.entries.filter { it in especialidades }.map { it.name },
        nivel = nivel.trim(),
        duracion = duracion.trim().ifEmpty { null },
        insumoClave = insumoClave.trim().ifEmpty { null },
        resumen = resumen.trim(),
        descripcionDetallada = descripcion.trim().ifEmpty { null },
        imagen = imagen,
        precio = ValidadorCurso.precio(precio) ?: 0,
        precioOriginal = base?.precioOriginal,
        rating = base?.rating,
        reviewsCount = base?.reviewsCount,
        siglasBadge = base?.siglasBadge ?: ValidadorCurso.siglas(titulo),
        colorBadge = base?.colorBadge,
        colorFondoCard = base?.colorFondoCard,
        descuentoBadge = base?.descuentoBadge,
        modulos = modulos.mapIndexed { i, m -> ModuloDto(i + 1, m.titulo.trim()) },
        lecciones = leccionesRequest
    )
}
