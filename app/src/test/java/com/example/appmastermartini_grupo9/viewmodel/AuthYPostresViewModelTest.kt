package com.example.appmastermartini_grupo9.viewmodel

import com.example.appmastermartini_grupo9.MainDispatcherRule
import com.example.appmastermartini_grupo9.TestData
import com.example.appmastermartini_grupo9.repository.PostresRepository
import com.example.appmastermartini_grupo9.repository.UsuarioRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository: UsuarioRepository = mockk()
    private val viewModel = AuthViewModel(repository)

    @Test
    fun `login correcto deja al usuario autenticado`() = runTest {
        coEvery { repository.login("ana@pasteleria.cl", "secreta1") } returns Result.success(TestData.usuario())

        viewModel.login("ana@pasteleria.cl", "secreta1")

        assertEquals(7L, viewModel.uiState.value.usuarioAutenticado?.id)
        assertFalse(viewModel.uiState.value.cargando)
    }

    @Test
    fun `login incorrecto guarda el error y no autentica`() = runTest {
        coEvery { repository.login(any(), any()) } returns Result.failure(Exception("Correo o clave incorrectos"))

        viewModel.login("ana@pasteleria.cl", "mala")

        assertNull(viewModel.uiState.value.usuarioAutenticado)
        assertEquals("Correo o clave incorrectos", viewModel.uiState.value.error)
        viewModel.errorMostrado()
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun `registrar arma el request con tipo de negocio y deja el handle al servidor`() = runTest {
        coEvery { repository.registrar(any()) } returns Result.success(TestData.usuario())

        viewModel.registrar(
            "Ana", "ana@pasteleria.cl", "secreta1", "+56912345678", "12345678-5", "Heladería",
            region = "Región de Valparaíso", comuna = "Viña del Mar", direccion = "  Av. Libertad 123 "
        )

        assertTrue(viewModel.uiState.value.usuarioAutenticado != null)
        coVerify {
            repository.registrar(match {
                it.handle == null && it.tipoNegocio == "Heladería" && it.clave == "secreta1" &&
                    it.region == "Región de Valparaíso" && it.comuna == "Viña del Mar" &&
                    it.direccion == "Av. Libertad 123"
            })
        }
        viewModel.autenticacionProcesada()
        assertNull(viewModel.uiState.value.usuarioAutenticado)
    }

    @Test
    fun `registrar con correo repetido muestra error`() = runTest {
        coEvery { repository.registrar(any()) } returns Result.failure(Exception("El correo ya está registrado"))

        viewModel.registrar("Ana", "ana@pasteleria.cl", "secreta1", "", "", "Pastelería", "Región de Tarapacá", "Iquique", "Calle 1")

        assertEquals("El correo ya está registrado", viewModel.uiState.value.error)
    }

    @Test
    fun `actualizarCuenta hace PUT sin enviar clave`() = runTest {
        coEvery { repository.actualizar(7, any()) } returns Result.success(TestData.usuario())

        viewModel.actualizarCuenta(7, "Ana", "ana@pasteleria.cl", "", "Panadería")

        assertEquals("Datos guardados en el servidor", viewModel.uiState.value.mensaje)
        coVerify {
            repository.actualizar(7, match {
                it.clave == null && it.telefono == null && it.tipoNegocio == "Panadería" &&
                    it.region == null && it.comuna == null && it.direccion == null
            })
        }
    }

    @Test
    fun `actualizarCuenta envia region comuna y direccion`() = runTest {
        coEvery { repository.actualizar(7, any()) } returns Result.success(TestData.usuario())

        viewModel.actualizarCuenta(
            7, "Ana", "ana@pasteleria.cl", "", "",
            region = "Región del Biobío", comuna = "Concepción", direccion = "Barros Arana 456"
        )

        coVerify {
            repository.actualizar(7, match {
                it.region == "Región del Biobío" && it.comuna == "Concepción" && it.direccion == "Barros Arana 456"
            })
        }
    }

    @Test
    fun `actualizarCuenta con error informa el mensaje`() = runTest {
        coEvery { repository.actualizar(any(), any()) } returns Result.failure(Exception("Correo en uso"))

        viewModel.actualizarCuenta(7, "Ana", "otro@correo.cl", "", "")

        assertEquals("Correo en uso", viewModel.uiState.value.mensaje)
    }

    @Test
    fun `eliminarCuenta exitoso marca la cuenta como eliminada`() = runTest {
        coEvery { repository.eliminar(7) } returns Result.success(Unit)

        viewModel.eliminarCuenta(7)

        assertTrue(viewModel.uiState.value.cuentaEliminada)
        viewModel.mensajeMostrado()
        assertNull(viewModel.uiState.value.mensaje)
    }

    @Test
    fun `eliminarCuenta con error no marca eliminada`() = runTest {
        coEvery { repository.eliminar(7) } returns Result.failure(Exception("No existe"))

        viewModel.eliminarCuenta(7)

        assertFalse(viewModel.uiState.value.cuentaEliminada)
        assertEquals("No existe", viewModel.uiState.value.mensaje)
    }
}

class PostresViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository: PostresRepository = mockk()
    private val viewModel = PostresViewModel(repository)

    @Test
    fun `cargarPostres llena la lista desde la API externa`() = runTest {
        coEvery { repository.obtenerPostres() } returns Result.success(listOf(TestData.postre("1", "Apple Tart"), TestData.postre("2", "Brownies")))

        viewModel.cargarPostres()

        assertEquals(2, viewModel.uiState.value.postres.size)
        assertFalse(viewModel.uiState.value.cargando)
    }

    @Test
    fun `la busqueda filtra sin distinguir mayusculas`() = runTest {
        coEvery { repository.obtenerPostres() } returns Result.success(listOf(TestData.postre("1", "Apple Tart"), TestData.postre("2", "Brownies")))
        viewModel.cargarPostres()

        viewModel.onBusquedaChange("brown")

        assertEquals(listOf("Brownies"), viewModel.uiState.value.postresFiltrados.map { it.strMeal })
        viewModel.onBusquedaChange("")
        assertEquals(2, viewModel.uiState.value.postresFiltrados.size)
    }

    @Test
    fun `error de la API externa se muestra`() = runTest {
        coEvery { repository.obtenerPostres() } returns Result.failure(Exception("Sin internet"))

        viewModel.cargarPostres()

        assertEquals("Sin internet", viewModel.uiState.value.error)
    }

    @Test
    fun `ver y cerrar detalle`() = runTest {
        coEvery { repository.obtenerDetalle("52768") } returns Result.success(TestData.postre())

        viewModel.verDetalle("52768")
        assertEquals("Apple Frangipan Tart", viewModel.uiState.value.detalle?.strMeal)

        viewModel.cerrarDetalle()
        assertNull(viewModel.uiState.value.detalle)
    }

    @Test
    fun `detalle con error guarda el mensaje`() = runTest {
        coEvery { repository.obtenerDetalle(any()) } returns Result.failure(Exception("No se encontró el postre"))

        viewModel.verDetalle("0")

        assertNull(viewModel.uiState.value.detalle)
        assertFalse(viewModel.uiState.value.cargandoDetalle)
        assertEquals("No se encontró el postre", viewModel.uiState.value.error)
    }
}
