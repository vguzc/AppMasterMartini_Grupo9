package com.example.appmastermartini_grupo9.viewmodel

import com.example.appmastermartini_grupo9.MainDispatcherRule
import com.example.appmastermartini_grupo9.model.CursoGastronomico
import com.example.appmastermartini_grupo9.model.EspecialidadCurso
import com.example.appmastermartini_grupo9.model.Certificado
import com.example.appmastermartini_grupo9.model.InscripcionCurso
import com.example.appmastermartini_grupo9.model.LeccionCurso
import com.example.appmastermartini_grupo9.model.Rol
import com.example.appmastermartini_grupo9.repository.CursoRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class CursosViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val cursoGratis = CursoGastronomico(
        id = 1, moduloNumero = 1, especialidades = setOf(EspecialidadCurso.CHOCOLATERIA),
        titulo = "Bombonería", nivel = "Intermedio", chef = "Chef Matteo", duracion = "1h",
        leccionesCount = 2, insumoClave = "Ariba", resumen = "Templado", imagenRes = 0,
        lecciones = listOf(
            LeccionCurso(id = 101, numero = 1, titulo = "Cacao", duracionTexto = "10 mins"),
            LeccionCurso(id = 102, numero = 2, titulo = "Templado", duracionTexto = "20 mins")
        )
    )
    private val cursoPago = cursoGratis.copy(
        id = 2, titulo = "Bollería", esGratuito = false, precioTexto = "$7.990 CLP",
        lecciones = listOf(LeccionCurso(id = 201, numero = 1, titulo = "Laminado", duracionTexto = "30 mins"))
    )

    private lateinit var repository: CursoRepository
    private lateinit var viewModel: CursosViewModel

    @Before
    fun setUp() {
        repository = mockk()
        coEvery { repository.obtenerCursos() } returns Result.success(listOf(cursoGratis, cursoPago))
        coEvery { repository.obtenerInscripciones(any()) } returns Result.success(emptyList())
        coEvery { repository.obtenerCertificados(any()) } returns Result.success(emptyList())
        viewModel = CursosViewModel(repository)
    }

    private fun estado() = viewModel.uiState.value


    @Test
    fun `mis cursos - el chef ve los suyos, el admin todos y el cliente ninguno`() {
        val delChef = cursoGratis.copy(id = 8, autorId = 3)
        coEvery { repository.obtenerCursos() } returns Result.success(listOf(cursoGratis, delChef))
        val vm = CursosViewModel(repository)

        vm.establecerUsuario(3)
        vm.establecerRol(Rol.CHEF)
        assertTrue(vm.uiState.value.puedeCrearCursos)
        assertEquals(listOf(8), vm.uiState.value.misCursos.map { it.id })
        assertTrue(vm.uiState.value.puedeEditar(delChef))
        assertFalse(vm.uiState.value.puedeEditar(cursoGratis))

        vm.establecerRol(Rol.ADMIN)
        assertEquals(listOf(1, 8), vm.uiState.value.misCursos.map { it.id })
        assertTrue(vm.uiState.value.puedeEditar(cursoGratis))

        vm.establecerRol(Rol.CLIENTE)
        assertFalse(vm.uiState.value.puedeCrearCursos)
        assertTrue(vm.uiState.value.misCursos.isEmpty())

        vm.establecerRol(Rol.CHEF)
        vm.establecerUsuario(null)
        assertFalse(vm.uiState.value.puedeCrearCursos)
        assertTrue(vm.uiState.value.misCursos.isEmpty())
    }

    @Test
    fun `al iniciar carga el catalogo del servidor como invitado`() {
        assertEquals(listOf(1, 2), estado().cursos.map { it.id })
        assertFalse(estado().cargando)
        assertNull(estado().error)
        assertNull(estado().usuarioId)
        assertTrue(estado().inscritos.isEmpty())
    }

    @Test
    fun `si el catalogo falla queda el error y reintentar lo recupera`() {
        coEvery { repository.obtenerCursos() } returns Result.failure(Exception("Sin conexión"))
        val vm = CursosViewModel(repository)
        assertEquals("Sin conexión", vm.uiState.value.error)
        assertTrue(vm.uiState.value.cursos.isEmpty())

        coEvery { repository.obtenerCursos() } returns Result.success(listOf(cursoGratis))
        vm.cargarCursos()

        assertNull(vm.uiState.value.error)
        assertEquals(1, vm.uiState.value.cursos.size)
    }

    @Test
    fun `catalogo vacio no es error`() {
        coEvery { repository.obtenerCursos() } returns Result.success(emptyList())
        val vm = CursosViewModel(repository)

        assertTrue(vm.uiState.value.cursos.isEmpty())
        assertNull(vm.uiState.value.error)
    }


    @Test
    fun `invitado que intenta inscribirse o completar recibe pedido de login`() {
        viewModel.inscribirCurso(1)
        assertTrue(estado().pedirLogin)
        viewModel.loginSolicitudAtendida()
        assertFalse(estado().pedirLogin)

        viewModel.completarLeccion(1, 101)
        assertTrue(estado().pedirLogin)

        coVerify(exactly = 0) { repository.inscribir(any(), any()) }
        coVerify(exactly = 0) { repository.completarLeccion(any(), any()) }
    }

    @Test
    fun `invitado no puede activar pro al comprar`() {
        viewModel.comprarCurso(2, activarPro = true)

        assertFalse(estado().suscritoPro)
        assertTrue(estado().pedirLogin)
    }


    @Test
    fun `al establecer el usuario carga su progreso guardado en el servidor`() {
        coEvery { repository.obtenerInscripciones(7) } returns
            Result.success(listOf(InscripcionCurso(id = 5, cursoId = 1, leccionesCompletadas = setOf(102))))

        viewModel.establecerUsuario(7)

        assertEquals(setOf(1), estado().inscritos)
        val lecciones = estado().cursos.first { it.id == 1 }.lecciones
        assertFalse(lecciones.first { it.id == 101 }.completada)
        assertTrue(lecciones.first { it.id == 102 }.completada)
    }

    @Test
    fun `cerrar sesion limpia inscripciones y progreso`() {
        coEvery { repository.obtenerInscripciones(7) } returns
            Result.success(listOf(InscripcionCurso(id = 5, cursoId = 1, leccionesCompletadas = setOf(101))))
        viewModel.establecerUsuario(7)

        viewModel.establecerUsuario(null)

        assertTrue(estado().inscritos.isEmpty())
        assertTrue(estado().cursos.flatMap { it.lecciones }.none { it.completada })
    }

    @Test
    fun `inscribir crea la inscripcion en el servidor`() {
        coEvery { repository.inscribir(1, 7) } returns Result.success(InscripcionCurso(id = 5, cursoId = 1))
        viewModel.establecerUsuario(7)

        viewModel.inscribirCurso(1)
        viewModel.inscribirCurso(1)

        assertEquals(setOf(1), estado().inscritos)
        coVerify(exactly = 1) { repository.inscribir(1, 7) }
    }

    @Test
    fun `si inscribir falla muestra el mensaje y recarga las inscripciones`() {
        coEvery { repository.inscribir(1, 7) } returns
            Result.failure(Exception("El usuario 7 ya está inscrito en el curso 1"))
        viewModel.establecerUsuario(7)

        viewModel.inscribirCurso(1)

        assertEquals("El usuario 7 ya está inscrito en el curso 1", estado().mensaje)
        coVerify(exactly = 2) { repository.obtenerInscripciones(7) }
        viewModel.mensajeMostrado()
        assertNull(estado().mensaje)
    }

    @Test
    fun `comprar con membresia pro activa pro e inscribe`() {
        coEvery { repository.inscribir(2, 7) } returns Result.success(InscripcionCurso(id = 6, cursoId = 2))
        viewModel.establecerUsuario(7)

        viewModel.comprarCurso(2, activarPro = true)

        assertTrue(estado().suscritoPro)
        assertTrue(2 in estado().inscritos)
    }

    @Test
    fun `completar leccion sin inscripcion previa primero inscribe y luego completa`() {
        coEvery { repository.inscribir(1, 7) } returns Result.success(InscripcionCurso(id = 5, cursoId = 1))
        coEvery { repository.completarLeccion(5, 101) } returns
            Result.success(InscripcionCurso(id = 5, cursoId = 1, leccionesCompletadas = setOf(101)))
        viewModel.establecerUsuario(7)

        viewModel.completarLeccion(cursoId = 1, leccionId = 101)

        coVerifyOrder {
            repository.inscribir(1, 7)
            repository.completarLeccion(5, 101)
        }
        assertTrue(estado().cursos.first { it.id == 1 }.lecciones.first { it.id == 101 }.completada)
        assertNull(estado().mensaje)
    }

    @Test
    fun `completar la ultima leccion avisa que termino el curso`() {
        coEvery { repository.obtenerInscripciones(7) } returns
            Result.success(listOf(InscripcionCurso(id = 5, cursoId = 1, leccionesCompletadas = setOf(101))))
        coEvery { repository.completarLeccion(5, 102) } returns Result.success(
            InscripcionCurso(id = 5, cursoId = 1, leccionesCompletadas = setOf(101, 102), terminada = true)
        )
        viewModel.establecerUsuario(7)

        viewModel.completarLeccion(cursoId = 1, leccionId = 102)

        assertEquals("¡Felicitaciones! Terminaste el curso.", estado().mensaje)
        assertTrue(estado().inscripciones.getValue(1).terminada)
        assertTrue(estado().cursos.first { it.id == 1 }.lecciones.all { it.completada })
    }

    @Test
    fun `curso sin quiz - la ultima leccion manda el nombre y muestra la felicitacion con el certificado`() {
        val certificado = Certificado("MM-ABCD-EFGH", 7, "Valentina Soto", 1, "Bombonería de Autor", "Chef", 3, "2026-12-07T10:00:00")
        coEvery { repository.obtenerInscripciones(7) } returns
            Result.success(listOf(InscripcionCurso(id = 5, cursoId = 1, leccionesCompletadas = setOf(101))))
        coEvery { repository.completarLeccion(5, 102, "Valentina Soto") } returns Result.success(
            InscripcionCurso(id = 5, cursoId = 1, leccionesCompletadas = setOf(101, 102), terminada = true)
        )
        viewModel.establecerUsuario(7)
        viewModel.establecerNombre("Valentina Soto")
        coEvery { repository.obtenerCertificados(7) } returns Result.success(listOf(certificado))

        viewModel.completarLeccion(cursoId = 1, leccionId = 102)

        coVerify { repository.completarLeccion(5, 102, "Valentina Soto") }
        assertEquals(certificado, estado().certificadoNuevo)
        assertEquals(listOf(certificado), estado().certificados)
        assertEquals("¡Felicitaciones! Terminaste el curso.", estado().mensaje)
    }

    @Test
    fun `curso con quiz - la ultima leccion no muestra felicitacion`() {
        coEvery { repository.obtenerInscripciones(7) } returns
            Result.success(listOf(InscripcionCurso(id = 5, cursoId = 1, leccionesCompletadas = setOf(101))))
        coEvery { repository.completarLeccion(5, 102) } returns Result.success(
            InscripcionCurso(id = 5, cursoId = 1, leccionesCompletadas = setOf(101, 102), quizDisponible = true)
        )
        viewModel.establecerUsuario(7)

        viewModel.completarLeccion(cursoId = 1, leccionId = 102)

        assertNull(estado().certificadoNuevo)
        assertEquals(CursosViewModel.MENSAJE_QUIZ_DISPONIBLE, estado().mensaje)
    }

    @Test
    fun `completar una leccion ya completada no llama al servidor`() {
        coEvery { repository.obtenerInscripciones(7) } returns
            Result.success(listOf(InscripcionCurso(id = 5, cursoId = 1, leccionesCompletadas = setOf(101))))
        viewModel.establecerUsuario(7)

        viewModel.completarLeccion(cursoId = 1, leccionId = 101)

        coVerify(exactly = 0) { repository.completarLeccion(any(), any()) }
    }

    @Test
    fun `si completar falla se muestra el mensaje y no se marca`() {
        coEvery { repository.obtenerInscripciones(7) } returns
            Result.success(listOf(InscripcionCurso(id = 5, cursoId = 1)))
        coEvery { repository.completarLeccion(5, 101) } returns Result.failure(Exception("Sin conexión"))
        viewModel.establecerUsuario(7)

        viewModel.completarLeccion(cursoId = 1, leccionId = 101)

        assertEquals("Sin conexión", estado().mensaje)
        assertFalse(estado().cursos.first { it.id == 1 }.lecciones.first { it.id == 101 }.completada)
    }


    @Test
    fun `suscripcion pro se activa, se desactiva y se cancela`() {
        viewModel.toggleSuscripcionPro()
        assertTrue(estado().suscritoPro)
        viewModel.toggleSuscripcionPro()
        assertFalse(estado().suscritoPro)

        viewModel.toggleSuscripcionPro()
        viewModel.cancelarSuscripcionPro()
        assertFalse(estado().suscritoPro)
    }
}
