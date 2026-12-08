package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.data.remote.RecetaApiService
import com.example.appmastermartini_grupo9.data.remote.RetrofitClient
import com.example.appmastermartini_grupo9.data.remote.dto.RecetaDto
import com.example.appmastermartini_grupo9.data.remote.dto.RecetaRequest
import com.example.appmastermartini_grupo9.model.ArchivoParaSubir
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okio.BufferedSink
import okio.source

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

    override suspend fun subirArchivo(archivo: ArchivoParaSubir, usuarioId: Long): Result<String> =
        llamadaSegura { api.subirMedia(parteMultipart(archivo), usuarioId) }.map { it.url }

    companion object {
        /** Campo `archivo` con el `Content-Type` del archivo (ms-recetas decide el tipo por él). */
        fun parteMultipart(archivo: ArchivoParaSubir): MultipartBody.Part =
            MultipartBody.Part.createFormData("archivo", archivo.nombre, CuerpoArchivo(archivo))
    }

    /** Lee el archivo al enviarlo, en trozos (un video puede pesar hasta 100 MB). */
    private class CuerpoArchivo(private val archivo: ArchivoParaSubir) : RequestBody() {
        override fun contentType(): MediaType? = archivo.tipoMime.toMediaTypeOrNull()
        override fun contentLength(): Long = archivo.tamano
        override fun writeTo(sink: BufferedSink) {
            archivo.abrir().source().use { sink.writeAll(it) }
        }
    }
}
