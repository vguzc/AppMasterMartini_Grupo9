package com.example.appmastermartini_grupo9.model

/** Orientación que se pide a la pantalla al ver un video en pantalla completa. */
enum class OrientacionVideo { HORIZONTAL, VERTICAL }

/**
 * Cálculos puros del reproductor (sin Android): qué proporción tiene el video,
 * qué alto debe tener su contenedor y hacia dónde girar en pantalla completa.
 *
 * El ancho y el alto son los que informa el reproductor (`VideoSize`); si el video
 * trae una rotación sin aplicar de 90° o 270° (videos grabados con el celular en
 * vertical), el ancho y el alto se intercambian.
 */
object ProporcionVideo {

    /** Proporción (ancho / alto) que se usa mientras no se conoce el tamaño del video. */
    const val PROPORCION_POR_DEFECTO = 16f / 9f

    /** Proporción ancho / alto que se ve en pantalla, o [PROPORCION_POR_DEFECTO] si el tamaño no es válido. */
    fun proporcion(
        anchoVideo: Int,
        altoVideo: Int,
        rotacionSinAplicar: Int = 0,
        proporcionPixel: Float = 1f
    ): Float {
        if (anchoVideo <= 0 || altoVideo <= 0) return PROPORCION_POR_DEFECTO
        val pixel = if (proporcionPixel > 0f) proporcionPixel else 1f
        val proporcion = anchoVideo * pixel / altoVideo
        val girado = rotacionSinAplicar % 180 != 0
        return if (girado) 1f / proporcion else proporcion
    }

    /**
     * Alto del contenedor para mostrar el video completo a lo ancho de [anchoDisponible],
     * sin pasar de [altoMaximo] (un video vertical no ocupa toda la pantalla; el
     * reproductor rellena con negro a los lados).
     */
    fun altoContenedor(anchoDisponible: Float, proporcion: Float, altoMaximo: Float): Float {
        if (anchoDisponible <= 0f) return 0f
        val valida = if (proporcion > 0f) proporcion else PROPORCION_POR_DEFECTO
        val alto = anchoDisponible / valida
        return if (altoMaximo > 0f) minOf(alto, altoMaximo) else alto
    }

    /** Horizontal si el video es más ancho que alto; vertical si es más alto o cuadrado. */
    fun orientacionPantallaCompleta(proporcion: Float): OrientacionVideo =
        if (proporcion > 1f) OrientacionVideo.HORIZONTAL else OrientacionVideo.VERTICAL
}
