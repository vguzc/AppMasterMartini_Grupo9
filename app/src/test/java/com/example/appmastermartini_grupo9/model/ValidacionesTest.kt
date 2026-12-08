package com.example.appmastermartini_grupo9.model

import com.example.appmastermartini_grupo9.ui.utils.ValidacionesChile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidadorRecetaTest {

    private val valido = BorradorReceta(
        nombre = "Mousse Ariba", descripcion = "Mousse aireada de chocolate", tiempo = "45'",
        porciones = "8", ingredientes = "Ariba", pasos = "Montar"
    )

    @Test
    fun `borrador valido no tiene error`() {
        assertNull(ValidadorReceta.validar(valido))
    }

    @Test
    fun `nombre corto o muy largo es error`() {
        assertEquals("Ingresa un nombre descriptivo para la receta.", ValidadorReceta.validar(valido.copy(nombre = " ab ")))
        assertNotNull(ValidadorReceta.validar(valido.copy(nombre = "x".repeat(121))))
    }

    @Test
    fun `descripcion corta es error`() {
        assertEquals("Agrega una breve descripción de tu receta.", ValidadorReceta.validar(valido.copy(descripcion = "rica")))
    }

    @Test
    fun `tiempo y porciones son opcionales pero si vienen deben ser numeros mayores a cero`() {
        assertNull(ValidadorReceta.validar(valido.copy(tiempo = "", porciones = "")))
        assertNotNull(ValidadorReceta.validar(valido.copy(tiempo = "un rato")))
        assertNotNull(ValidadorReceta.validar(valido.copy(porciones = "0")))
    }

    @Test
    fun `ingredientes y pasos son obligatorios`() {
        assertEquals("Indica al menos un ingrediente.", ValidadorReceta.validar(valido.copy(ingredientes = " \n - ")))
        assertEquals("Describe los pasos de preparación.", ValidadorReceta.validar(valido.copy(pasos = "")))
    }

    @Test
    fun `minutos toma el numero del texto`() {
        assertEquals(40, ValidadorReceta.minutos("40'"))
        assertEquals(15, ValidadorReceta.minutos("15 min"))
        assertNull(ValidadorReceta.minutos("0'"))
    }

    @Test
    fun `aRequest convierte textos, limpia lineas y lleva productos, imagen y video`() {
        val request = valido.copy(ingredientes = " - Ariba \n\n• Decor Up ", porciones = "8", dificultad = "Media")
            .aRequest(listOf("ariba-choc"), "receta_gelato", "/media/abc.mp4")
        assertEquals(8, request.porciones)
        assertEquals(45, request.tiempoMinutos)
        assertEquals("Ariba\nDecor Up", request.ingredientes)
        assertEquals(listOf("ariba-choc"), request.productos)
        assertEquals("receta_gelato", request.imagen)
        assertEquals("/media/abc.mp4", request.video)
        assertEquals("Media", request.dificultad)
    }

    @Test
    fun `aRequest sin tiempo ni porciones manda null`() {
        val request = valido.copy(tiempo = "", porciones = "").aRequest(emptyList(), null, null)
        assertNull(request.tiempoMinutos)
        assertNull(request.porciones)
    }
}

class ValidacionesChileTest {

    @Test
    fun `rut valido con y sin puntos`() {
        assertEquals("12345678-5", ValidacionesChile.normalizarRut("12.345.678-5"))
        assertEquals("12345678-5", ValidacionesChile.normalizarRut("123456785"))
        assertEquals("11111111-1", ValidacionesChile.normalizarRut("11.111.111-1"))
    }

    @Test
    fun `rut con digito verificador K`() {
        assertEquals("10000013-K", ValidacionesChile.normalizarRut("10.000.013-k"))
    }

    @Test
    fun `rut invalido devuelve null`() {
        assertNull(ValidacionesChile.normalizarRut("12.345.678-9"))
        assertNull(ValidacionesChile.normalizarRut("abc"))
        assertNull(ValidacionesChile.normalizarRut("0-0"))
    }

    @Test
    fun `telefono chileno se normaliza a +56`() {
        assertEquals("+56912345678", ValidacionesChile.normalizarTelefono("9 1234 5678"))
        assertEquals("+56912345678", ValidacionesChile.normalizarTelefono("+56 9 1234 5678"))
        assertEquals("+56221234567", ValidacionesChile.normalizarTelefono("221234567"))
    }

    @Test
    fun `telefono invalido devuelve null`() {
        assertNull(ValidacionesChile.normalizarTelefono("12345"))
        assertNull(ValidacionesChile.normalizarTelefono("+1 555 1234"))
        assertNull(ValidacionesChile.normalizarTelefono("telefono"))
    }

    @Test
    fun `correo valido e invalido`() {
        assertTrue(ValidacionesChile.esCorreoValido("ana@pasteleria.cl"))
        assertFalse(ValidacionesChile.esCorreoValido("ana@"))
        assertFalse(ValidacionesChile.esCorreoValido("sin-arroba.cl"))
    }
}
