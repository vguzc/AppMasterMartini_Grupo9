package com.example.appmastermartini_grupo9.viewmodel

import com.example.appmastermartini_grupo9.model.Rol
import com.example.appmastermartini_grupo9.repository.RecetasDescubreRepository
import com.example.appmastermartini_grupo9.repository.RecetasDescubreRepositoryLocal
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecetasDescubreViewModelTest {

    private val viewModel = RecetasDescubreViewModel()

    private fun recetas() = viewModel.uiState.value.recetas

    @Test
    fun `al iniciar carga las recetas del repositorio local`() {
        val iniciales = RecetasDescubreRepositoryLocal().obtenerRecetasIniciales()
        assertEquals(iniciales.map { it.id }, recetas().map { it.id })
        assertTrue(recetas().any { it.esOficialMartini })
    }

    @Test
    fun `usa las recetas que entrega el repositorio`() {
        val receta = RecetasDescubreRepositoryLocal().obtenerRecetasIniciales().first()
        val repo = mockk<RecetasDescubreRepository>()
        every { repo.obtenerRecetasIniciales() } returns listOf(receta)

        val vm = RecetasDescubreViewModel(repo)

        assertEquals(listOf(receta), vm.uiState.value.recetas)
    }

    @Test
    fun `publicar receta desde el borrador la agrega primero y limpia el borrador`() {
        viewModel.actualizarBorrador {
            it.copy(
                nombre = "Brownie vegano",
                categoria = "Chocolatería",
                ingredientes = "- Ariba 70%\n• OraSì avena\n",
                pasos = "Mezclar\n\nHornear",
                productosSeleccionados = setOf("Ariba Chocolate Puro")
            )
        }

        val nuevoId = viewModel.publicarRecetaDesdeBorrador(autor = "Ana", rol = Rol.CLIENTE)!!

        val receta = viewModel.obtenerRecetaPorId(nuevoId)!!
        assertEquals(nuevoId, recetas().first().id)
        assertEquals("Brownie vegano", receta.titulo)
        assertEquals("Ana", receta.autor)
        assertEquals("Preparación compartida por Ana.", receta.subtitulo)
        assertEquals(listOf("Ariba 70%", "OraSì avena"), receta.ingredientes)
        assertEquals(2, receta.pasos.size)
        assertEquals(listOf("ariba-choc"), receta.productosAsociadosIds)
        assertTrue(receta.esPropiaUsuario)
        assertEquals("", viewModel.uiState.value.borrador.nombre)

        viewModel.eliminarMiReceta(nuevoId)
        assertNull(viewModel.obtenerRecetaPorId(nuevoId))
    }

    @Test
    fun `borrador vacio usa ingredientes y pasos por defecto`() {
        viewModel.actualizarBorrador { it.copy(nombre = "Gelato", categoria = "Gelato") }
        val id = viewModel.publicarRecetaDesdeBorrador("Ana", Rol.CLIENTE)!!
        val receta = viewModel.obtenerRecetaPorId(id)!!
        assertEquals(1, receta.ingredientes.size)
        assertEquals(1, receta.pasos.size)

        viewModel.actualizarBorrador { it.copy(nombre = "Pan", categoria = "Bollería") }
        viewModel.publicarRecetaDesdeBorrador("Ana", Rol.CLIENTE)
        viewModel.actualizarBorrador { it.copy(nombre = "Torta", categoria = "Pastelería") }
        viewModel.publicarRecetaDesdeBorrador("Ana", Rol.CLIENTE)
        viewModel.actualizarBorrador { it.copy(nombre = "Bombones", categoria = "Chocolatería") }
        viewModel.publicarRecetaDesdeBorrador("Ana", Rol.CLIENTE)
        assertEquals(4, recetas().take(4).map { it.id }.toSet().size)
    }

    @Test
    fun `foto y video del borrador`() {
        viewModel.actualizarFotoBorrador(null, 0)
        assertEquals(0, viewModel.uiState.value.borrador.imagenRes)
        viewModel.actualizarBorrador { it.copy(nombre = "Sin foto") }
        val id = viewModel.publicarRecetaDesdeBorrador("Ana", Rol.CLIENTE)!!
        assertTrue(viewModel.obtenerRecetaPorId(id)!!.imagenRes != 0)

        viewModel.actualizarVideoBorrador(null)
        viewModel.limpiarVideoBorrador()
        assertNull(viewModel.uiState.value.borrador.videoUri)
        assertEquals(0, viewModel.uiState.value.borrador.videoRes)

        viewModel.actualizarBorrador { it.copy(nombre = "x") }
        viewModel.limpiarBorrador()
        assertEquals("", viewModel.uiState.value.borrador.nombre)
    }

    @Test
    fun `un invitado no puede publicar y el borrador se conserva`() {
        viewModel.actualizarBorrador { it.copy(nombre = "Brownie") }
        val antes = recetas().size

        assertNull(viewModel.publicarRecetaDesdeBorrador("Invitado", Rol.INVITADO))

        assertEquals(antes, recetas().size)
        assertEquals("Brownie", viewModel.uiState.value.borrador.nombre)
    }

    @Test
    fun `solo chef y admin publican recetas oficiales`() {
        fun publicar(rol: Rol): Boolean {
            viewModel.actualizarBorrador { it.copy(nombre = "Receta ${rol.name}", publicarComoOficial = true) }
            val id = viewModel.publicarRecetaDesdeBorrador("Autor", rol)!!
            return viewModel.obtenerRecetaPorId(id)!!.esOficialMartini
        }
        assertFalse(publicar(Rol.CLIENTE))
        assertTrue(publicar(Rol.CHEF))
        assertTrue(publicar(Rol.ADMIN))

        viewModel.actualizarBorrador { it.copy(nombre = "Normal") }
        val id = viewModel.publicarRecetaDesdeBorrador("Ana Pérez", Rol.CHEF)!!
        assertFalse(viewModel.obtenerRecetaPorId(id)!!.esOficialMartini)
    }

    @Test
    fun `eliminar receta segun el rol`() {
        val ajena = recetas().first { !it.esPropiaUsuario && !it.esOficialMartini }
        val oficial = recetas().first { it.esOficialMartini }
        val propia = recetas().first { it.esPropiaUsuario }

        assertFalse(viewModel.eliminarReceta(ajena.id, Rol.CLIENTE))
        assertFalse(viewModel.eliminarReceta(ajena.id, Rol.CHEF))
        assertFalse(viewModel.eliminarReceta(oficial.id, Rol.CHEF))
        assertFalse(viewModel.eliminarReceta(propia.id, Rol.INVITADO))
        assertFalse(viewModel.eliminarReceta(-1, Rol.ADMIN))
        assertNotNull(viewModel.obtenerRecetaPorId(ajena.id))

        assertTrue(viewModel.eliminarReceta(ajena.id, Rol.ADMIN))
        assertTrue(viewModel.eliminarReceta(propia.id, Rol.CLIENTE))
        assertNull(viewModel.obtenerRecetaPorId(ajena.id))
        assertNull(viewModel.obtenerRecetaPorId(propia.id))
        assertTrue(viewModel.eliminarReceta(oficial.id, Rol.ADMIN))
    }

    @Test
    fun `no se eliminan recetas ajenas`() {
        val ajena = recetas().first { !it.esPropiaUsuario }
        viewModel.eliminarMiReceta(ajena.id)
        assertNotNull(viewModel.obtenerRecetaPorId(ajena.id))
    }

    @Test
    fun `recetas asociadas a un producto del catalogo`() {
        val asociadas = viewModel.recetasAsociadasAProducto("ariba-choc")
        assertTrue(asociadas.isNotEmpty())
        assertTrue(asociadas.all { "ariba-choc" in it.productosAsociadosIds })
    }

    @Test
    fun `sincronizar con el usuario marca solo sus recetas como propias`() {
        viewModel.sincronizarConUsuario("don saco roto")
        assertTrue(recetas().filter { it.autor == "Don Saco Roto" }.all { it.esPropiaUsuario })
        assertTrue(recetas().filter { it.autor != "Don Saco Roto" }.none { it.esPropiaUsuario })

        viewModel.sincronizarConUsuario("")
        assertFalse(recetas().any { it.esPropiaUsuario })
    }
}
