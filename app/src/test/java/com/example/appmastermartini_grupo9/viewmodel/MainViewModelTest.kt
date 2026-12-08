package com.example.appmastermartini_grupo9.viewmodel

import com.example.appmastermartini_grupo9.MainDispatcherRule
import com.example.appmastermartini_grupo9.model.Rol
import com.example.appmastermartini_grupo9.navigation.NavigationEvent
import com.example.appmastermartini_grupo9.navigation.Screen
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val viewModel = MainViewModel()

    @Test
    fun `al iniciar hay catalogo y no hay sesion`() {
        assertEquals(5, viewModel.catalogoProductos.size)
        assertFalse(viewModel.sesionActiva.value)
        assertNull(viewModel.propietarioContenido.value)
    }

    @Test
    fun `iniciar sesion guarda los datos del usuario y el id remoto`() {
        viewModel.iniciarSesionConDatos("Ana Pastelera", "ana@pasteleria.cl", "@ana", especialidad = "Heladería", rol = Rol.CHEF)
        viewModel.establecerUsuarioRemoto(7)

        assertTrue(viewModel.sesionActiva.value)
        assertEquals("ana", viewModel.handleUsuario.value)
        assertEquals("Heladería", viewModel.especialidadUsuario.value)
        assertEquals(Rol.CHEF, viewModel.rol.value)
        assertEquals(7L, viewModel.usuarioIdRemoto.value)
        assertEquals("Ana Pastelera", viewModel.propietarioContenido.value)

        viewModel.cerrarSesion()
        assertFalse(viewModel.sesionActiva.value)
        assertNull(viewModel.usuarioIdRemoto.value)
        assertEquals("", viewModel.propietarioContenido.value)
        assertEquals(Rol.INVITADO, viewModel.rol.value)
    }

    @Test
    fun `iniciar sesion sin datos usa valores por defecto`() {
        viewModel.iniciarSesionConDatos("", "")

        assertEquals("Valentina Soto", viewModel.nombreUsuario.value)
        assertEquals("valentinasoto", viewModel.handleUsuario.value)
        assertEquals("Pastelería Artesanal • Providencia", viewModel.especialidadUsuario.value)
        assertEquals(Rol.CLIENTE, viewModel.rol.value)
    }

    @Test
    fun `invitado, registro, edicion y eliminacion de cuenta`() {
        viewModel.entrarComoInvitado()
        assertEquals("Invitado", viewModel.nombreUsuario.value)
        assertEquals("Modo Invitado", viewModel.especialidadUsuario.value)
        assertEquals(Rol.INVITADO, viewModel.rol.value)
        assertEquals("", viewModel.propietarioContenido.value)

        viewModel.registrarNuevoUsuario("Carlos Morales", "", "carlos@pan.cl", "+56911112222", "Panadería")
        assertEquals("carlosmorales", viewModel.handleUsuario.value)
        assertEquals("Panadería", viewModel.especialidadUsuario.value)
        assertEquals(Rol.CLIENTE, viewModel.rol.value)
        assertEquals("Carlos Morales", viewModel.propietarioContenido.value)

        viewModel.actualizarDatosCuenta("Carlos M", "nuevo@pan.cl", "+56933334444", "Bollería")
        assertEquals("nuevo@pan.cl", viewModel.correoUsuario.value)
        assertEquals("+56933334444", viewModel.telefonoUsuario.value)
        assertEquals("Carlos M", viewModel.propietarioContenido.value)

        viewModel.eliminarCuentaUsuario()
        assertFalse(viewModel.sesionActiva.value)
        assertEquals("Cuenta sin iniciar", viewModel.especialidadUsuario.value)
        assertEquals(Rol.INVITADO, viewModel.rol.value)
        assertEquals("", viewModel.propietarioContenido.value)
    }

    @Test
    fun `editar cuenta con campos vacios conserva los datos`() {
        viewModel.iniciarSesionConDatos("Ana", "ana@pasteleria.cl", especialidad = "Heladería", rol = Rol.ADMIN)

        viewModel.actualizarDatosCuenta("", "", "", "")

        assertEquals("Ana", viewModel.nombreUsuario.value)
        assertEquals("ana@pasteleria.cl", viewModel.correoUsuario.value)
        assertEquals("Heladería", viewModel.especialidadUsuario.value)
        assertEquals(Rol.ADMIN, viewModel.rol.value)
    }

    @Test
    fun `sin sesion el rol es invitado y una sesion nunca queda como invitado`() {
        assertEquals(Rol.INVITADO, viewModel.rol.value)

        viewModel.iniciarSesionConDatos("Ana", "ana@pasteleria.cl", rol = Rol.INVITADO)
        assertEquals(Rol.CLIENTE, viewModel.rol.value)

        viewModel.entrarComoInvitado()
        viewModel.actualizarDatosCuenta("Luis", "", "", "")
        assertEquals(Rol.CLIENTE, viewModel.rol.value)

        viewModel.iniciarSesionConDatos("Ana", "ana@pasteleria.cl", rol = Rol.CHEF)
        viewModel.actualizarDatosCuenta("Ana P", "", "", "")
        assertEquals(Rol.CHEF, viewModel.rol.value)
    }

    @Test
    fun `producto destacado y modo de creacion`() {
        viewModel.abrirProductoEnCatalogo("ariba-choc")
        assertEquals("ariba-choc", viewModel.productoDestacadoId.value)
        viewModel.limpiarProductoDestacado()
        assertNull(viewModel.productoDestacadoId.value)

        viewModel.abrirCrearConModo("foro")
        assertEquals("foro", viewModel.modoCreacionInicial.value)
        viewModel.limpiarModoCreacionInicial()
        assertNull(viewModel.modoCreacionInicial.value)

        viewModel.abrirCrearConModo("receta")
        viewModel.navigateTo(Screen.CrearReceta)
        assertNull(viewModel.modoCreacionInicial.value)
        viewModel.abrirCrearConModo("receta")
        viewModel.navigateBottomTab(Screen.CrearReceta)
        assertNull(viewModel.modoCreacionInicial.value)
    }

    @Test
    fun `navegacion emite eventos para la Activity`() = runTest {
        val eventos = mutableListOf<NavigationEvent>()
        val job = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.navigationEvents.collect { eventos.add(it) }
        }

        viewModel.navigateTo(Screen.PostresMundo)
        viewModel.navigateBottomTab(Screen.Profile)
        viewModel.navigateBottomTab(Screen.CrearReceta)
        viewModel.navigateBack()
        viewModel.navigateUp()

        assertEquals(5, eventos.size)
        val pestana = eventos[1] as NavigationEvent.NavigateTo
        assertEquals(Screen.Home, pestana.popUpToRoute)
        assertTrue(pestana.singleTop)
        assertTrue(eventos[3] is NavigationEvent.PopBackStack)
        assertTrue(eventos[4] is NavigationEvent.NavigateUp)
        job.cancel()
    }
}
