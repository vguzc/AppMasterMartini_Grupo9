package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.data.remote.CursoApiService
import com.example.appmastermartini_grupo9.data.remote.RetrofitClient
import com.example.appmastermartini_grupo9.data.remote.dto.CursoDto
import com.example.appmastermartini_grupo9.data.remote.dto.CursoRequest
import com.example.appmastermartini_grupo9.data.remote.dto.InscripcionRequest
import com.example.appmastermartini_grupo9.data.remote.dto.PreguntaEditorDto
import com.example.appmastermartini_grupo9.data.remote.dto.PreguntasRequest
import com.example.appmastermartini_grupo9.data.remote.dto.QuizRequest
import com.example.appmastermartini_grupo9.model.ArchivoParaSubir
import com.example.appmastermartini_grupo9.model.Certificado
import com.example.appmastermartini_grupo9.model.CursoGastronomico
import com.example.appmastermartini_grupo9.model.InscripcionCurso
import com.example.appmastermartini_grupo9.model.ResultadoQuiz

class CursoRepositoryRemoto(
    private val api: CursoApiService = RetrofitClient.cursoApi
) : CursoRepository {

    override suspend fun obtenerCursos(): Result<List<CursoGastronomico>> =
        llamadaSegura { api.listar() }.map { lista -> lista.map { it.aCurso() } }

    override suspend fun obtenerInscripciones(usuarioId: Long): Result<List<InscripcionCurso>> =
        llamadaSegura { api.inscripcionesDeUsuario(usuarioId) }.map { lista -> lista.map { it.aInscripcion() } }

    override suspend fun inscribir(cursoId: Int, usuarioId: Long): Result<InscripcionCurso> =
        llamadaSegura { api.inscribir(cursoId.toLong(), InscripcionRequest(usuarioId)) }.map { it.aInscripcion() }

    override suspend fun completarLeccion(inscripcionId: Long, leccionId: Int, usuarioNombre: String?): Result<InscripcionCurso> =
        llamadaSegura { api.completarLeccion(inscripcionId, leccionId.toLong(), usuarioNombre) }.map { it.aInscripcion() }

    override suspend fun enviarQuiz(inscripcionId: Long, respuestas: List<Int>, usuarioNombre: String?): Result<ResultadoQuiz> =
        llamadaSegura { api.enviarQuiz(inscripcionId, QuizRequest(respuestas, usuarioNombre)) }.map { it.aResultado() }

    override suspend fun obtenerCertificados(usuarioId: Long): Result<List<Certificado>> =
        llamadaSegura { api.certificadosDeUsuario(usuarioId) }.map { lista -> lista.map { it.aCertificado() } }

    override suspend fun obtenerCurso(id: Int): Result<CursoDto> =
        llamadaSegura { api.obtener(id.toLong()) }

    override suspend fun crearCurso(request: CursoRequest, usuarioId: Long): Result<CursoGastronomico> =
        llamadaSegura { api.crear(request, usuarioId) }.map { it.aCurso() }

    override suspend fun actualizarCurso(id: Int, request: CursoRequest, usuarioId: Long): Result<CursoGastronomico> =
        llamadaSegura { api.actualizar(id.toLong(), request, usuarioId) }.map { it.aCurso() }

    override suspend fun eliminarCurso(id: Int, usuarioId: Long): Result<Unit> =
        llamadaSinCuerpo { api.eliminar(id.toLong(), usuarioId) }

    override suspend fun obtenerPreguntas(cursoId: Int, usuarioId: Long): Result<List<PreguntaEditorDto>> =
        llamadaSegura { api.preguntas(cursoId.toLong(), usuarioId) }

    override suspend fun guardarPreguntas(cursoId: Int, request: PreguntasRequest, usuarioId: Long): Result<List<PreguntaEditorDto>> =
        llamadaSegura { api.reemplazarPreguntas(cursoId.toLong(), request, usuarioId) }

    /** Misma parte multipart que ms-recetas (campo `archivo`, con el `Content-Type` del archivo). */
    override suspend fun subirArchivo(archivo: ArchivoParaSubir, usuarioId: Long): Result<String> =
        llamadaSegura { api.subirMedia(RecetaRepositoryRemoto.parteMultipart(archivo), usuarioId) }.map { it.url }
}
