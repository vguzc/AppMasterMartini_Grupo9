package com.example.appmastermartini_grupo9.model

import java.io.InputStream

/**
 * Foto o video elegido en el teléfono, listo para mandarlo a `POST /api/media`.
 * [abrir] entrega el contenido cada vez que se llama (se lee al enviar, sin cargarlo entero en memoria).
 * [tipoMime] va en el `Content-Type` de la parte: ms-recetas acepta `image/jpeg|png|webp` y `video/mp4` (M20).
 */
class ArchivoParaSubir(
    val nombre: String,
    val tipoMime: String,
    val tamano: Long = -1,
    val abrir: () -> InputStream
)
