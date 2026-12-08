package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.data.remote.dto.RecetaDto
import com.example.appmastermartini_grupo9.data.remote.dto.RecetaRequest
import com.example.appmastermartini_grupo9.model.ArchivoParaSubir

interface RecetaRepository {
    suspend fun obtenerRecetas(categoria: String? = null): Result<List<RecetaDto>>
    suspend fun obtenerReceta(id: Long): Result<RecetaDto>
    /** Las escrituras mandan [usuarioId] en `X-Usuario-Id`; ms-recetas decide el permiso (M16). */
    suspend fun crearReceta(request: RecetaRequest, usuarioId: Long): Result<RecetaDto>
    suspend fun actualizarReceta(id: Long, request: RecetaRequest, usuarioId: Long): Result<RecetaDto>
    suspend fun eliminarReceta(id: Long, usuarioId: Long): Result<Unit>
    /** `POST /api/media` (M20). Devuelve el camino `/media/<uuid>.<ext>` que se guarda en la receta. */
    suspend fun subirArchivo(archivo: ArchivoParaSubir, usuarioId: Long): Result<String>
}
