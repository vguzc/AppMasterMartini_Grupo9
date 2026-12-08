package com.example.appmastermartini_grupo9.model

import com.example.appmastermartini_grupo9.data.remote.dto.RecetaRequest

/** Reglas del formulario "Subir receta" (las mismas que valida ms-recetas, más las de la app). */
object ValidadorReceta {

    /** Primer error del borrador, o null si se puede enviar. */
    fun validar(borrador: BorradorReceta): String? {
        val nombre = borrador.nombre.trim()
        return when {
            nombre.length < 4 -> "Ingresa un nombre descriptivo para la receta."
            nombre.length > 120 -> "El nombre no puede superar 120 caracteres."
            borrador.descripcion.trim().length < 8 -> "Agrega una breve descripción de tu receta."
            borrador.tiempo.isNotBlank() && minutos(borrador.tiempo) == null ->
                "Indica el tiempo en minutos (por ejemplo 40')."
            borrador.porciones.isNotBlank() && porciones(borrador.porciones) == null ->
                "Las porciones deben ser un número mayor a 0."
            limpiarLineas(borrador.ingredientes).isEmpty() -> "Indica al menos un ingrediente."
            limpiarLineas(borrador.pasos).isEmpty() -> "Describe los pasos de preparación."
            else -> null
        }
    }

    /** `"40'"`, `"40 min"` → 40; null si no hay un número mayor a 0. */
    fun minutos(texto: String): Int? =
        Regex("\\d+").find(texto)?.value?.toIntOrNull()?.takeIf { it > 0 }

    fun porciones(texto: String): Int? = texto.trim().toIntOrNull()?.takeIf { it > 0 }

    /** Una línea por ingrediente o paso, sin viñetas ni líneas vacías. */
    fun limpiarLineas(texto: String): String =
        texto.lines()
            .map { it.trim().removePrefix("-").removePrefix("•").trim() }
            .filter { it.isNotEmpty() }
            .joinToString("\n")
}

/** Cuerpo de `POST`/`PUT /api/recetas`. [imagen] y [video] ya son nombres de recurso o caminos `/media/…`. */
fun BorradorReceta.aRequest(productos: List<String>, imagen: String?, video: String?): RecetaRequest =
    RecetaRequest(
        titulo = nombre.trim(),
        descripcion = descripcion.trim(),
        categoria = categoria,
        porciones = ValidadorReceta.porciones(porciones),
        tiempoMinutos = ValidadorReceta.minutos(tiempo),
        dificultad = dificultad,
        ingredientes = ValidadorReceta.limpiarLineas(ingredientes),
        pasos = ValidadorReceta.limpiarLineas(pasos),
        productos = productos,
        imagen = imagen,
        video = video
    )
