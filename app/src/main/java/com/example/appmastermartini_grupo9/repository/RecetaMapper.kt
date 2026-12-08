package com.example.appmastermartini_grupo9.repository

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import androidx.compose.ui.graphics.Color
import com.example.appmastermartini_grupo9.R
import com.example.appmastermartini_grupo9.data.remote.ApiConfig
import com.example.appmastermartini_grupo9.data.remote.dto.RecetaDto
import com.example.appmastermartini_grupo9.model.RecetaOficial

/**
 * `imagen`/`video` de ms-recetas (M22): un nombre de recurso del APK (`receta_cioccolato`,
 * `video_don_saco_roto_1`) o un camino de M20 (`/media/<uuid>.<ext>`), al que se le antepone el host.
 */
object MediaReceta {

    private val imagenes: Map<String, Int> = mapOf(
        "receta_cioccolato" to R.drawable.receta_cioccolato,
        "receta_foodservice" to R.drawable.receta_foodservice,
        "receta_frozen" to R.drawable.receta_frozen,
        "receta_gelato" to R.drawable.receta_gelato,
        "receta_pasteleria" to R.drawable.receta_pasteleria,
        "receta_ricette_hero" to R.drawable.receta_ricette_hero
    )

    private val videos: Map<String, Int> = mapOf(
        "video_don_saco_roto_1" to R.raw.video_don_saco_roto_1,
        "video_don_saco_roto_2" to R.raw.video_don_saco_roto_2
    )

    fun esCaminoMedia(valor: String?): Boolean = valor != null && valor.startsWith("/media/")

    /** URL completa de un camino `/media/…`; null si el valor es un recurso o está vacío. */
    fun url(valor: String?, host: String = ApiConfig.URL_MS_RECETAS): String? =
        if (esCaminoMedia(valor)) host.trimEnd('/') + valor else null

    /** `R.drawable` del nombre; 0 si no es un recurso conocido. */
    @DrawableRes
    fun imagenRes(valor: String?): Int = valor?.let { imagenes[it] } ?: 0

    /** `R.raw` del nombre; 0 si no es un recurso conocido. */
    @RawRes
    fun videoRes(valor: String?): Int = valor?.let { videos[it] } ?: 0

    /** Nombre que se manda al servidor para una portada sugerida del APK; null si no es una. */
    fun nombreImagen(@DrawableRes res: Int): String? =
        imagenes.entries.firstOrNull { it.value == res }?.key

    @DrawableRes
    fun imagenPorCategoria(categoria: String): Int = when (categoria) {
        "Chocolatería" -> R.drawable.receta_cioccolato
        "Bollería" -> R.drawable.receta_frozen
        "Gelato" -> R.drawable.receta_gelato
        "Salados" -> R.drawable.receta_foodservice
        else -> R.drawable.receta_pasteleria
    }
}

const val AUTOR_MARTINI = "Master Martini Oficial"

/**
 * [usuarioId]: id de ms-usuarios de la sesión; la receta es propia si `autorId` coincide.
 */
fun RecetaDto.aRecetaOficial(usuarioId: Long?, host: String = ApiConfig.URL_MS_RECETAS): RecetaOficial {
    val (fondo, texto) = coloresCategoria(categoria)
    val imagenRecurso = MediaReceta.imagenRes(imagen)
    return RecetaOficial(
        id = id.toInt(),
        titulo = titulo,
        subtitulo = descripcion.orEmpty(),
        categoria = categoria,
        tiempo = tiempoMinutos?.let { "$it'" } ?: "—",
        nivel = dificultad?.takeIf { it.isNotBlank() } ?: if (oficial) "Oficial" else "Comunidad",
        porciones = porciones?.let { if (it == 1) "1 porción" else "$it porciones" } ?: "—",
        imagenRes = if (imagenRecurso != 0) imagenRecurso else MediaReceta.imagenPorCategoria(categoria),
        imagenUrl = MediaReceta.url(imagen, host),
        videoRes = MediaReceta.videoRes(video),
        videoUrl = MediaReceta.url(video, host),
        autor = autorNombre?.takeIf { it.isNotBlank() } ?: AUTOR_MARTINI,
        autorId = autorId,
        esOficialMartini = oficial,
        esPropiaUsuario = usuarioId != null && autorId == usuarioId,
        esRecetaDelDia = recetaDelDia,
        haceCuanto = fechaCorta(fechaCreacion) ?: if (oficial) "Oficial" else "",
        ingredientes = lineas(ingredientes),
        pasos = lineas(pasos),
        productosAsociadosIds = productos.orEmpty(),
        colorCategoriaBg = fondo,
        colorCategoriaTexto = texto
    )
}

private fun lineas(texto: String): List<String> =
    texto.lines().map { it.trim() }.filter { it.isNotEmpty() }

/** `2026-12-07T10:15:00` → `07-12-2026`; null si no tiene ese formato. */
fun fechaCorta(fecha: String?): String? {
    val partes = fecha?.take(10)?.split("-") ?: return null
    if (partes.size != 3 || partes.any { p -> p.isEmpty() || !p.all { it.isDigit() } }) return null
    return "${partes[2]}-${partes[1]}-${partes[0]}"
}

fun coloresCategoria(categoria: String): Pair<Color, Color> = when (categoria) {
    "Chocolatería" -> Color(0xFFF3E5DE) to Color(0xFFC37B58)
    "Bollería" -> Color(0xFFD6F0EB) to Color(0xFF258674)
    "Gelato" -> Color(0xFFE1EEF8) to Color(0xFF507FA6)
    else -> Color(0xFFF2ECDC) to Color(0xFF8E793C)
}
