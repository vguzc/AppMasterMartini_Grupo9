package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.data.remote.RecetaApiService
import com.example.appmastermartini_grupo9.data.remote.RetrofitClient
import com.example.appmastermartini_grupo9.data.remote.dto.RecetaDto
import com.example.appmastermartini_grupo9.data.remote.dto.RecetaRequest

class RecetaRepositoryRemoto(
    private val api: RecetaApiService = RetrofitClient.recetaApi
) : RecetaRepository {
    override suspend fun obtenerRecetas(categoria: String?): Result<List<RecetaDto>> =
        llamadaSegura { api.listar(categoria) }

    override suspend fun obtenerReceta(id: Long): Result<RecetaDto> =
        llamadaSegura { api.obtener(id) }

    override suspend fun crearReceta(request: RecetaRequest, usuarioId: Long): Result<RecetaDto> =
        llamadaSegura { api.crear(request, usuarioId) }

    override suspend fun actualizarReceta(id: Long, request: RecetaRequest, usuarioId: Long): Result<RecetaDto> =
        llamadaSegura { api.actualizar(id, request, usuarioId) }

    override suspend fun eliminarReceta(id: Long, usuarioId: Long): Result<Unit> =
        llamadaSinCuerpo { api.eliminar(id, usuarioId) }
}
