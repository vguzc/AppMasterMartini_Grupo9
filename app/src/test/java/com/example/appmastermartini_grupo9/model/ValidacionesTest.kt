package com.example.appmastermartini_grupo9.model

import com.example.appmastermartini_grupo9.TestData
import com.example.appmastermartini_grupo9.ui.utils.ValidacionesChile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidadorRecetaTest {

    private val valido = RecetaFormulario(
        titulo = "Mousse", porciones = "8", tiempoMinutos = "45", ingredientes = "Ariba", pasos = "Montar"
    )

    @Test
    fun `formulario valido no tiene errores`() {
        assertTrue(ValidadorReceta.validar(valido).isEmpty())
    }

    @Test
    fun `titulo vacio, corto o muy largo es error`() {
        assertEquals("Ingresa el nombre de la receta", ValidadorReceta.validar(valido.copy(titulo = " "))["titulo"])
        assertTrue(ValidadorReceta.validar(valido.copy(titulo = "ab")).containsKey("titulo"))
        assertTrue(ValidadorReceta.validar(valido.copy(titulo = "x".repeat(121))).containsKey("titulo"))
    }

    @Test
    fun `porciones y tiempo deben ser numeros mayores a cero`() {
        val errores = ValidadorReceta.validar(valido.copy(porciones = "0", tiempoMinutos = "abc"))
        assertTrue(errores.containsKey("porciones"))
        assertTrue(errores.containsKey("tiempoMinutos"))
    }

    @Test
    fun `ingredientes y pasos son obligatorios`() {
        val errores = ValidadorReceta.validar(valido.copy(ingredientes = "", pasos = "  "))
        assertEquals(setOf("ingredientes", "pasos"), errores.keys)
    }

    @Test
    fun `aRequest convierte textos a numeros y limpia lineas vacias`() {
        val request = valido.copy(ingredientes = " Ariba \n\n Decor Up ", porciones = " 8 ").aRequest()
        assertEquals(8, request.porciones)
        assertEquals("Ariba\nDecor Up", request.ingredientes)
    }

    @Test
    fun `desde carga una receta del servidor para editarla`() {
        val form = RecetaFormulario.desde(TestData.receta(4))
        assertTrue(form.esEdicion)
        assertEquals("20", form.porciones)
        assertEquals("Ariba", form.productoMartini)
        assertFalse(RecetaFormulario().esEdicion)
    }

    @Test
    fun `desde usa valores por defecto si faltan datos opcionales`() {
        val form = RecetaFormulario.desde(TestData.receta().copy(dificultad = null, productoMartini = null, descripcion = null))
        assertEquals("Media", form.dificultad)
        assertEquals("Ariba", form.productoMartini)
        assertEquals("", form.descripcion)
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
