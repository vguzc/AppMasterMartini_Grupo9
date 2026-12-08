package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.R
import com.example.appmastermartini_grupo9.TestData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecetaMapperTest {

    private val host = "http://10.0.2.2:8082/"

    @Test
    fun `imagen y video con nombre de recurso usan R drawable y R raw`() {
        val receta = TestData.receta(imagen = "receta_gelato", video = "video_don_saco_roto_2").aRecetaOficial(null, host)

        assertEquals(R.drawable.receta_gelato, receta.imagenRes)
        assertNull(receta.imagenUrl)
        assertEquals(R.raw.video_don_saco_roto_2, receta.videoRes)
        assertNull(receta.videoUrl)
    }

    @Test
    fun `camino media se convierte en URL completa con el host de ms-recetas`() {
        val receta = TestData.receta(categoria = "Gelato", imagen = "/media/abc.jpg", video = "/media/def.mp4")
            .aRecetaOficial(null, host)

        assertEquals("http://10.0.2.2:8082/media/abc.jpg", receta.imagenUrl)
        assertEquals("http://10.0.2.2:8082/media/def.mp4", receta.videoUrl)
        assertEquals(0, receta.videoRes)
        // Mientras carga la foto se ve la portada de su categoría.
        assertEquals(R.drawable.receta_gelato, receta.imagenRes)
    }

    @Test
    fun `sin imagen ni video usa la portada de la categoria y no tiene video`() {
        val receta = TestData.receta(categoria = "Chocolatería").aRecetaOficial(null, host)

        assertEquals(R.drawable.receta_cioccolato, receta.imagenRes)
        assertNull(receta.imagenUrl)
        assertEquals(0, receta.videoRes)
        assertNull(receta.videoUrl)
    }

    @Test
    fun `oficial sale del campo oficial`() {
        assertTrue(TestData.receta(oficial = true).aRecetaOficial(null, host).esOficialMartini)
        assertFalse(TestData.receta(oficial = false).aRecetaOficial(null, host).esOficialMartini)
    }

    @Test
    fun `propia solo si autorId es el usuario de la sesion`() {
        val receta = TestData.receta(autorId = 7)

        assertTrue(receta.aRecetaOficial(7, host).esPropiaUsuario)
        assertFalse(receta.aRecetaOficial(8, host).esPropiaUsuario)
        assertFalse(receta.aRecetaOficial(null, host).esPropiaUsuario)
        // Recetas semilla sin autor: nadie las ve como propias.
        assertFalse(TestData.receta(autorId = null).aRecetaOficial(7, host).esPropiaUsuario)
    }

    @Test
    fun `textos, listas, productos y fecha se convierten para la pantalla`() {
        val receta = TestData.receta(id = 105, productos = listOf("ariba-choc", "decor-up")).aRecetaOficial(null, host)

        assertEquals(105, receta.id)
        assertEquals("90'", receta.tiempo)
        assertEquals("20 porciones", receta.porciones)
        assertEquals("Avanzada", receta.nivel)
        assertEquals(listOf("500 g Ariba 72%", "200 ml Decor Up"), receta.ingredientes)
        assertEquals(listOf("Temperar", "Modelar"), receta.pasos)
        assertEquals(listOf("ariba-choc", "decor-up"), receta.productosAsociadosIds)
        assertEquals("Chef Demo", receta.autor)
        assertEquals("07-12-2026", receta.haceCuanto)
    }

    @Test
    fun `datos opcionales ausentes no rompen el mapeo`() {
        val receta = TestData.receta().copy(
            porciones = null, tiempoMinutos = null, dificultad = null, productos = null,
            autorNombre = null, fechaCreacion = null, recetaDelDia = true
        ).aRecetaOficial(null, host)

        assertEquals("—", receta.porciones)
        assertEquals("—", receta.tiempo)
        assertEquals("Comunidad", receta.nivel)
        assertTrue(receta.productosAsociadosIds.isEmpty())
        assertEquals(AUTOR_MARTINI, receta.autor)
        assertTrue(receta.esRecetaDelDia)
    }

    @Test
    fun `nombreImagen devuelve el nombre de una portada del APK`() {
        assertEquals("receta_frozen", MediaReceta.nombreImagen(R.drawable.receta_frozen))
        assertNull(MediaReceta.nombreImagen(0))
    }
}
