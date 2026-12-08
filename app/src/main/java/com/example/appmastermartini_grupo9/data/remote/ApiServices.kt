package com.example.appmastermartini_grupo9.data.remote

import com.example.appmastermartini_grupo9.data.remote.dto.CambioRolRequest
import com.example.appmastermartini_grupo9.data.remote.dto.CertificadoDto
import com.example.appmastermartini_grupo9.data.remote.dto.CursoDto
import com.example.appmastermartini_grupo9.data.remote.dto.CursoRequest
import com.example.appmastermartini_grupo9.data.remote.dto.InscripcionDto
import com.example.appmastermartini_grupo9.data.remote.dto.InscripcionRequest
import com.example.appmastermartini_grupo9.data.remote.dto.LoginRequest
import com.example.appmastermartini_grupo9.data.remote.dto.MediaDto
import com.example.appmastermartini_grupo9.data.remote.dto.MensajeDto
import com.example.appmastermartini_grupo9.data.remote.dto.PostresResponse
import com.example.appmastermartini_grupo9.data.remote.dto.PreguntaEditorDto
import com.example.appmastermartini_grupo9.data.remote.dto.PreguntasRequest
import com.example.appmastermartini_grupo9.data.remote.dto.QuizRequest
import com.example.appmastermartini_grupo9.data.remote.dto.RecetaDto
import com.example.appmastermartini_grupo9.data.remote.dto.RecetaRequest
import com.example.appmastermartini_grupo9.data.remote.dto.RecuperarClaveRequest
import com.example.appmastermartini_grupo9.data.remote.dto.RestablecerClaveRequest
import com.example.appmastermartini_grupo9.data.remote.dto.ResultadoQuizDto
import com.example.appmastermartini_grupo9.data.remote.dto.UsuarioDto
import com.example.appmastermartini_grupo9.data.remote.dto.UsuarioRequest
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface UsuarioApiService {

    @POST("api/usuarios/login")
    suspend fun login(@Body request: LoginRequest): Response<UsuarioDto>

    @POST("api/usuarios")
    suspend fun registrar(@Body request: UsuarioRequest): Response<UsuarioDto>

    @GET("api/usuarios")
    suspend fun listar(): Response<List<UsuarioDto>>

    @GET("api/usuarios/{id}")
    suspend fun obtenerUsuario(@Path("id") id: Long): Response<UsuarioDto>

    @PUT("api/usuarios/{id}/rol")
    suspend fun cambiarRol(
        @Path("id") id: Long,
        @Header("X-Usuario-Id") solicitanteId: Long,
        @Body request: CambioRolRequest
    ): Response<UsuarioDto>

    @PUT("api/usuarios/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body request: UsuarioRequest): Response<UsuarioDto>

    @DELETE("api/usuarios/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>

    @POST("api/usuarios/recuperar")
    suspend fun recuperarClave(@Body request: RecuperarClaveRequest): Response<MensajeDto>

    @POST("api/usuarios/restablecer")
    suspend fun restablecerClave(@Body request: RestablecerClaveRequest): Response<MensajeDto>
}

interface RecetaApiService {

    @GET("api/recetas")
    suspend fun listar(@Query("categoria") categoria: String? = null): Response<List<RecetaDto>>

    @GET("api/recetas/{id}")
    suspend fun obtener(@Path("id") id: Long): Response<RecetaDto>

    @POST("api/recetas")
    suspend fun crear(
        @Body request: RecetaRequest,
        @Header("X-Usuario-Id") usuarioId: Long
    ): Response<RecetaDto>

    @PUT("api/recetas/{id}")
    suspend fun actualizar(
        @Path("id") id: Long,
        @Body request: RecetaRequest,
        @Header("X-Usuario-Id") usuarioId: Long
    ): Response<RecetaDto>

    @DELETE("api/recetas/{id}")
    suspend fun eliminar(
        @Path("id") id: Long,
        @Header("X-Usuario-Id") usuarioId: Long
    ): Response<Unit>

    /** Sube una foto o video (campo `archivo`); responde el camino `/media/…` (M20). */
    @Multipart
    @POST("api/media")
    suspend fun subirMedia(
        @Part archivo: MultipartBody.Part,
        @Header("X-Usuario-Id") usuarioId: Long
    ): Response<MediaDto>
}

interface CursoApiService {

    @GET("api/cursos")
    suspend fun listar(): Response<List<CursoDto>>

    @GET("api/cursos/{id}")
    suspend fun obtener(@Path("id") id: Long): Response<CursoDto>

    /** Solo CHEF o ADMIN (M17): 401 sin cabecera, 403 si el rol no alcanza. */
    @POST("api/cursos")
    suspend fun crear(
        @Body request: CursoRequest,
        @Header("X-Usuario-Id") usuarioId: Long
    ): Response<CursoDto>

    /** Autor o ADMIN; los cursos semilla (sin autor) solo ADMIN. */
    @PUT("api/cursos/{id}")
    suspend fun actualizar(
        @Path("id") id: Long,
        @Body request: CursoRequest,
        @Header("X-Usuario-Id") usuarioId: Long
    ): Response<CursoDto>

    /** Autor o ADMIN; 409 si el curso tiene inscripciones. */
    @DELETE("api/cursos/{id}")
    suspend fun eliminar(
        @Path("id") id: Long,
        @Header("X-Usuario-Id") usuarioId: Long
    ): Response<Unit>

    /** Sube la portada o el video de una lección a ms-cursos (M20); responde el camino `/media/…`. */
    @Multipart
    @POST("api/media")
    suspend fun subirMedia(
        @Part archivo: MultipartBody.Part,
        @Header("X-Usuario-Id") usuarioId: Long
    ): Response<MediaDto>

    /** Quiz con las respuestas correctas, para el editor (M25): solo el autor o un ADMIN. */
    @GET("api/cursos/{id}/preguntas")
    suspend fun preguntas(
        @Path("id") id: Long,
        @Header("X-Usuario-Id") usuarioId: Long
    ): Response<List<PreguntaEditorDto>>

    /** Reemplaza el quiz completo (M25); mismos permisos que editar el curso. */
    @PUT("api/cursos/{id}/preguntas")
    suspend fun reemplazarPreguntas(
        @Path("id") id: Long,
        @Body request: PreguntasRequest,
        @Header("X-Usuario-Id") usuarioId: Long
    ): Response<List<PreguntaEditorDto>>

    @POST("api/cursos/{id}/inscripciones")
    suspend fun inscribir(@Path("id") cursoId: Long, @Body request: InscripcionRequest): Response<InscripcionDto>

    @GET("api/inscripciones")
    suspend fun inscripcionesDeUsuario(@Query("usuarioId") usuarioId: Long): Response<List<InscripcionDto>>

    @PUT("api/inscripciones/{id}/lecciones/{leccionId}")
    suspend fun completarLeccion(
        @Path("id") inscripcionId: Long,
        @Path("leccionId") leccionId: Long,
        /** Para el certificado si con esta lección termina un curso sin quiz (M25). */
        @Query("usuarioNombre") usuarioNombre: String? = null
    ): Response<InscripcionDto>

    @POST("api/inscripciones/{id}/quiz")
    suspend fun enviarQuiz(@Path("id") inscripcionId: Long, @Body request: QuizRequest): Response<ResultadoQuizDto>

    @GET("api/certificados")
    suspend fun certificadosDeUsuario(@Query("usuarioId") usuarioId: Long): Response<List<CertificadoDto>>
}

interface PostresApiService {

    @GET("filter.php")
    suspend fun listarPorCategoria(@Query("c") categoria: String = "Dessert"): Response<PostresResponse>

    @GET("lookup.php")
    suspend fun obtenerDetalle(@Query("i") id: String): Response<PostresResponse>
}
