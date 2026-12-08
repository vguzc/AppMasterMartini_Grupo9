package com.example.appmastermartini_grupo9.model

import com.example.appmastermartini_grupo9.data.remote.dto.PreguntaEditorDto
import com.example.appmastermartini_grupo9.data.remote.dto.PreguntaRequest
import com.example.appmastermartini_grupo9.data.remote.dto.PreguntasRequest

/** Opciones por pregunta: las mismas 4 que exige ms-cursos. */
const val OPCIONES_POR_PREGUNTA = 4

/** Una pregunta del editor del quiz (M25). */
data class BorradorPregunta(
    /** Identificador local (para la lista en pantalla), no es el id del servidor. */
    val clave: Long,
    val enunciado: String = "",
    val opciones: List<String> = List(OPCIONES_POR_PREGUNTA) { "" },
    /** Índice (0–3) de la opción correcta; null = todavía no se marca. */
    val correcta: Int? = null
)

/**
 * Reglas del quiz (las de `PUT /api/cursos/{id}/preguntas` más las propias de la app).
 * Un curso sin preguntas es válido: termina al completar todas las lecciones (M25).
 */
object ValidadorPreguntas {

    const val MINIMO = 3
    const val MAXIMO = 20
    const val MAX_ENUNCIADO = 300
    const val MAX_OPCION = 150

    /**
     * Primer error del quiz, o null si se puede guardar. [teniaQuiz] = el curso ya tiene preguntas en el
     * servidor: el quiz se puede cambiar, pero no quitar (el servidor no acepta menos de [MINIMO]).
     */
    fun validar(preguntas: List<BorradorPregunta>, teniaQuiz: Boolean): String? {
        if (preguntas.isEmpty()) {
            return if (teniaQuiz) "Este curso ya tiene quiz: deja al menos $MINIMO preguntas." else null
        }
        if (preguntas.size < MINIMO) {
            return if (teniaQuiz) "El quiz necesita al menos $MINIMO preguntas."
            else "El quiz necesita al menos $MINIMO preguntas (o ninguna: el curso termina al completar las lecciones)."
        }
        if (preguntas.size > MAXIMO) return "El quiz puede tener hasta $MAXIMO preguntas."
        preguntas.forEachIndexed { i, p ->
            val cual = "la pregunta ${i + 1}"
            val opciones = p.opciones.map { limpiar(it) }
            when {
                p.enunciado.isBlank() -> return "Escribe el enunciado de $cual."
                limpiar(p.enunciado).length > MAX_ENUNCIADO -> return "El enunciado de $cual no puede superar $MAX_ENUNCIADO caracteres."
                opciones.size != OPCIONES_POR_PREGUNTA -> return "${cual.replaceFirstChar { it.uppercase() }} debe tener $OPCIONES_POR_PREGUNTA opciones."
                opciones.any { it.isEmpty() } -> return "Completa las $OPCIONES_POR_PREGUNTA opciones de $cual."
                opciones.any { it.length > MAX_OPCION } -> return "Una opción de $cual supera $MAX_OPCION caracteres."
                opciones.map { it.lowercase() }.toSet().size != opciones.size -> return "${cual.replaceFirstChar { it.uppercase() }} tiene opciones repetidas."
                p.correcta == null || p.correcta !in opciones.indices -> return "Marca la respuesta correcta de $cual."
            }
        }
        return null
    }

    /** Sin espacios a los lados ni saltos de línea (el servidor guarda las opciones separadas por uno). */
    fun limpiar(texto: String): String = texto.replace(Regex("\\s*[\\r\\n]+\\s*"), " ").trim()
}

/** Cuerpo de `PUT /api/cursos/{id}/preguntas`: las preguntas en el orden de la pantalla. Llamar solo si el quiz es válido. */
fun List<BorradorPregunta>.aRequest(): PreguntasRequest = PreguntasRequest(
    map { p ->
        PreguntaRequest(
            enunciado = ValidadorPreguntas.limpiar(p.enunciado),
            opciones = p.opciones.map { ValidadorPreguntas.limpiar(it) },
            respuestaCorrecta = requireNotNull(p.correcta) { "Pregunta sin respuesta correcta" }
        )
    }
)

/** Preguntas del servidor (con la correcta) → borradores, ordenadas por número. */
fun List<PreguntaEditorDto>.aBorradores(nuevaClave: () -> Long): List<BorradorPregunta> =
    sortedBy { it.numero }.map { dto ->
        BorradorPregunta(
            clave = nuevaClave(),
            enunciado = dto.enunciado,
            opciones = (dto.opciones + List(OPCIONES_POR_PREGUNTA) { "" }).take(OPCIONES_POR_PREGUNTA),
            correcta = dto.respuestaCorrecta.takeIf { it in 0 until OPCIONES_POR_PREGUNTA }
        )
    }
