package com.example.appmastermartini_grupo9.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ProporcionVideoTest {

    private val delta = 0.001f

    @Test
    fun `video horizontal tiene proporcion 16 a 9`() {
        assertEquals(16f / 9f, ProporcionVideo.proporcion(1920, 1080), delta)
    }

    @Test
    fun `video vertical tiene proporcion 9 a 16`() {
        assertEquals(9f / 16f, ProporcionVideo.proporcion(1080, 1920), delta)
    }

    @Test
    fun `rotacion sin aplicar de 90 o 270 intercambia ancho y alto`() {
        assertEquals(9f / 16f, ProporcionVideo.proporcion(1920, 1080, rotacionSinAplicar = 90), delta)
        assertEquals(9f / 16f, ProporcionVideo.proporcion(1920, 1080, rotacionSinAplicar = 270), delta)
        assertEquals(16f / 9f, ProporcionVideo.proporcion(1920, 1080, rotacionSinAplicar = 180), delta)
    }

    @Test
    fun `considera la proporcion del pixel`() {
        assertEquals(2f, ProporcionVideo.proporcion(1000, 1000, proporcionPixel = 2f), delta)
    }

    @Test
    fun `tamano desconocido usa la proporcion por defecto`() {
        assertEquals(ProporcionVideo.PROPORCION_POR_DEFECTO, ProporcionVideo.proporcion(0, 0), delta)
        assertEquals(ProporcionVideo.PROPORCION_POR_DEFECTO, ProporcionVideo.proporcion(1920, -1), delta)
    }

    @Test
    fun `video horizontal ocupa el ancho con su alto proporcional`() {
        val alto = ProporcionVideo.altoContenedor(anchoDisponible = 400f, proporcion = 16f / 9f, altoMaximo = 600f)
        assertEquals(225f, alto, delta)
    }

    @Test
    fun `video vertical no pasa del alto maximo`() {
        val alto = ProporcionVideo.altoContenedor(anchoDisponible = 400f, proporcion = 9f / 16f, altoMaximo = 500f)
        assertEquals(500f, alto, delta)
    }

    @Test
    fun `video vertical bajo el alto maximo usa su alto real`() {
        val alto = ProporcionVideo.altoContenedor(anchoDisponible = 270f, proporcion = 9f / 16f, altoMaximo = 900f)
        assertEquals(480f, alto, delta)
    }

    @Test
    fun `sin alto maximo usa el alto proporcional`() {
        val alto = ProporcionVideo.altoContenedor(anchoDisponible = 360f, proporcion = 9f / 16f, altoMaximo = 0f)
        assertEquals(640f, alto, delta)
    }

    @Test
    fun `proporcion invalida usa la por defecto y ancho cero da alto cero`() {
        assertEquals(225f, ProporcionVideo.altoContenedor(400f, 0f, 1000f), delta)
        assertEquals(0f, ProporcionVideo.altoContenedor(0f, 16f / 9f, 1000f), delta)
    }

    @Test
    fun `orientacion en pantalla completa sigue al video`() {
        assertEquals(OrientacionVideo.HORIZONTAL, ProporcionVideo.orientacionPantallaCompleta(16f / 9f))
        assertEquals(OrientacionVideo.VERTICAL, ProporcionVideo.orientacionPantallaCompleta(9f / 16f))
        assertEquals(OrientacionVideo.VERTICAL, ProporcionVideo.orientacionPantallaCompleta(1f))
    }
}
