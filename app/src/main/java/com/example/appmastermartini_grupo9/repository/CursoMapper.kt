package com.example.appmastermartini_grupo9.repository

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import com.example.appmastermartini_grupo9.R
import com.example.appmastermartini_grupo9.data.remote.ApiConfig
import com.example.appmastermartini_grupo9.data.remote.dto.CertificadoDto
import com.example.appmastermartini_grupo9.data.remote.dto.CursoDto
import com.example.appmastermartini_grupo9.data.remote.dto.InscripcionDto
import com.example.appmastermartini_grupo9.data.remote.dto.LeccionDto
import com.example.appmastermartini_grupo9.data.remote.dto.ResultadoQuizDto
import com.example.appmastermartini_grupo9.model.BorradorCurso
import com.example.appmastermartini_grupo9.model.BorradorLeccion
import com.example.appmastermartini_grupo9.model.BorradorModulo
import com.example.appmastermartini_grupo9.model.Certificado
import com.example.appmastermartini_grupo9.model.CursoGastronomico
import com.example.appmastermartini_grupo9.model.EspecialidadCurso
import com.example.appmastermartini_grupo9.model.InscripcionCurso
import com.example.appmastermartini_grupo9.model.LeccionCurso
import com.example.appmastermartini_grupo9.model.ModuloCurso
import com.example.appmastermartini_grupo9.model.PreguntaQuiz
import com.example.appmastermartini_grupo9.model.ResultadoQuiz
import java.util.Locale


fun CursoDto.aCurso(): CursoGastronomico {
    // Por módulo y luego por número: así "Siguiente lección" sigue el orden en que se muestran.
    val leccionesApp = lecciones.sortedWith(compareBy({ it.modulo }, { it.numero })).map { it.aLeccion() }
    return CursoGastronomico(
        id = id.toInt(),
        moduloNumero = moduloNumero,
        especialidades = especialidades.mapNotNull { nombre ->
            EspecialidadCurso.entries.firstOrNull { it.name == nombre }
        }.toSet(),
        titulo = titulo,
        nivel = nivel,
        chef = chef,
        duracion = duracion.orEmpty(),
        leccionesCount = leccionesApp.size,
        insumoClave = insumoClave.orEmpty(),
        resumen = resumen,
        descripcionDetallada = descripcionDetallada ?: resumen,
        imagenRes = MediaCurso.imagenRes(imagen),
        imagenUrl = MediaCurso.url(imagen),
        autorId = autorId,
        esGratuito = precio == 0,
        precioTexto = textoPrecio(precio),
        precioOriginal = precioOriginal?.let { textoPrecio(it) },
        rating = rating?.toFloat() ?: 0f,
        reviewsCount = reviewsCount ?: 0,
        siglasBadge = siglasBadge ?: "MM",
        colorBadgeHex = colorArgb(colorBadge, 0xFF5C3828L),
        colorFondoCardHex = colorArgb(colorFondoCard, 0xFFFFF7F2L),
        descuentoBadge = descuentoBadge,
        lecciones = leccionesApp,
        modulos = modulos.sortedBy { it.numero }.map { ModuloCurso(it.numero, it.titulo) },
        preguntas = preguntas.sortedBy { it.numero }.map { PreguntaQuiz(it.id, it.numero, it.enunciado, it.opciones) }
    )
}

fun LeccionDto.aLeccion(): LeccionCurso = LeccionCurso(
    id = id.toInt(),
    numero = numero,
    titulo = titulo,
    duracionTexto = duracionTexto.orEmpty(),
    contenido = contenido.orEmpty(),
    videoRes = MediaCurso.videoRes(video),
    modulo = modulo,
    videoUrl = MediaCurso.url(video)
)

fun InscripcionDto.aInscripcion(): InscripcionCurso = InscripcionCurso(
    id = id,
    cursoId = cursoId.toInt(),
    leccionesCompletadas = leccionesCompletadas.map { it.toInt() }.toSet(),
    terminada = terminada,
    fechaTermino = fechaTermino,
    quizDisponible = quizDisponible,
    quizAprobado = quizAprobado,
    quizPorcentaje = quizPorcentaje
)

fun ResultadoQuizDto.aResultado(): ResultadoQuiz = ResultadoQuiz(
    correctas = correctas,
    total = total,
    porcentaje = porcentaje,
    aprobado = aprobado,
    detalle = detalle,
    inscripcion = inscripcion.aInscripcion(),
    certificado = certificado?.aCertificado()
)

fun CertificadoDto.aCertificado(): Certificado = Certificado(
    codigo = codigo,
    usuarioId = usuarioId,
    usuarioNombre = usuarioNombre,
    cursoId = cursoId.toInt(),
    cursoTitulo = cursoTitulo,
    chef = chef,
    horas = horas,
    fechaEmision = fechaEmision
)

fun textoPrecio(pesos: Int): String =
    if (pesos == 0) "Gratis" else "$" + String.format(Locale.US, "%,d", pesos).replace(',', '.') + " CLP"

fun colorArgb(hex: String?, porDefecto: Long): Long {
    val limpio = hex?.removePrefix("#") ?: return porDefecto
    if (limpio.length != 6) return porDefecto
    return limpio.toLongOrNull(16)?.let { 0xFF000000L or it } ?: porDefecto
}

/**
 * Portada y video de un curso (M24): el valor del servidor es el nombre de un recurso del APK
 * (cursos semilla) o el camino `/media/…` de un archivo subido a ms-cursos (M20).
 */
object MediaCurso {

    private val imagenes: Map<String, Int> = mapOf(
        "curso_bombones_finitos" to R.drawable.curso_bombones_finitos,
        "curso_chocolateria_nueva" to R.drawable.curso_chocolateria_nueva,
        "curso_croissants_maxime" to R.drawable.curso_croissants_maxime,
        "curso_gelato_orasi" to R.drawable.curso_gelato_orasi,
        "curso_glaseado_mirall" to R.drawable.curso_glaseado_mirall,
        "curso_mousse_bravocrem" to R.drawable.curso_mousse_bravocrem,
        "receta_gelato" to R.drawable.receta_gelato,
        "receta_ricette_hero" to R.drawable.receta_ricette_hero
    )

    private val videos: Map<String, Int> = mapOf(
        "video_don_saco_roto_1" to R.raw.video_don_saco_roto_1,
        "video_don_saco_roto_2" to R.raw.video_don_saco_roto_2
    )

    /** Portada mientras carga una URL, si falla o si el nombre no es conocido. */
    @DrawableRes
    val PORTADA_POR_DEFECTO: Int = R.drawable.receta_pasteleria

    /** URL completa de un camino `/media/…` de ms-cursos; null si es un recurso o no hay valor. */
    fun url(valor: String?, host: String = ApiConfig.URL_MS_CURSOS): String? =
        MediaReceta.url(valor, host)

    /** `R.drawable` de la portada; la de por defecto si no es un recurso conocido (también con URL). */
    @DrawableRes
    fun imagenRes(valor: String?): Int = valor?.let { imagenes[it] } ?: PORTADA_POR_DEFECTO

    /** `R.raw` del video; 0 si no es un recurso conocido. */
    @RawRes
    fun videoRes(valor: String?): Int = valor?.let { videos[it] } ?: 0
}

/** Formulario de edición con los datos del curso; [nuevaClave] da las claves locales de módulos y lecciones. */
fun CursoDto.aBorrador(nuevaClave: () -> Long): BorradorCurso {
    val numerosModulo = modulos.map { it.numero }.toSet()
    val porModulo = lecciones.sortedBy { it.numero }.groupBy { if (it.modulo in numerosModulo) it.modulo else null }
    val modulosBorrador = modulos.sortedBy { it.numero }.map { m ->
        BorradorModulo(nuevaClave(), m.titulo, porModulo[m.numero].orEmpty().map { it.aBorrador(nuevaClave()) })
    }.toMutableList()
    // Lecciones de un módulo que no existe (no debería pasar): quedan en un módulo propio para no perderlas.
    porModulo[null]?.let { sueltas ->
        modulosBorrador += BorradorModulo(nuevaClave(), "Otras lecciones", sueltas.map { it.aBorrador(nuevaClave()) })
    }
    return BorradorCurso(
        titulo = titulo,
        resumen = resumen,
        descripcion = descripcionDetallada.orEmpty(),
        especialidades = especialidades.mapNotNull { n -> EspecialidadCurso.entries.firstOrNull { it.name == n } }.toSet(),
        nivel = nivel,
        duracion = duracion.orEmpty(),
        insumoClave = insumoClave.orEmpty(),
        precio = precio.toString(),
        portadaActual = imagen,
        modulos = modulosBorrador,
        idEdicion = id.toInt()
    )
}

private fun LeccionDto.aBorrador(clave: Long) = BorradorLeccion(
    clave = clave,
    numero = numero,
    titulo = titulo,
    duracion = duracionTexto.orEmpty(),
    contenido = contenido.orEmpty(),
    videoActual = video
)
