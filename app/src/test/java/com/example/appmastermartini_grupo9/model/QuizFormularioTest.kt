package com.example.appmastermartini_grupo9.model

import com.example.appmastermartini_grupo9.data.remote.dto.PreguntaEditorDto
import com.example.appmastermartini_grupo9.data.remote.dto.PreguntaRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizFormularioTest {

    private fun pregunta(n: Int, correcta: Int? = 0, opciones: List<String> = listOf("a", "b", "c", "d")) =
        BorradorPregunta(clave = n.toLong(), enunciado = "¿Pregunta $n?", opciones = opciones, correcta = correcta)

    private val tres = listOf(pregunta(1), pregunta(2, correcta = 3), pregunta(3, correcta = 1))

    @Test
    fun `un quiz de tres preguntas completas es valido`() {
        assertNull(ValidadorPreguntas.validar(tres, teniaQuiz = false))
        assertNull(ValidadorPreguntas.validar(tres, teniaQuiz = true))
    }

    @Test
    fun `sin preguntas es valido si el curso no tenia quiz y no si ya lo tenia`() {
        assertNull(ValidadorPreguntas.validar(emptyList(), teniaQuiz = false))
        assertEquals("Este curso ya tiene quiz: deja al menos 3 preguntas.", ValidadorPreguntas.validar(emptyList(), teniaQuiz = true))
    }

    @Test
    fun `menos de tres o mas de veinte preguntas no se puede guardar`() {
        assertTrue(ValidadorPreguntas.validar(tres.take(2), teniaQuiz = false)!!.startsWith("El quiz necesita al menos 3 preguntas"))
        assertEquals("El quiz necesita al menos 3 preguntas.", ValidadorPreguntas.validar(tres.take(1), teniaQuiz = true))
        assertEquals("El quiz puede tener hasta 20 preguntas.", ValidadorPreguntas.validar((1..21).map { pregunta(it) }, false))
        assertNull(ValidadorPreguntas.validar((1..20).map { pregunta(it) }, false))
    }

    @Test
    fun `cada pregunta necesita enunciado, cuatro opciones distintas y la correcta marcada`() {
        fun error(p: BorradorPregunta) = ValidadorPreguntas.validar(listOf(tres[0], p, tres[2]), teniaQuiz = false)

        assertEquals("Escribe el enunciado de la pregunta 2.", error(pregunta(2).copy(enunciado = "  ")))
        assertEquals("El enunciado de la pregunta 2 no puede superar 300 caracteres.", error(pregunta(2).copy(enunciado = "x".repeat(301))))
        assertEquals("Completa las 4 opciones de la pregunta 2.", error(pregunta(2, opciones = listOf("a", " ", "c", "d"))))
        assertEquals("La pregunta 2 debe tener 4 opciones.", error(pregunta(2, opciones = listOf("a", "b", "c"))))
        assertEquals("Una opción de la pregunta 2 supera 150 caracteres.", error(pregunta(2, opciones = listOf("a", "b", "c", "d".repeat(151)))))
        assertEquals("La pregunta 2 tiene opciones repetidas.", error(pregunta(2, opciones = listOf("Sí", "No", " sí ", "Quizás"))))
        assertEquals("Marca la respuesta correcta de la pregunta 2.", error(pregunta(2, correcta = null)))
    }

    @Test
    fun `el request va en el orden de la pantalla, sin espacios ni saltos de linea`() {
        val preguntas = listOf(
            pregunta(1, correcta = 2).copy(enunciado = "  ¿Temperatura\nde templado?  ", opciones = listOf(" 31 °C ", "45\n°C", "20 °C", "60 °C")),
            pregunta(2, correcta = 0),
            pregunta(3, correcta = 3)
        )

        val request = preguntas.aRequest()

        assertEquals(
            PreguntaRequest("¿Temperatura de templado?", listOf("31 °C", "45 °C", "20 °C", "60 °C"), 2),
            request.preguntas[0]
        )
        assertEquals(listOf(2, 0, 3), request.preguntas.map { it.respuestaCorrecta })
    }

    @Test
    fun `las preguntas del servidor pasan a borradores ordenados por numero`() {
        var clave = 0L
        val borradores = listOf(
            PreguntaEditorDto(id = 22, numero = 2, enunciado = "¿Dos?", opciones = listOf("a", "b", "c", "d"), respuestaCorrecta = 3),
            PreguntaEditorDto(id = 21, numero = 1, enunciado = "¿Uno?", opciones = listOf("a", "b"), respuestaCorrecta = 1)
        ).aBorradores { ++clave }

        assertEquals(listOf("¿Uno?", "¿Dos?"), borradores.map { it.enunciado })
        assertEquals(listOf("a", "b", "", ""), borradores[0].opciones)
        assertEquals(listOf(1, 3), borradores.map { it.correcta })
        assertEquals(listOf(1L, 2L), borradores.map { it.clave })
    }
}
