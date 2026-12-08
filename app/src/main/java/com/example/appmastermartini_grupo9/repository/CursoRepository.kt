package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.data.remote.dto.CursoDto
import com.example.appmastermartini_grupo9.data.remote.dto.CursoRequest
import com.example.appmastermartini_grupo9.data.remote.dto.PreguntaEditorDto
import com.example.appmastermartini_grupo9.data.remote.dto.PreguntasRequest
import com.example.appmastermartini_grupo9.model.ArchivoParaSubir
import com.example.appmastermartini_grupo9.model.Certificado
import com.example.appmastermartini_grupo9.model.CursoGastronomico
import com.example.appmastermartini_grupo9.model.InscripcionCurso
import com.example.appmastermartini_grupo9.model.ResultadoQuiz

interface CursoRepository {
    suspend fun obtenerCursos(): Result<List<CursoGastronomico>>
    suspend fun obtenerInscripciones(usuarioId: Long): Result<List<InscripcionCurso>>
    suspend fun inscribir(cursoId: Int, usuarioId: Long): Result<InscripcionCurso>
    /** [usuarioNombre] va al certificado si con esta lección termina un curso sin quiz (M25). */
    suspend fun completarLeccion(inscripcionId: Long, leccionId: Int, usuarioNombre: String? = null): Result<InscripcionCurso>
    suspend fun enviarQuiz(inscripcionId: Long, respuestas: List<Int>, usuarioNombre: String? = null): Result<ResultadoQuiz>
    suspend fun obtenerCertificados(usuarioId: Long): Result<List<Certificado>>

    // ---- Escritura de cursos (M24): todas mandan X-Usuario-Id ----

    /** El curso tal como lo guarda ms-cursos (para precargar el formulario de edición). */
    suspend fun obtenerCurso(id: Int): Result<CursoDto>
    suspend fun crearCurso(request: CursoRequest, usuarioId: Long): Result<CursoGastronomico>
    suspend fun actualizarCurso(id: Int, request: CursoRequest, usuarioId: Long): Result<CursoGastronomico>
    suspend fun eliminarCurso(id: Int, usuarioId: Long): Result<Unit>

    /** Quiz con las respuestas correctas, para el editor (M25): solo el autor o un ADMIN. */
    suspend fun obtenerPreguntas(cursoId: Int, usuarioId: Long): Result<List<PreguntaEditorDto>>

    /** Reemplaza el quiz completo del curso (M25). */
    suspend fun guardarPreguntas(cursoId: Int, request: PreguntasRequest, usuarioId: Long): Result<List<PreguntaEditorDto>>

    /** Sube una portada o un video a `POST /api/media` de ms-cursos; devuelve el camino `/media/…`. */
    suspend fun subirArchivo(archivo: ArchivoParaSubir, usuarioId: Long): Result<String>
}
