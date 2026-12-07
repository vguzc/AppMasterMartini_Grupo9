package com.example.appmastermartini_grupo9.model

import java.text.Normalizer

data class Region(
    val nombre: String,
    val comunas: List<String>
)

object BuscadorOpciones {

    /** Opciones que contienen el texto, sin distinguir mayúsculas ni tildes ("nunoa" encuentra "Ñuñoa"). */
    fun filtrar(opciones: List<String>, texto: String): List<String> {
        val buscado = normalizar(texto.trim())
        if (buscado.isEmpty()) return opciones
        return opciones.filter { normalizar(it).contains(buscado) }
    }

    private fun normalizar(texto: String): String =
        Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}"), "")
            .lowercase()
}
