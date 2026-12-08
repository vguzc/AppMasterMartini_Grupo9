package com.example.appmastermartini_grupo9.viewmodel

import android.net.Uri
import com.example.appmastermartini_grupo9.MainDispatcherRule
import com.example.appmastermartini_grupo9.TestData
import com.example.appmastermartini_grupo9.data.remote.dto.CursoRequest
import com.example.appmastermartini_grupo9.model.ArchivoParaSubir
import com.example.appmastermartini_grupo9.model.EspecialidadCurso
import com.example.appmastermartini_grupo9.model.Rol
import com.example.appmastermartini_grupo9.repository.CursoRepository
import com.example.appmastermartini_grupo9.repository.LectorArchivos
import com.example.appmastermartini_grupo9.repository.aCurso
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.mockk
import io.mockk.slot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.ByteArrayInputStream

class EditorCursoViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private companion object {
        const val CHEF = 1L
        const val OTRO_CHEF = 5L
        const val ADMIN = 4L
        const val CONTENIDO = "# Objetivo\nTemplar\n\n# Paso a paso\n1. Fundir"
    }

    private lateinit var repository: CursoRepository
    private val portadaUri = mockk<Uri>()
    private val videoUri = mockk<Uri>()
    private val portada = ArchivoParaSubir("portada.jpg", "image/jpeg") { ByteArrayInputStream(ByteArray(3)) }
    private val video = ArchivoParaSubir("clip.mp4", "video/mp4") { ByteArrayInputStream(ByteArray(5)) }
    private val lector = LectorArchivos { uri ->
        when (uri) {
            portadaUri -> portada
            videoUri -> video
            else -> null
        }
    }

    /** Curso del chef (autor CHEF) y curso semilla (sin autor). */
    private val cursoDelChef = conContenido(TestData.cursoDto(8).copy(autorId = CHEF, imagen = "/media/p.jpg"))
    private val cursoSemilla = conContenido(TestData.cursoDto(2))

    private fun conContenido(dto: com.example.appmastermartini_grupo9.data.remote.dto.CursoDto) =
        dto.copy(lecciones = dto.lecciones.map { it.copy(contenido = CONTENIDO) })

    @Before
    fun setUp() {
        repository = mockk()
        coEvery { repository.obtenerCurso(8) } returns Result.success(cursoDelChef)
        coEvery { repository.obtenerCurso(2) } returns Result.success(cursoSemilla)
        coEvery { repository.obtenerPreguntas(any(), any()) } returns Result.success(emptyList())
    }

    private fun crearViewModel(usuarioId: Long? = CHEF, rol: Rol = Rol.CHEF) =
        EditorCursoViewModel(repository, lector).also { it.establecerSesion(usuarioId, rol) }

    private fun EditorCursoViewModel.estado() = uiState.value

    /** Llena un curso nuevo válido con una lección (la del módulo que trae el borrador nuevo). */
    private fun EditorCursoViewModel.llenarCursoNuevo() {
        nuevoCurso()
        actualizar {
            it.copy(
                titulo = "Entremets con Decor Up",
                resumen = "Montado estable y brillo de vitrina",
                nivel = "Básico",
                precio = "4.990"
            )
        }
        alternarEspecialidad(EspecialidadCurso.PASTELERIA_VITRINA)
        val modulo = estado().borrador.modulos.single()
        tituloModulo(modulo.clave, "Base")
        actualizarLeccion(modulo.lecciones.single().clave) { it.copy(titulo = "Bizcocho", contenido = CONTENIDO) }
    }

    // ---- Crear ----

    @Test
    fun `crear con portada y video sube los archivos y despues crea el curso con sus caminos`() {
        val request = slot<CursoRequest>()
        coEvery { repository.subirArchivo(portada, CHEF) } returns Result.success("/media/p.jpg")
        coEvery { repository.subirArchivo(video, CHEF) } returns Result.success("/media/v.mp4")
        coEvery { repository.crearCurso(capture(request), CHEF) } returns Result.success(cursoDelChef.aCurso())
        val vm = crearViewModel()
        vm.llenarCursoNuevo()
        vm.elegirPortada(portadaUri)
        vm.elegirVideoLeccion(vm.estado().borrador.lecciones.single().clave, videoUri)

        vm.guardar()

        coVerifyOrder {
            repository.subirArchivo(portada, CHEF)
            repository.subirArchivo(video, CHEF)
            repository.crearCurso(any(), CHEF)
        }
        assertEquals("/media/p.jpg", request.captured.imagen)
        assertEquals("/media/v.mp4", request.captured.lecciones.single().video)
        assertEquals(4990, request.captured.precio)
        assertEquals(listOf("PASTELERIA_VITRINA"), request.captured.especialidades)
        assertEquals("Base", request.captured.modulos.single().titulo)
        assertEquals(CONTENIDO, request.captured.lecciones.single().contenido)
        assertEquals(8, vm.estado().cursoGuardadoId)
        assertFalse(vm.estado().guardadoFueEdicion)
        assertNull(vm.estado().guardando)
        assertEquals("", vm.estado().borrador.titulo)
    }

    @Test
    fun `crear sin portada ni video no sube archivos`() {
        val request = slot<CursoRequest>()
        coEvery { repository.crearCurso(capture(request), ADMIN) } returns Result.success(cursoDelChef.aCurso())
        val vm = crearViewModel(ADMIN, Rol.ADMIN)
        vm.llenarCursoNuevo()

        vm.guardar()

        coVerify(exactly = 0) { repository.subirArchivo(any(), any()) }
        assertNull(request.captured.imagen)
        assertNull(request.captured.lecciones.single().video)
    }

    @Test
    fun `si falla la subida de la portada no se crea el curso y el borrador se conserva`() {
        coEvery { repository.subirArchivo(portada, CHEF) } returns Result.failure(Exception("La imagen supera el máximo de 10 MB"))
        val vm = crearViewModel()
        vm.llenarCursoNuevo()
        vm.elegirPortada(portadaUri)

        vm.guardar()

        coVerify(exactly = 0) { repository.crearCurso(any(), any()) }
        assertEquals("La imagen supera el máximo de 10 MB", vm.estado().error)
        assertNull(vm.estado().guardando)
        assertEquals("Entremets con Decor Up", vm.estado().borrador.titulo)
    }

    @Test
    fun `video que no se puede leer muestra un mensaje y no llama al servidor`() {
        val vm = crearViewModel()
        vm.llenarCursoNuevo()
        vm.elegirVideoLeccion(vm.estado().borrador.lecciones.single().clave, mockk())

        vm.guardar()

        assertEquals(MENSAJE_ARCHIVO_ILEGIBLE, vm.estado().error)
        coVerify(exactly = 0) { repository.crearCurso(any(), any()) }
    }

    @Test
    fun `borrador invalido muestra el error del validador y no llama al servidor`() {
        val vm = crearViewModel()
        vm.nuevoCurso()

        vm.guardar()

        assertEquals("Ingresa un título de al menos 3 caracteres.", vm.estado().error)
        coVerify(exactly = 0) { repository.crearCurso(any(), any()) }
    }

    @Test
    fun `cliente, invitado o sesion sin id remoto no pueden crear cursos`() {
        listOf(CHEF to Rol.CLIENTE, null to Rol.CHEF, null to Rol.INVITADO).forEach { (id, rol) ->
            val vm = crearViewModel(id, rol)
            vm.llenarCursoNuevo()

            vm.guardar()

            assertEquals(MENSAJE_SOLO_CHEF_CREA_CURSOS, vm.estado().error)
            assertFalse(vm.estado().puedeCrear)
        }
        coVerify(exactly = 0) { repository.crearCurso(any(), any()) }
    }

    @Test
    fun `el 403 del servidor al crear se muestra y el borrador se conserva`() {
        coEvery { repository.crearCurso(any(), CHEF) } returns
            Result.failure(Exception("Solo un chef o un administrador puede crear cursos"))
        val vm = crearViewModel()
        vm.llenarCursoNuevo()

        vm.guardar()

        assertEquals("Solo un chef o un administrador puede crear cursos", vm.estado().error)
        assertNull(vm.estado().cursoGuardadoId)
        assertEquals("Entremets con Decor Up", vm.estado().borrador.titulo)
    }

    @Test
    fun `nuevoCurso conserva un curso nuevo a medias pero descarta una edicion`() {
        val vm = crearViewModel()
        vm.nuevoCurso()
        vm.actualizar { it.copy(titulo = "A medias") }

        vm.nuevoCurso()
        assertEquals("A medias", vm.estado().borrador.titulo)

        vm.editarCurso(8)
        assertTrue(vm.estado().borrador.esEdicion)
        vm.nuevoCurso()
        assertFalse(vm.estado().borrador.esEdicion)
        assertEquals("", vm.estado().borrador.titulo)
        assertEquals(1, vm.estado().borrador.modulos.single().lecciones.size)
    }

    @Test
    fun `agregar y quitar modulos y lecciones`() {
        val vm = crearViewModel()
        vm.nuevoCurso()
        vm.agregarModulo()
        val segundo = vm.estado().borrador.modulos[1]
        vm.agregarLeccion(segundo.clave)
        assertEquals(listOf(1, 2), vm.estado().borrador.modulos.map { it.lecciones.size })

        vm.quitarLeccion(vm.estado().borrador.modulos[1].lecciones[0].clave)
        assertEquals(listOf(1, 1), vm.estado().borrador.modulos.map { it.lecciones.size })

        vm.quitarModulo(vm.estado().borrador.modulos[0].clave)
        assertEquals(listOf(segundo.clave), vm.estado().borrador.modulos.map { it.clave })
    }

    // ---- Editar ----

    @Test
    fun `editar precarga el curso y guardar sin cambiar archivos conserva portada y videos`() {
        val request = slot<CursoRequest>()
        coEvery { repository.actualizarCurso(8, capture(request), CHEF) } returns Result.success(cursoDelChef.aCurso())
        val vm = crearViewModel()

        vm.editarCurso(8)
        assertFalse(vm.estado().cargando)
        assertEquals("Bombonería de Autor", vm.estado().borrador.titulo)
        vm.actualizar { it.copy(titulo = "Bombonería de Autor II") }
        vm.guardar()

        coVerify(exactly = 0) { repository.subirArchivo(any(), any()) }
        assertEquals("Bombonería de Autor II", request.captured.titulo)
        assertEquals("/media/p.jpg", request.captured.imagen)
        assertEquals(listOf(1, 2), request.captured.lecciones.map { it.numero })
        assertEquals(listOf(null, "video_don_saco_roto_1"), request.captured.lecciones.map { it.video })
        assertEquals(4.8, request.captured.rating)
        assertEquals(8, vm.estado().cursoGuardadoId)
        assertTrue(vm.estado().guardadoFueEdicion)
    }

    @Test
    fun `al editar se puede quitar el video de una leccion`() {
        val request = slot<CursoRequest>()
        coEvery { repository.actualizarCurso(8, capture(request), CHEF) } returns Result.success(cursoDelChef.aCurso())
        val vm = crearViewModel()
        vm.editarCurso(8)
        val conVideo = vm.estado().borrador.lecciones.first { it.videoActual != null }

        vm.quitarVideoLeccion(conVideo.clave)
        vm.guardar()

        assertTrue(request.captured.lecciones.all { it.video == null })
    }

    @Test
    fun `un chef no puede abrir para editar un curso semilla ni el de otro chef`() {
        val vm = crearViewModel(OTRO_CHEF, Rol.CHEF)

        vm.editarCurso(2)
        assertEquals(MENSAJE_SIN_PERMISO_CURSO, vm.estado().errorCarga)
        vm.editarCurso(8)
        assertEquals(MENSAJE_SIN_PERMISO_CURSO, vm.estado().errorCarga)

        vm.guardar()
        assertEquals(MENSAJE_SIN_PERMISO_CURSO, vm.estado().error)
        coVerify(exactly = 0) { repository.actualizarCurso(any(), any(), any()) }
    }

    @Test
    fun `el admin edita un curso semilla`() {
        coEvery { repository.actualizarCurso(2, any(), ADMIN) } returns Result.success(cursoSemilla.aCurso())
        val vm = crearViewModel(ADMIN, Rol.ADMIN)

        vm.editarCurso(2)
        assertNull(vm.estado().errorCarga)
        vm.guardar()

        coVerify(exactly = 1) { repository.actualizarCurso(2, any(), ADMIN) }
        assertEquals(2, vm.estado().cursoGuardadoId)
    }

    @Test
    fun `el 403 del servidor al editar se muestra como error`() {
        coEvery { repository.actualizarCurso(8, any(), CHEF) } returns
            Result.failure(Exception("Solo el autor o un administrador puede editar este curso"))
        val vm = crearViewModel()
        vm.editarCurso(8)

        vm.guardar()

        assertEquals("Solo el autor o un administrador puede editar este curso", vm.estado().error)
        assertTrue(vm.estado().borrador.esEdicion)
    }

    @Test
    fun `si el curso a editar no carga queda el error de carga`() {
        coEvery { repository.obtenerCurso(9) } returns Result.failure(Exception("Curso con id 9 no encontrado"))
        val vm = crearViewModel()

        vm.editarCurso(9)

        assertEquals("Curso con id 9 no encontrado", vm.estado().errorCarga)
        assertFalse(vm.estado().cargando)
    }

    @Test
    fun `cerrar una edicion la descarta`() {
        val vm = crearViewModel()
        vm.editarCurso(8)

        vm.cerrar()

        assertFalse(vm.estado().borrador.esEdicion)
    }

    // ---- Eliminar ----

    @Test
    fun `eliminar un curso propio lo borra en el servidor y avisa`() {
        coEvery { repository.eliminarCurso(8, CHEF) } returns Result.success(Unit)
        val vm = crearViewModel()
        var avisado = false

        vm.eliminarCurso(cursoDelChef.aCurso()) { avisado = true }

        assertTrue(avisado)
        assertEquals("Curso eliminado", vm.estado().mensaje)
        assertNull(vm.estado().eliminandoId)
    }

    @Test
    fun `si tiene inscripciones se muestra el 409 y no se avisa`() {
        coEvery { repository.eliminarCurso(8, CHEF) } returns
            Result.failure(Exception("El curso con id 8 tiene inscripciones y no se puede eliminar"))
        val vm = crearViewModel()
        var avisado = false

        vm.eliminarCurso(cursoDelChef.aCurso()) { avisado = true }

        assertFalse(avisado)
        assertEquals("El curso con id 8 tiene inscripciones y no se puede eliminar", vm.estado().mensaje)
        assertNull(vm.estado().eliminandoId)
    }

    @Test
    fun `un chef no puede eliminar un curso semilla y no se llama al servidor`() {
        val vm = crearViewModel()

        vm.eliminarCurso(cursoSemilla.aCurso())

        assertEquals(MENSAJE_SIN_PERMISO_CURSO, vm.estado().mensaje)
        coVerify(exactly = 0) { repository.eliminarCurso(any(), any()) }
    }

    @Test
    fun `el admin elimina un curso ajeno y el 403 del servidor se muestra`() {
        coEvery { repository.eliminarCurso(2, ADMIN) } returns Result.success(Unit)
        coEvery { repository.eliminarCurso(8, ADMIN) } returns
            Result.failure(Exception("Solo el autor o un administrador puede eliminar este curso"))
        val vm = crearViewModel(ADMIN, Rol.ADMIN)

        vm.eliminarCurso(cursoSemilla.aCurso())
        assertEquals("Curso eliminado", vm.estado().mensaje)
        vm.mensajeMostrado()
        vm.eliminarCurso(cursoDelChef.aCurso())

        assertEquals("Solo el autor o un administrador puede eliminar este curso", vm.estado().mensaje)
        assertNotNull(vm.estado().mensaje)
    }
}
