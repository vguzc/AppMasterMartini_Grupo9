package com.example.appmastermartini_grupo9.viewmodel

import com.example.appmastermartini_grupo9.MainDispatcherRule
import com.example.appmastermartini_grupo9.TestData
import com.example.appmastermartini_grupo9.data.remote.dto.RecetaDto
import com.example.appmastermartini_grupo9.model.Rol
import com.example.appmastermartini_grupo9.repository.RecetaRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class RecetasRemotasViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: RecetaRepository
    private lateinit var viewModel: RecetasRemotasViewModel

    @Before
    fun setUp() {
        repository = mockk()
        viewModel = RecetasRemotasViewModel(repository)
        viewModel.establecerSesion(USUARIO, Rol.CLIENTE)
    }

    private companion object {
        const val USUARIO = 7L
        const val OTRO = 8L
    }

    private fun cargar(vararg recetas: RecetaDto) {
        coEvery { repository.obtenerRecetas(any()) } returns Result.success(recetas.toList())
        viewModel.cargarRecetas()
    }

    private fun llenarFormularioValido() = viewModel.onFormularioChange {
        it.copy(
            titulo = "Mousse de chocolate",
            porciones = "8",
            tiempoMinutos = "45",
            ingredientes = "Ariba 70%\nDecor Up",
            pasos = "Fundir\nMontar"
        )
    }

    @Test
    fun `cargarRecetas exitoso llena la lista y quita el estado de carga`() = runTest {
        coEvery { repository.obtenerRecetas(null) } returns Result.success(listOf(TestData.receta(1), TestData.receta(2)))

        viewModel.cargarRecetas()

        val estado = viewModel.uiState.value
        assertEquals(2, estado.recetas.size)
        assertFalse(estado.cargando)
        assertNull(estado.error)
    }

    @Test
    fun `cargarRecetas con error guarda el mensaje`() = runTest {
        coEvery { repository.obtenerRecetas(any()) } returns Result.failure(Exception("Servidor apagado"))

        viewModel.cargarRecetas()

        assertEquals("Servidor apagado", viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.cargando)
    }

    @Test
    fun `filtrarPorCategoria guarda el filtro y consulta con esa categoria`() = runTest {
        coEvery { repository.obtenerRecetas("Gelato") } returns Result.success(listOf(TestData.receta(categoria = "Gelato")))

        viewModel.filtrarPorCategoria("Gelato")

        assertEquals("Gelato", viewModel.uiState.value.categoriaFiltro)
        coVerify { repository.obtenerRecetas("Gelato") }
    }

    @Test
    fun `guardar con formulario invalido NO llama al servidor y muestra errores`() = runTest {
        viewModel.nuevoFormulario()

        viewModel.guardarReceta()

        val errores = viewModel.uiState.value.formulario.errores
        assertTrue(errores.containsKey("titulo"))
        assertTrue(errores.containsKey("ingredientes"))
        coVerify(exactly = 0) { repository.crearReceta(any(), any()) }
    }

    @Test
    fun `guardar receta nueva hace POST, marca exito y recarga la lista`() = runTest {
        coEvery { repository.crearReceta(any(), any()) } returns Result.success(TestData.receta(10))
        coEvery { repository.obtenerRecetas(any()) } returns Result.success(listOf(TestData.receta(10)))
        viewModel.nuevoFormulario()
        llenarFormularioValido()

        viewModel.guardarReceta()

        val estado = viewModel.uiState.value
        assertTrue(estado.guardadoExitoso)
        assertEquals("Receta publicada en el servidor", estado.mensaje)
        assertEquals(1, estado.recetas.size)
        coVerify { repository.crearReceta(match { it.titulo == "Mousse de chocolate" && it.porciones == 8 }, USUARIO) }
    }

    @Test
    fun `editar receta existente hace PUT con su id`() = runTest {
        val propia = TestData.receta(5, autorId = USUARIO)
        cargar(propia)
        coEvery { repository.actualizarReceta(5, any(), any()) } returns Result.success(propia)
        viewModel.editarReceta(propia)

        viewModel.guardarReceta()

        assertEquals("Receta actualizada", viewModel.uiState.value.mensaje)
        coVerify { repository.actualizarReceta(5, any(), USUARIO) }
        coVerify(exactly = 0) { repository.crearReceta(any(), any()) }
    }

    @Test
    fun `si el servidor rechaza el guardado se informa el error y no se cierra el formulario`() = runTest {
        coEvery { repository.crearReceta(any(), any()) } returns Result.failure(Exception("Sin conexión"))
        llenarFormularioValido()

        viewModel.guardarReceta()

        assertFalse(viewModel.uiState.value.guardadoExitoso)
        assertFalse(viewModel.uiState.value.guardando)
        assertEquals("Sin conexión", viewModel.uiState.value.mensaje)
    }

    @Test
    fun `eliminarReceta propia manda el usuario y la quita de la lista`() = runTest {
        cargar(TestData.receta(1, autorId = USUARIO), TestData.receta(2))
        coEvery { repository.eliminarReceta(1, USUARIO) } returns Result.success(Unit)

        viewModel.eliminarReceta(1)

        assertEquals(listOf(2L), viewModel.uiState.value.recetas.map { it.id })
        assertEquals("Receta eliminada", viewModel.uiState.value.mensaje)
        coVerify(exactly = 1) { repository.eliminarReceta(1, USUARIO) }
    }

    @Test
    fun `eliminarReceta ajena sin permiso NO llama al servidor`() = runTest {
        cargar(TestData.receta(1, autorId = OTRO, oficial = true))

        viewModel.eliminarReceta(1)

        coVerify(exactly = 0) { repository.eliminarReceta(any(), any()) }
        assertEquals(1, viewModel.uiState.value.recetas.size)
        assertEquals(MENSAJE_SIN_PERMISO_RECETA, viewModel.uiState.value.mensaje)
    }

    @Test
    fun `invitado o sin id remoto no elimina ni crea`() = runTest {
        cargar(TestData.receta(1, autorId = USUARIO))
        viewModel.establecerSesion(null, Rol.INVITADO)
        llenarFormularioValido()

        viewModel.eliminarReceta(1)
        viewModel.guardarReceta()

        assertFalse(viewModel.uiState.value.puedeCrear)
        coVerify(exactly = 0) { repository.eliminarReceta(any(), any()) }
        coVerify(exactly = 0) { repository.crearReceta(any(), any()) }
    }

    @Test
    fun `admin elimina recetas ajenas y oficiales`() = runTest {
        cargar(TestData.receta(1, autorId = OTRO, oficial = true))
        viewModel.establecerSesion(4, Rol.ADMIN)
        coEvery { repository.eliminarReceta(1, 4) } returns Result.success(Unit)

        viewModel.eliminarReceta(1)

        coVerify(exactly = 1) { repository.eliminarReceta(1, 4) }
        assertTrue(viewModel.uiState.value.recetas.isEmpty())
    }

    @Test
    fun `editar receta ajena como chef NO llama al servidor`() = runTest {
        val ajena = TestData.receta(5, autorId = OTRO)
        cargar(ajena)
        viewModel.establecerSesion(USUARIO, Rol.CHEF)
        viewModel.editarReceta(ajena)

        viewModel.guardarReceta()

        coVerify(exactly = 0) { repository.actualizarReceta(any(), any(), any()) }
        assertEquals(MENSAJE_SIN_PERMISO_RECETA, viewModel.uiState.value.mensaje)
    }

    @Test
    fun `un 403 del servidor se muestra como mensaje`() = runTest {
        cargar(TestData.receta(1, autorId = USUARIO))
        coEvery { repository.eliminarReceta(1, USUARIO) } returns
            Result.failure(Exception("Solo el autor o un administrador puede eliminar esta receta"))

        viewModel.eliminarReceta(1)

        assertEquals("Solo el autor o un administrador puede eliminar esta receta", viewModel.uiState.value.mensaje)
        assertEquals(1, viewModel.uiState.value.recetas.size)
    }

    @Test
    fun `permisos visibles segun rol y autor`() = runTest {
        val propia = TestData.receta(1, autorId = USUARIO)
        val ajena = TestData.receta(2, autorId = OTRO)
        val estado = viewModel.uiState.value

        assertTrue(estado.puedeCrear)
        assertTrue(estado.puedeEditar(propia))
        assertTrue(estado.puedeEliminar(propia))
        assertFalse(estado.puedeEditar(ajena))
        assertFalse(estado.puedeEliminar(ajena))

        viewModel.establecerSesion(4, Rol.ADMIN)
        assertTrue(viewModel.uiState.value.puedeEliminar(ajena))
        assertTrue(viewModel.uiState.value.puedeEditar(ajena))
    }

    @Test
    fun `eliminarReceta con error mantiene la lista`() = runTest {
        cargar(TestData.receta(1, autorId = USUARIO))
        coEvery { repository.eliminarReceta(1, USUARIO) } returns Result.failure(Exception("No existe"))

        viewModel.eliminarReceta(1)

        assertEquals(1, viewModel.uiState.value.recetas.size)
        assertEquals("No existe", viewModel.uiState.value.mensaje)
    }

    @Test
    fun `cambiar un campo borra los errores y los avisos se pueden limpiar`() = runTest {
        viewModel.validarFormulario()
        assertTrue(viewModel.uiState.value.formulario.errores.isNotEmpty())

        viewModel.onFormularioChange { it.copy(titulo = "Nuevo") }
        assertTrue(viewModel.uiState.value.formulario.errores.isEmpty())

        viewModel.eliminarReceta(1)
        assertEquals(MENSAJE_SIN_PERMISO_RECETA, viewModel.uiState.value.mensaje)
        viewModel.mensajeMostrado()
        viewModel.cierreFormularioProcesado()
        assertNull(viewModel.uiState.value.mensaje)
        assertFalse(viewModel.uiState.value.guardadoExitoso)
    }
}
