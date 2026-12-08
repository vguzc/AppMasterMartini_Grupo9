package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.data.remote.dto.PreguntasRequest
import com.example.appmastermartini_grupo9.data.remote.dto.PreguntaRequest
import com.example.appmastermartini_grupo9.data.remote.dto.PreguntaEditorDto
import com.example.appmastermartini_grupo9.R
import com.example.appmastermartini_grupo9.TestData
import com.example.appmastermartini_grupo9.data.remote.CursoApiService
import com.example.appmastermartini_grupo9.data.remote.dto.CertificadoDto
import com.example.appmastermartini_grupo9.data.remote.dto.InscripcionRequest
import com.example.appmastermartini_grupo9.data.remote.dto.LeccionDto
import com.example.appmastermartini_grupo9.data.remote.dto.MediaDto
import com.example.appmastermartini_grupo9.model.ArchivoParaSubir
import io.mockk.slot
import okhttp3.MultipartBody
import java.io.ByteArrayInputStream
import com.example.appmastermartini_grupo9.data.remote.dto.QuizRequest
import com.example.appmastermartini_grupo9.data.remote.dto.ResultadoQuizDto
import com.example.appmastermartini_grupo9.model.EspecialidadCurso
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class CursoRepositoryRemotoTest {

    private lateinit var api: CursoApiService
    private lateinit var repository: CursoRepositoryRemoto

    @Before
    fun setUp() {
        api = mockk()
        repository = CursoRepositoryRemoto(api)
    }

    @Test
    fun `obtenerCursos con 200 convierte el DTO al modelo de la app`() = runTest {
        coEvery { api.listar() } returns Response.success(listOf(TestData.cursoDto(1, precio = 7990)))

        val curso = repository.obtenerCursos().getOrThrow().single()

        assertEquals(1, curso.id)
        assertEquals(setOf(EspecialidadCurso.CHOCOLATERIA, EspecialidadCurso.PASTELERIA_VITRINA), curso.especialidades)
        assertEquals(listOf(1, 2), curso.lecciones.map { it.numero })
        assertEquals(101, curso.lecciones.first().id)
        assertEquals("Compara coberturas", curso.lecciones.first().contenido)
        assertEquals(2, curso.leccionesCount)
        assertFalse(curso.esGratuito)
        assertEquals("$7.990 CLP", curso.precioTexto)
        assertEquals(R.drawable.curso_bombones_finitos, curso.imagenRes)
        assertEquals(0xFF5C3828L, curso.colorBadgeHex)
        assertEquals(4.8f, curso.rating)
    }

    @Test
    fun `obtenerCursos sin conexion devuelve mensaje amigable`() = runTest {
        coEvery { api.listar() } throws IOException("timeout")

        val resultado = repository.obtenerCursos()

        assertTrue(resultado.isFailure)
        assertEquals(MENSAJE_SIN_CONEXION, resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `obtenerInscripciones convierte ids y progreso`() = runTest {
        coEvery { api.inscripcionesDeUsuario(7) } returns
            Response.success(listOf(TestData.inscripcionDto(5, cursoId = 1, completadas = listOf(101, 102), terminada = true)))

        val inscripcion = repository.obtenerInscripciones(7).getOrThrow().single()

        assertEquals(5L, inscripcion.id)
        assertEquals(1, inscripcion.cursoId)
        assertEquals(setOf(101, 102), inscripcion.leccionesCompletadas)
        assertTrue(inscripcion.terminada)
    }

    @Test
    fun `inscribir envia el usuario y devuelve la inscripcion creada`() = runTest {
        coEvery { api.inscribir(1, InscripcionRequest(7)) } returns Response.success(201, TestData.inscripcionDto(5))

        val resultado = repository.inscribir(cursoId = 1, usuarioId = 7)

        assertEquals(5L, resultado.getOrNull()?.id)
        coVerify(exactly = 1) { api.inscribir(1, InscripcionRequest(7)) }
    }

    @Test
    fun `inscribir en curso inexistente devuelve el mensaje 404 del backend`() = runTest {
        coEvery { api.inscribir(99, any()) } returns
            TestData.errorHttp(404, """{"status":404,"mensaje":"Curso con id 99 no encontrado"}""")

        val resultado = repository.inscribir(cursoId = 99, usuarioId = 7)

        assertEquals("Curso con id 99 no encontrado", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `inscribir dos veces devuelve el mensaje 409 del backend`() = runTest {
        coEvery { api.inscribir(1, any()) } returns
            TestData.errorHttp(409, """{"status":409,"mensaje":"El usuario 7 ya está inscrito en el curso 1"}""")

        assertEquals(
            "El usuario 7 ya está inscrito en el curso 1",
            repository.inscribir(cursoId = 1, usuarioId = 7).exceptionOrNull()?.message
        )
    }

    @Test
    fun `completarLeccion llama PUT con la inscripcion y la leccion`() = runTest {
        coEvery { api.completarLeccion(5, 101) } returns Response.success(TestData.inscripcionDto(5, completadas = listOf(101)))

        val resultado = repository.completarLeccion(inscripcionId = 5, leccionId = 101)

        assertEquals(setOf(101), resultado.getOrNull()?.leccionesCompletadas)
        coVerify { api.completarLeccion(5, 101) }
    }

    @Test
    fun `completarLeccion sin conexion falla`() = runTest {
        coEvery { api.completarLeccion(any(), any()) } throws IOException()

        assertEquals(MENSAJE_SIN_CONEXION, repository.completarLeccion(5, 101).exceptionOrNull()?.message)
    }

    @Test
    fun `mapper - precio, colores e imagen con valores por defecto`() {
        assertEquals("Gratis", textoPrecio(0))
        assertEquals("$990 CLP", textoPrecio(990))
        assertEquals("$1.250.000 CLP", textoPrecio(1_250_000))
        assertEquals(0xFFAD1457L, colorArgb("#ad1457", 0L))
        assertEquals(0xFF123456L, colorArgb(null, 0xFF123456L))
        assertEquals(0xFF123456L, colorArgb("rojo", 0xFF123456L))
        assertEquals(R.drawable.receta_pasteleria, MediaCurso.imagenRes("no_existe"))
        assertEquals(R.drawable.receta_gelato, MediaCurso.imagenRes("receta_gelato"))
    }


    @Test
    fun `obtenerCursos convierte modulos, video y preguntas ordenados por numero`() = runTest {
        coEvery { api.listar() } returns Response.success(listOf(TestData.cursoDto(1)))

        val curso = repository.obtenerCursos().getOrThrow().single()

        assertEquals(listOf(1, 2), curso.modulos.map { it.numero })
        assertEquals("Fundamentos", curso.modulos.first().titulo)
        assertEquals(listOf(1, 2), curso.lecciones.map { it.modulo })
        assertEquals(0, curso.lecciones[0].videoRes)
        assertEquals(R.raw.video_don_saco_roto_1, curso.lecciones[1].videoRes)
        assertEquals(listOf(1, 2), curso.preguntas.map { it.numero })
        assertEquals(listOf("IV", "V", "VI"), curso.preguntas.first().opciones)
    }

    @Test
    fun `video de leccion de un nombre desconocido o null es 0`() {
        assertEquals(0, MediaCurso.videoRes("video_que_no_existe"))
        assertEquals(0, MediaCurso.videoRes(null))
        assertEquals(R.raw.video_don_saco_roto_2, MediaCurso.videoRes("video_don_saco_roto_2"))
    }

    @Test
    fun `enviarQuiz manda las respuestas y convierte el resultado`() = runTest {
        coEvery { api.enviarQuiz(5, QuizRequest(listOf(1, 0))) } returns Response.success(
            ResultadoQuizDto(
                correctas = 2, total = 2, porcentaje = 100, aprobado = true, detalle = listOf(true, true),
                inscripcion = TestData.inscripcionDto(completadas = listOf(101, 102), terminada = true, quizPorcentaje = 100)
            )
        )

        val resultado = repository.enviarQuiz(5, listOf(1, 0)).getOrThrow()

        assertTrue(resultado.aprobado)
        assertEquals(100, resultado.porcentaje)
        assertEquals(listOf(true, true), resultado.detalle)
        assertTrue(resultado.inscripcion.terminada)
        assertTrue(resultado.inscripcion.quizAprobado)
        assertTrue(resultado.inscripcion.quizDisponible)
        assertEquals(100, resultado.inscripcion.quizPorcentaje)
        coVerify(exactly = 1) { api.enviarQuiz(5, QuizRequest(listOf(1, 0))) }
    }

    @Test
    fun `enviarQuiz con lecciones pendientes devuelve el mensaje 409 del backend`() = runTest {
        coEvery { api.enviarQuiz(5, any()) } returns
            TestData.errorHttp(409, """{"status":409,"mensaje":"Completa todas las lecciones antes de rendir el quiz"}""")

        val resultado = repository.enviarQuiz(5, listOf(0, 0))

        assertTrue(resultado.isFailure)
        assertEquals("Completa todas las lecciones antes de rendir el quiz", resultado.exceptionOrNull()?.message)
    }


    private fun certificadoDto(codigo: String = "MM-ABCD-EFGH") = CertificadoDto(
        codigo = codigo, usuarioId = 7, usuarioNombre = "Valentina Soto", cursoId = 1,
        cursoTitulo = "Bombonería de Autor", chef = "Chef Matteo Rossi", horas = 3,
        fechaEmision = "2026-12-02T19:00:00"
    )

    @Test
    fun `obtenerCertificados con 200 convierte el DTO al modelo`() = runTest {
        coEvery { api.certificadosDeUsuario(7) } returns Response.success(listOf(certificadoDto()))

        val lista = repository.obtenerCertificados(7).getOrThrow()

        assertEquals(1, lista.size)
        val c = lista[0]
        assertEquals("MM-ABCD-EFGH", c.codigo)
        assertEquals(1, c.cursoId)
        assertEquals("Valentina Soto", c.usuarioNombre)
        assertEquals("3 horas", c.horasTexto)
        assertEquals("2 de diciembre de 2026", c.fechaLegible)
    }

    @Test
    fun `obtenerCertificados sin conexion falla`() = runTest {
        coEvery { api.certificadosDeUsuario(7) } throws IOException("sin red")

        assertTrue(repository.obtenerCertificados(7).isFailure)
    }

    @Test
    fun `obtenerCertificados con error 500 devuelve el mensaje del backend`() = runTest {
        coEvery { api.certificadosDeUsuario(7) } returns
            TestData.errorHttp(500, """{"status":500,"mensaje":"Error interno del servidor"}""")

        val resultado = repository.obtenerCertificados(7)

        assertTrue(resultado.isFailure)
        assertEquals("Error interno del servidor", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `enviarQuiz manda el nombre y convierte el certificado emitido`() = runTest {
        coEvery { api.enviarQuiz(5, QuizRequest(listOf(1, 0), "Valentina Soto")) } returns Response.success(
            ResultadoQuizDto(
                correctas = 2, total = 2, porcentaje = 100, aprobado = true, detalle = listOf(true, true),
                inscripcion = TestData.inscripcionDto(completadas = listOf(101, 102), terminada = true, quizPorcentaje = 100),
                certificado = certificadoDto()
            )
        )

        val resultado = repository.enviarQuiz(5, listOf(1, 0), "Valentina Soto").getOrThrow()

        assertEquals("MM-ABCD-EFGH", resultado.certificado?.codigo)
        coVerify(exactly = 1) { api.enviarQuiz(5, QuizRequest(listOf(1, 0), "Valentina Soto")) }
    }

    @Test
    fun `enviarQuiz reprobado no trae certificado`() = runTest {
        coEvery { api.enviarQuiz(5, any()) } returns Response.success(
            ResultadoQuizDto(
                correctas = 0, total = 2, porcentaje = 0, aprobado = false, detalle = listOf(false, false),
                inscripcion = TestData.inscripcionDto(completadas = listOf(101, 102))
            )
        )

        assertNull(repository.enviarQuiz(5, listOf(0, 0)).getOrThrow().certificado)
    }

    // ---- M24: portada y video desde /media, escritura de cursos ----

    @Test
    fun `mapper - portada y video de lección desde un camino media de ms-cursos`() {
        val dto = TestData.cursoDto(8).copy(
            imagen = "/media/3f2a.jpg",
            autorId = 1,
            lecciones = listOf(LeccionDto(id = 801, numero = 1, titulo = "Glaseado", video = "/media/77aa.mp4"))
        )

        val curso = dto.aCurso()

        assertEquals("http://10.0.2.2:8083/media/3f2a.jpg", curso.imagenUrl)
        assertEquals(R.drawable.receta_pasteleria, curso.imagenRes)
        assertEquals(1L, curso.autorId)
        assertEquals("http://10.0.2.2:8083/media/77aa.mp4", curso.lecciones.single().videoUrl)
        assertEquals(0, curso.lecciones.single().videoRes)
    }

    @Test
    fun `mapper - un recurso del APK no tiene URL y un curso semilla no tiene autor`() {
        val curso = TestData.cursoDto(1).aCurso()

        assertNull(curso.imagenUrl)
        assertNull(curso.autorId)
        assertNull(curso.lecciones[1].videoUrl)
        assertEquals(R.raw.video_don_saco_roto_1, curso.lecciones[1].videoRes)
        assertNull(MediaCurso.url(null))
        assertNull(MediaCurso.url("curso_gelato_orasi"))
    }

    @Test
    fun `mapper - lecciones ordenadas por modulo y luego por numero`() {
        val dto = TestData.cursoDto(1).copy(
            lecciones = listOf(
                LeccionDto(id = 104, numero = 4, titulo = "Nueva del módulo 1", modulo = 1),
                LeccionDto(id = 102, numero = 2, titulo = "Del módulo 2", modulo = 2),
                LeccionDto(id = 101, numero = 1, titulo = "Primera", modulo = 1)
            )
        )

        assertEquals(listOf(101, 104, 102), dto.aCurso().lecciones.map { it.id })
    }

    @Test
    fun `mapper - curso a borrador de edicion agrupa lecciones por modulo y guarda los valores actuales`() {
        var clave = 0L
        val borrador = TestData.cursoDto(1).aBorrador { ++clave }

        assertEquals(1, borrador.idEdicion)
        assertEquals(listOf("Fundamentos", "Técnica"), borrador.modulos.map { it.titulo })
        assertEquals(listOf(1), borrador.modulos[0].lecciones.map { it.numero })
        assertEquals(listOf(2), borrador.modulos[1].lecciones.map { it.numero })
        assertEquals("video_don_saco_roto_1", borrador.modulos[1].lecciones[0].videoActual)
        assertEquals("curso_bombones_finitos", borrador.portadaActual)
        assertEquals(setOf(EspecialidadCurso.CHOCOLATERIA, EspecialidadCurso.PASTELERIA_VITRINA), borrador.especialidades)
        assertEquals("0", borrador.precio)
        val claves = borrador.modulos.map { it.clave } + borrador.lecciones.map { it.clave }
        assertEquals("claves locales sin repetir", claves.size, claves.toSet().size)
    }

    @Test
    fun `crearCurso manda la cabecera y convierte la respuesta`() = runTest {
        val request = TestData.cursoRequest()
        coEvery { api.crear(request, 1) } returns Response.success(201, TestData.cursoDto(8).copy(autorId = 1))

        val curso = repository.crearCurso(request, 1).getOrThrow()

        assertEquals(8, curso.id)
        assertEquals(1L, curso.autorId)
        coVerify(exactly = 1) { api.crear(request, 1) }
    }

    @Test
    fun `actualizarCurso de un curso semilla como chef devuelve el mensaje del 403`() = runTest {
        coEvery { api.actualizar(2, any(), 1) } returns TestData.errorHttp(
            403, """{"status":403,"mensaje":"Los cursos de Master Martini solo los puede editar un administrador"}"""
        )

        val resultado = repository.actualizarCurso(2, TestData.cursoRequest(), 1)

        assertEquals("Los cursos de Master Martini solo los puede editar un administrador", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `eliminarCurso con 204 es exito y con inscripciones devuelve el mensaje del 409`() = runTest {
        coEvery { api.eliminar(8, 1) } returns Response.success(204, Unit)
        coEvery { api.eliminar(9, 1) } returns TestData.errorHttp(
            409, """{"status":409,"mensaje":"El curso con id 9 tiene inscripciones y no se puede eliminar"}"""
        )

        assertTrue(repository.eliminarCurso(8, 1).isSuccess)
        assertEquals(
            "El curso con id 9 tiene inscripciones y no se puede eliminar",
            repository.eliminarCurso(9, 1).exceptionOrNull()?.message
        )
    }

    @Test
    fun `obtenerCurso devuelve el DTO tal cual para editar`() = runTest {
        coEvery { api.obtener(1) } returns Response.success(TestData.cursoDto(1))

        assertEquals("curso_bombones_finitos", repository.obtenerCurso(1).getOrThrow().imagen)
    }

    @Test
    fun `subirArchivo manda la parte archivo a ms-cursos y devuelve el camino`() = runTest {
        val parte = slot<MultipartBody.Part>()
        coEvery { api.subirMedia(capture(parte), 1) } returns
            Response.success(201, MediaDto(url = "/media/p.jpg", tipo = "IMAGEN"))
        val archivo = ArchivoParaSubir("portada.jpg", "image/jpeg", 3) { ByteArrayInputStream(ByteArray(3)) }

        assertEquals("/media/p.jpg", repository.subirArchivo(archivo, 1).getOrThrow())
        assertTrue(parte.captured.headers?.get("Content-Disposition").orEmpty().contains("name=\"archivo\""))
        assertEquals("image/jpeg", parte.captured.body.contentType().toString())
    }

    // ---- Quiz (M25) ----

    @Test
    fun `obtenerPreguntas manda la cabecera y trae la respuesta correcta`() = runTest {
        val preguntas = listOf(PreguntaEditorDto(31, 1, "¿Uno?", listOf("a", "b", "c", "d"), 2))
        coEvery { api.preguntas(8, 1) } returns Response.success(preguntas)

        assertEquals(preguntas, repository.obtenerPreguntas(8, 1).getOrThrow())
    }

    @Test
    fun `guardarPreguntas con 403 devuelve el mensaje del servidor`() = runTest {
        val request = PreguntasRequest(List(3) { PreguntaRequest("¿$it?", listOf("a", "b", "c", "d"), 0) })
        coEvery { api.reemplazarPreguntas(8, request, 5) } returns
            TestData.errorHttp(403, """{"status":403,"mensaje":"Solo el autor o un administrador puede editar este curso"}""")

        val resultado = repository.guardarPreguntas(8, request, 5)

        assertEquals("Solo el autor o un administrador puede editar este curso", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `completarLeccion manda el nombre para el certificado`() = runTest {
        coEvery { api.completarLeccion(5, 102, "Valentina Soto") } returns
            Response.success(TestData.inscripcionDto(5, cursoId = 1, completadas = listOf(101, 102), terminada = true))

        assertTrue(repository.completarLeccion(5, 102, "Valentina Soto").getOrThrow().terminada)
    }
}
