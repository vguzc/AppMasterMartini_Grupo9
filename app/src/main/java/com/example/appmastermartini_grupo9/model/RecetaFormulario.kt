package com.example.appmastermartini_grupo9.model

import com.example.appmastermartini_grupo9.data.remote.dto.RecetaDto
import com.example.appmastermartini_grupo9.data.remote.dto.RecetaRequest

object OpcionesReceta {
    val categorias = listOf("Chocolatería", "Pastelería", "Bollería", "Gelato", "Salados")
    val dificultades = listOf("Fácil", "Media", "Avanzada")
    val productos = listOf("Ariba", "Caravella", "Decor Up", "OraSì", "Maxime")
}

data class RecetaFormulario(
    val id: Long? = null,
    val titulo: String = "",
    val descripcion: String = "",
    val categoria: String = OpcionesReceta.categorias[1],
    val porciones: String = "",
    val tiempoMinutos: String = "",
    val dificultad: String = OpcionesReceta.dificultades[1],
    val ingredientes: String = "",
    val pasos: String = "",
    val productoMartini: String = OpcionesReceta.productos[0],
    val errores: Map<String, String> = emptyMap()
) {
    val esEdicion: Boolean get() = id != null

    fun aRequest(): RecetaRequest = RecetaRequest(
        titulo = titulo.trim(),
        descripcion = descripcion.trim(),
        categoria = categoria,
        porciones = porciones.trim().toIntOrNull() ?: 0,
        tiempoMinutos = tiempoMinutos.trim().toIntOrNull() ?: 0,
        dificultad = dificultad,
        ingredientes = limpiarLineas(ingredientes),
        pasos = limpiarLineas(pasos),
        productoMartini = productoMartini
    )

    companion object {
        fun desde(receta: RecetaDto) = RecetaFormulario(
            id = receta.id,
            titulo = receta.titulo,
            descripcion = receta.descripcion.orEmpty(),
            categoria = receta.categoria,
            porciones = receta.porciones.toString(),
            tiempoMinutos = receta.tiempoMinutos.toString(),
            dificultad = receta.dificultad ?: OpcionesReceta.dificultades[1],
            ingredientes = receta.ingredientes,
            pasos = receta.pasos,
            productoMartini = receta.productoMartini ?: OpcionesReceta.productos[0]
        )

        fun limpiarLineas(texto: String): String =
            texto.lines().map { it.trim() }.filter { it.isNotEmpty() }.joinToString("\n")
    }
}

object ValidadorReceta {
    fun validar(form: RecetaFormulario): Map<String, String> {
        val errores = mutableMapOf<String, String>()
        val titulo = form.titulo.trim()
        if (titulo.isBlank()) errores["titulo"] = "Ingresa el nombre de la receta"
        else if (titulo.length < 3) errores["titulo"] = "El nombre debe tener al menos 3 caracteres"
        else if (titulo.length > 120) errores["titulo"] = "El nombre no puede superar 120 caracteres"

        val porciones = form.porciones.trim().toIntOrNull()
        if (porciones == null || porciones < 1) errores["porciones"] = "Indica un número de porciones mayor a 0"

        val tiempo = form.tiempoMinutos.trim().toIntOrNull()
        if (tiempo == null || tiempo < 1) errores["tiempoMinutos"] = "Indica el tiempo en minutos (mayor a 0)"

        if (form.ingredientes.isBlank()) errores["ingredientes"] = "Agrega al menos un ingrediente"
        if (form.pasos.isBlank()) errores["pasos"] = "Agrega al menos un paso"
        return errores
    }
}
