package com.example.appmastermartini_grupo9.viewmodel

import com.example.appmastermartini_grupo9.MainDispatcherRule
import com.example.appmastermartini_grupo9.TestData
import com.example.appmastermartini_grupo9.data.remote.dto.PreguntaEditorDto
import com.example.appmastermartini_grupo9.data.remote.dto.PreguntasRequest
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Sección "Quiz final" del formulario de cursos (M25). */
class EditorQuizViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private companion object {
        const val CHEF = 1L
        const val CONTENIDO = "# Objetivo\nTemplar"
    }

    private lateinit var repository: CursoRepository

    private val cursoDelChef = TestData.cursoDto(8).let { dto ->
        dto.copy(autorId = CHEF, lecciones = dto.lecciones.map { it.copy(contenido = CONTENIDO) })
    }

    private val quizGuardado = listOf(
        PreguntaEditorDto(31, 1, "¿Uno?", listOf("a", "b", "c", "d"), 0),
        PreguntaEditorDto(32, 2, "¿Dos?", listOf("a", "b", "c", "d"), 1),
        PreguntaEditorDto(33, 3, "¿Tres?", listOf("a", "b", "c", "d"), 2)
    )

    @Before
    fun setUp() {
        repository = mockk()
        coEvery { repository.obtenerCurso(8) } returns Result.success(cursoDelChef)
        coEvery { repository.obtenerPreguntas(8, CHEF) } returns Result.success(quizGuardado)
        coEvery { repository.crearCurso(any(), CHEF) } returns Result.success(cursoDelChef.aCurso())
        coEvery { repository.actualizarCurso(8, any(), CHEF) } returns Result.success(cursoDelChef.aCurso())
        coEvery { repository.guardarPreguntas(8, any(), CHEF) } returns Result.success(quizGuardado)
    }

    private fun crearViewModel() = EditorCursoViewModel(repository, LectorArchivos { null }).also { it.establecerSesion(CHEF, Rol.CHEF) }

    private fun EditorCursoViewModel.estado() = uiState.value

    private fun EditorCursoViewModel.llenarCursoNuevo() {
        nuevoCurso()
        actualizar { it.copy(titulo = "Entremets con Decor Up", resumen = "Montado estable y brillo", nivel = "Básico") }
        alternarEspecialidad(EspecialidadCurso.PASTELERIA_VITRINA)
        val modulo = estado().borrador.modulos.single()
        tituloModulo(modulo.clave, "Base")
        actualizarLeccion(modulo.lecciones.single().clave) { it.copy(titulo = "Bizcocho", contenido = CONTENIDO) }
    }

    /** Agrega [n] preguntas completas; la correcta de la pregunta i es la opción i % 4. */
    private fun EditorCursoViewModel.agregarPreguntas(n: Int) {
        repeat(n) { i ->
            agregarPregunta()
            val clave = estado().borrador.preguntas.last().clave
            enunciadoPregunta(clave, "¿Pregunta ${i + 1}?")
            listOf("A", "B", "C", "D").forEachIndexed { o, texto -> opcionPregunta(clave, o, "$texto${i + 1}") }
            marcarCorrecta(clave, i % 4)
        }
    }

    // ---- Editar el borrador ----

    @Test
    fun `agregar, escribir, marcar la correcta y quitar preguntas`() {
        val vm = crearViewModel()
        vm.llenarCursoNuevo()
        vm.agregarPreguntas(2)
        val primera = vm.estado().borrador.preguntas[0]

        assertEquals("¿Pregunta 1?", primera.enunciado)
        assertEquals(listOf("A1", "B1", "C1", "D1"), primera.opciones)
        assertEquals(0, primera.correcta)

        vm.marcarCorrecta(primera.clave, 3)
        vm.marcarCorrecta(primera.clave, 7)
        vm.opcionPregunta(primera.clave, 9, "ignorada")
        assertEquals(3, vm.estado().borrador.preguntas[0].correcta)
        assertEquals(listOf("A1", "B1", "C1", "D1"), vm.estado().borrador.preguntas[0].opciones)

        vm.quitarPregunta(primera.clave)
        assertEquals(listOf("¿Pregunta 2?"), vm.estado().borrador.preguntas.map { it.enunciado })
    }

    @Test
    fun `ordenar sube y baja preguntas y no hace nada en los bordes`() {
        val vm = crearViewModel()
        vm.llenarCursoNuevo()
        vm.agregarPreguntas(3)
        val (p1, p2, p3) = vm.estado().borrador.preguntas

        vm.moverPregunta(p3.clave, -1)
        assertEquals(listOf(p1.clave, p3.clave, p2.clave), vm.estado().borrador.preguntas.map { it.clave })
        vm.moverPregunta(p1.clave, 1)
        assertEquals(listOf(p3.clave, p1.clave, p2.clave), vm.estado().borrador.preguntas.map { it.clave })
        vm.moverPregunta(p3.clave, -1)
        vm.moverPregunta(p2.clave, 1)
        assertEquals(listOf(p3.clave, p1.clave, p2.clave), vm.estado().borrador.preguntas.map { it.clave })
    }

    // ---- Crear ----

    @Test
    fun `crear con quiz guarda el curso y despues sus preguntas en el orden de la pantalla`() {
        val quiz = slot<PreguntasRequest>()
        coEvery { repository.guardarPreguntas(8, capture(quiz), CHEF) } returns Result.success(quizGuardado)
        val vm = crearViewModel()
        vm.llenarCursoNuevo()
        vm.agregarPreguntas(3)
        vm.moverPregunta(vm.estado().borrador.preguntas[2].clave, -2)

        vm.guardar()

        coVerifyOrder {
            repository.crearCurso(any(), CHEF)
            repository.guardarPreguntas(8, any(), CHEF)
        }
        assertEquals(listOf("¿Pregunta 3?", "¿Pregunta 1?", "¿Pregunta 2?"), quiz.captured.preguntas.map { it.enunciado })
        assertEquals(listOf(2, 0, 1), quiz.captured.preguntas.map { it.respuestaCorrecta })
        assertEquals(8, vm.estado().cursoGuardadoId)
        assertNull(vm.estado().error)
        assertTrue(vm.estado().borrador.preguntas.isEmpty())
    }

    @Test
    fun `crear sin quiz no llama al endpoint de preguntas`() {
        val vm = crearViewModel()
        vm.llenarCursoNuevo()

        vm.guardar()

        coVerify(exactly = 0) { repository.guardarPreguntas(any(), any(), any()) }
        assertEquals(8, vm.estado().cursoGuardadoId)
    }

    @Test
    fun `un quiz invalido no guarda nada`() {
        val vm = crearViewModel()
        vm.llenarCursoNuevo()
        vm.agregarPreguntas(3)
        vm.marcarCorrecta(vm.estado().borrador.preguntas[1].clave, 0)
        vm.opcionPregunta(vm.estado().borrador.preguntas[1].clave, 1, "a2")

        vm.guardar()

        assertEquals("La pregunta 2 tiene opciones repetidas.", vm.estado().error)
        coVerify(exactly = 0) { repository.crearCurso(any(), any()) }
    }

    @Test
    fun `menos de tres preguntas no guarda nada`() {
        val vm = crearViewModel()
        vm.llenarCursoNuevo()
        vm.agregarPreguntas(2)

        vm.guardar()

        assertTrue(vm.estado().error!!.startsWith("El quiz necesita al menos 3 preguntas"))
        coVerify(exactly = 0) { repository.crearCurso(any(), any()) }
    }

    @Test
    fun `si falla el quiz al crear, el curso queda abierto en edicion con las preguntas escritas`() {
        coEvery { repository.guardarPreguntas(8, any(), CHEF) } returns Result.failure(Exception("Sin conexión"))
        val vm = crearViewModel()
        vm.llenarCursoNuevo()
        vm.agregarPreguntas(3)

        vm.guardar()

        assertEquals("El curso se guardó, pero el quiz no: Sin conexión", vm.estado().error)
        assertNull(vm.estado().cursoGuardadoId)
        assertNull(vm.estado().guardando)
        assertEquals(8, vm.estado().borrador.idEdicion)
        assertEquals(3, vm.estado().borrador.preguntas.size)

        // Reintentar edita el curso creado (no crea otro) y guarda el quiz.
        coEvery { repository.guardarPreguntas(8, any(), CHEF) } returns Result.success(quizGuardado)
        vm.guardar()

        coVerify(exactly = 1) { repository.crearCurso(any(), any()) }
        coVerify(exactly = 1) { repository.actualizarCurso(8, any(), CHEF) }
        assertEquals(8, vm.estado().cursoGuardadoId)
        assertTrue(vm.estado().guardadoFueEdicion)
    }

    // ---- Editar ----

    @Test
    fun `editar precarga el quiz con las respuestas correctas`() {
        val vm = crearViewModel()

        vm.editarCurso(8)

        val borrador = vm.estado().borrador
        assertTrue(borrador.teniaQuiz)
        assertEquals(listOf("¿Uno?", "¿Dos?", "¿Tres?"), borrador.preguntas.map { it.enunciado })
        assertEquals(listOf(0, 1, 2), borrador.preguntas.map { it.correcta })
    }

    @Test
    fun `si no se pueden leer las preguntas no se abre la edicion`() {
        coEvery { repository.obtenerPreguntas(8, CHEF) } returns Result.failure(Exception("Solo el autor o un administrador puede editar este curso"))
        val vm = crearViewModel()

        vm.editarCurso(8)

        assertEquals("Solo el autor o un administrador puede editar este curso", vm.estado().errorCarga)
        assertFalse(vm.estado().cargando)
    }

    @Test
    fun `editar sin cambiar el quiz no lo vuelve a mandar`() {
        val vm = crearViewModel()
        vm.editarCurso(8)
        vm.actualizar { it.copy(titulo = "Título nuevo") }

        vm.guardar()

        coVerify(exactly = 1) { repository.actualizarCurso(8, any(), CHEF) }
        coVerify(exactly = 0) { repository.guardarPreguntas(any(), any(), any()) }
        assertEquals(8, vm.estado().cursoGuardadoId)
    }

    @Test
    fun `editar cambiando la correcta manda el quiz completo`() {
        val quiz = slot<PreguntasRequest>()
        coEvery { repository.guardarPreguntas(8, capture(quiz), CHEF) } returns Result.success(quizGuardado)
        val vm = crearViewModel()
        vm.editarCurso(8)

        vm.marcarCorrecta(vm.estado().borrador.preguntas[0].clave, 3)
        vm.guardar()

        assertEquals(listOf(3, 1, 2), quiz.captured.preguntas.map { it.respuestaCorrecta })
        assertEquals(8, vm.estado().cursoGuardadoId)
    }

    @Test
    fun `un curso con quiz no puede quedarse sin preguntas`() {
        val vm = crearViewModel()
        vm.editarCurso(8)
        vm.estado().borrador.preguntas.forEach { vm.quitarPregunta(it.clave) }

        vm.guardar()

        assertEquals("Este curso ya tiene quiz: deja al menos 3 preguntas.", vm.estado().error)
        coVerify(exactly = 0) { repository.actualizarCurso(any(), any(), any()) }
    }
}
