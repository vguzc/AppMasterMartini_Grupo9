package com.example.appmastermartini_grupo9.viewmodel

import com.example.appmastermartini_grupo9.MainDispatcherRule
import com.example.appmastermartini_grupo9.TestData
import com.example.appmastermartini_grupo9.model.Region
import com.example.appmastermartini_grupo9.model.ValidadorAuth
import com.example.appmastermartini_grupo9.repository.RegionesRepository
import com.example.appmastermartini_grupo9.repository.UsuarioRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DireccionViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val metropolitana = Region("Región Metropolitana de Santiago", listOf("Providencia", "Santiago"))
    private val valparaiso = Region("Región de Valparaíso", listOf("Valparaíso", "Viña del Mar"))

    private val regiones = object : RegionesRepository {
        override fun regiones() = listOf(metropolitana, valparaiso)
        override fun comunasDe(region: String) =
            regiones().firstOrNull { it.nombre == region }?.comunas.orEmpty()
    }
    private val usuarios: UsuarioRepository = mockk()
    private val viewModel = DireccionViewModel(regiones, usuarios)

    private val estado get() = viewModel.uiState.value

    @Test
    fun `parte con las regiones y sin comunas`() {
        assertEquals(listOf(metropolitana.nombre, valparaiso.nombre), estado.regiones)
        assertTrue(estado.comunasDisponibles.isEmpty())
    }

    @Test
    fun `elegir region filtra las comunas y cambiarla vacia la comuna`() {
        viewModel.onRegionChange(metropolitana.nombre)
        assertEquals(listOf("Providencia", "Santiago"), estado.comunasDisponibles)
        viewModel.onComunaChange("Providencia")

        viewModel.onRegionChange(valparaiso.nombre)

        assertEquals("", estado.comuna)
        assertEquals(listOf("Valparaíso", "Viña del Mar"), estado.comunasDisponibles)
    }

    @Test
    fun `elegir la misma region conserva la comuna`() {
        viewModel.onRegionChange(metropolitana.nombre)
        viewModel.onComunaChange("Santiago")

        viewModel.onRegionChange(metropolitana.nombre)

        assertEquals("Santiago", estado.comuna)
    }

    @Test
    fun `validar marca region comuna y calle faltantes`() {
        assertFalse(viewModel.validar())
        assertEquals(
            setOf(ValidadorAuth.REGION, ValidadorAuth.COMUNA, ValidadorAuth.DIRECCION),
            estado.errores.keys
        )

        viewModel.onRegionChange(metropolitana.nombre)
        assertFalse(estado.errores.containsKey(ValidadorAuth.REGION))
    }

    @Test
    fun `validar acepta una direccion completa`() {
        viewModel.onRegionChange(valparaiso.nombre)
        viewModel.onComunaChange("Viña del Mar")
        viewModel.onDireccionChange("Av. Libertad 123")

        assertTrue(viewModel.validar())
        assertTrue(estado.errores.isEmpty())
    }

    @Test
    fun `en el perfil una direccion vacia es valida pero una a medias no`() {
        assertTrue(viewModel.validar(obligatoria = false))

        viewModel.onRegionChange(valparaiso.nombre)
        assertFalse(viewModel.validar(obligatoria = false))
        assertEquals("Elige tu comuna", estado.errores[ValidadorAuth.COMUNA])
    }

    @Test
    fun `mostrarErrores deja solo los de direccion`() {
        viewModel.mostrarErrores(
            mapOf(ValidadorAuth.NOMBRE to "x", ValidadorAuth.COMUNA to "Elige tu comuna")
        )

        assertEquals(mapOf(ValidadorAuth.COMUNA to "Elige tu comuna"), estado.errores)
    }

    @Test
    fun `cargarDeUsuario llena la direccion guardada y sus comunas`() = runTest {
        coEvery { usuarios.obtenerUsuario(7) } returns Result.success(
            TestData.usuario().copy(region = valparaiso.nombre, comuna = "Viña del Mar", direccion = "Av. Libertad 123")
        )

        viewModel.cargarDeUsuario(7)

        assertEquals(valparaiso.nombre, estado.region)
        assertEquals("Viña del Mar", estado.comuna)
        assertEquals("Av. Libertad 123", estado.direccion)
        assertEquals(valparaiso.comunas, estado.comunasDisponibles)
    }

    @Test
    fun `cargarDeUsuario de un usuario antiguo deja todo vacio`() = runTest {
        coEvery { usuarios.obtenerUsuario(7) } returns Result.success(TestData.usuario())

        viewModel.cargarDeUsuario(7)

        assertTrue(estado.estaVacia)
    }
}
