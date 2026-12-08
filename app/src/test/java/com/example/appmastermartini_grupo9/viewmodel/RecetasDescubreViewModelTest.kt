package com.example.appmastermartini_grupo9.viewmodel

import android.net.Uri
import com.example.appmastermartini_grupo9.MainDispatcherRule
import com.example.appmastermartini_grupo9.R
import com.example.appmastermartini_grupo9.TestData
import com.example.appmastermartini_grupo9.data.remote.dto.RecetaRequest
import com.example.appmastermartini_grupo9.model.ArchivoParaSubir
import com.example.appmastermartini_grupo9.model.Rol
import com.example.appmastermartini_grupo9.repository.LectorArchivos
import com.example.appmastermartini_grupo9.repository.RecetaRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.ByteArrayInputStream

class RecetasDescubreViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: RecetaRepository
    private val fotoUri = mockk<Uri>()
    private val videoUri = mockk<Uri>()
    private val foto = ArchivoParaSubir("foto.jpg", "image/jpeg") { ByteArrayInputStream(ByteArray(3)) }
    private val video = ArchivoParaSubir("clip.mp4", "video/mp4") { ByteArrayInputStream(ByteArray(5)) }
    private val lector = LectorArchivos { uri ->
        when (uri) {
            fotoUri -> foto
            videoUri -> video
            else -> null
        }
    }

    private companion object {
        const val USUARIO = 7L
        const val OTRO = 8L
    }

    /** Del chef (USUARIO), de otro cliente (OTRO) y una semilla oficial sin autor. */
    private val semilla = listOf(
        TestData.receta(110, "Mousse del chef", autorId = USUARIO, imagen = "/media/a.jpg", video = "/media/b.mp4"),
        TestData.receta(111, "Brownie de otro", autorId = OTRO),
        TestData.receta(100, "Torta Bianca", oficial = true, imagen = "receta_ricette_hero")
            .copy(productos = listOf("ariba-choc", "decor-up"), recetaDelDia = true)
    )

    @Before
    fun setUp() {
        repository = mockk()
        coEvery { repository.obtenerRecetas(any()) } returns Result.success(semilla)
    }

    private fun crearViewModel(usuarioId: Long? = USUARIO, rol: Rol = Rol.CLIENTE) =
        RecetasDescubreViewModel(repository, lectorArchivos = lector).also { it.establecerSesion(usuarioId, rol) }

    private fun RecetasDescubreViewModel.llenarBorrador() = actualizarBorrador {
        it.copy(
            nombre = "Tartaleta Caravella",
            descripcion = "Masa sablée y crema de avellanas",
            tiempo = "40'",
            porciones = "8",
            ingredientes = "Harina\nCaravella",
            pasos = "Hornear\nRellenar",
            productosSeleccionados = setOf("Caravella Avellana y Cacao")
        )
    }

    // ---- Carga ----

    @Test
    fun `al iniciar carga las recetas de ms-recetas y marca las propias`() {
        val vm = crearViewModel()

        val estado = vm.uiState.value
        assertEquals(listOf(110, 111, 100), estado.recetas.map { it.id })
        assertFalse(estado.cargando)
        assertNull(estado.error)
        assertTrue(vm.obtenerRecetaPorId(110)!!.esPropiaUsuario)
        assertFalse(vm.obtenerRecetaPorId(111)!!.esPropiaUsuario)
        assertTrue(vm.obtenerRecetaPorId(100)!!.esRecetaDelDia)
    }

    @Test
    fun `error al cargar guarda el mensaje y reintentar vuelve a pedir`() {
        coEvery { repository.obtenerRecetas(any()) } returns Result.failure(Exception("Servidor apagado"))
        val vm = crearViewModel()

        assertEquals("Servidor apagado", vm.uiState.value.error)
        assertTrue(vm.uiState.value.recetas.isEmpty())
        assertFalse(vm.uiState.value.cargando)

        coEvery { repository.obtenerRecetas(any()) } returns Result.success(semilla)
        vm.cargarRecetas()

        assertNull(vm.uiState.value.error)
        assertEquals(3, vm.uiState.value.recetas.size)
        coVerify(exactly = 2) { repository.obtenerRecetas(any()) }
    }

    @Test
    fun `servidor sin recetas deja la lista vacia sin error`() {
        coEvery { repository.obtenerRecetas(any()) } returns Result.success(emptyList())
        val vm = crearViewModel()

        assertTrue(vm.uiState.value.recetas.isEmpty())
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun `cambiar la sesion recalcula las recetas propias sin volver a pedir`() {
        val vm = crearViewModel()

        vm.establecerSesion(OTRO, Rol.CLIENTE)

        assertFalse(vm.obtenerRecetaPorId(110)!!.esPropiaUsuario)
        assertTrue(vm.obtenerRecetaPorId(111)!!.esPropiaUsuario)
        coVerify(exactly = 1) { repository.obtenerRecetas(any()) }
    }

    @Test
    fun `recetas asociadas a un producto del catalogo salen de productos`() {
        val vm = crearViewModel()

        assertEquals(listOf(110, 111, 100), vm.recetasAsociadasAProducto("ariba-choc").map { it.id })
        assertEquals(listOf(100), vm.recetasAsociadasAProducto("decor-up").map { it.id })
    }

    // ---- Publicar ----

    @Test
    fun `publicar con foto y video sube los dos archivos y despues crea la receta con sus caminos`() {
        val request = slot<RecetaRequest>()
        coEvery { repository.subirArchivo(foto, USUARIO) } returns Result.success("/media/f.jpg")
        coEvery { repository.subirArchivo(video, USUARIO) } returns Result.success("/media/v.mp4")
        val creada = TestData.receta(112, "Tartaleta Caravella", autorId = USUARIO)
        coEvery { repository.crearReceta(capture(request), USUARIO) } returns Result.success(creada)
        val vm = crearViewModel(rol = Rol.CHEF)
        // Después de guardar, el ViewModel vuelve a pedir la lista: el servidor ya la incluye.
        coEvery { repository.obtenerRecetas(any()) } returns Result.success(listOf(creada) + semilla)
        vm.llenarBorrador()
        vm.actualizarFotoBorrador(fotoUri, R.drawable.receta_cioccolato)
        vm.actualizarVideoBorrador(videoUri)

        vm.publicarBorrador()

        coVerifyOrder {
            repository.subirArchivo(foto, USUARIO)
            repository.subirArchivo(video, USUARIO)
            repository.crearReceta(any(), USUARIO)
        }
        assertEquals("/media/f.jpg", request.captured.imagen)
        assertEquals("/media/v.mp4", request.captured.video)
        assertEquals(listOf("caravella-cream"), request.captured.productos)
        assertEquals(40, request.captured.tiempoMinutos)
        assertEquals(8, request.captured.porciones)
        val estado = vm.uiState.value
        assertEquals(112, estado.recetaPublicadaId)
        assertFalse(estado.publicadaFueEdicion)
        assertNull(estado.publicando)
        assertEquals("", estado.borrador.nombre)
        assertTrue(vm.obtenerRecetaPorId(112)!!.esPropiaUsuario)
    }

    @Test
    fun `publicar con una portada del APK manda su nombre y no sube archivos`() {
        val request = slot<RecetaRequest>()
        coEvery { repository.crearReceta(capture(request), USUARIO) } returns Result.success(TestData.receta(112))
        val vm = crearViewModel()
        vm.llenarBorrador()
        vm.actualizarFotoBorrador(null, R.drawable.receta_gelato)

        vm.publicarBorrador()

        assertEquals("receta_gelato", request.captured.imagen)
        assertNull(request.captured.video)
        coVerify(exactly = 0) { repository.subirArchivo(any(), any()) }
    }

    @Test
    fun `si falla la subida del video no se crea la receta y el borrador se conserva`() {
        coEvery { repository.subirArchivo(video, USUARIO) } returns Result.failure(Exception("El archivo supera 100 MB"))
        val vm = crearViewModel()
        vm.llenarBorrador()
        vm.actualizarVideoBorrador(videoUri)

        vm.publicarBorrador()

        coVerify(exactly = 0) { repository.crearReceta(any(), any()) }
        assertEquals("El archivo supera 100 MB", vm.uiState.value.errorPublicacion)
        assertNull(vm.uiState.value.publicando)
        assertEquals("Tartaleta Caravella", vm.uiState.value.borrador.nombre)
    }

    @Test
    fun `archivo que no se puede leer muestra un mensaje y no llama al servidor`() {
        val vm = crearViewModel()
        vm.llenarBorrador()
        vm.actualizarFotoBorrador(mockk(), 0)

        vm.publicarBorrador()

        assertEquals(MENSAJE_ARCHIVO_ILEGIBLE, vm.uiState.value.errorPublicacion)
        coVerify(exactly = 0) { repository.subirArchivo(any(), any()) }
        coVerify(exactly = 0) { repository.crearReceta(any(), any()) }
    }

    @Test
    fun `error del servidor al crear se muestra y el borrador se conserva`() {
        coEvery { repository.crearReceta(any(), any()) } returns Result.failure(Exception("El título es obligatorio"))
        val vm = crearViewModel()
        vm.llenarBorrador()

        vm.publicarBorrador()

        assertEquals("El título es obligatorio", vm.uiState.value.errorPublicacion)
        assertNull(vm.uiState.value.recetaPublicadaId)
        assertEquals("Tartaleta Caravella", vm.uiState.value.borrador.nombre)
    }

    @Test
    fun `borrador invalido no llama al servidor`() {
        val vm = crearViewModel()
        vm.actualizarBorrador { it.copy(nombre = "ab") }

        vm.publicarBorrador()

        assertEquals("Ingresa un nombre descriptivo para la receta.", vm.uiState.value.errorPublicacion)
        coVerify(exactly = 0) { repository.crearReceta(any(), any()) }
    }

    @Test
    fun `invitado o sesion sin id remoto no publica`() {
        listOf(crearViewModel(null, Rol.CLIENTE), crearViewModel(USUARIO, Rol.INVITADO)).forEach { vm ->
            vm.llenarBorrador()
            vm.publicarBorrador()

            assertEquals(MENSAJE_INICIA_SESION_RECETA, vm.uiState.value.errorPublicacion)
            assertFalse(vm.uiState.value.puedePublicar)
        }
        coVerify(exactly = 0) { repository.crearReceta(any(), any()) }
    }

    // ---- Editar ----

    @Test
    fun `editar precarga el formulario y guardar sin cambiar archivos conserva imagen y video`() {
        val request = slot<RecetaRequest>()
        val editada = TestData.receta(110, "Mousse editada", autorId = USUARIO)
        coEvery { repository.actualizarReceta(110, capture(request), USUARIO) } returns Result.success(editada)
        val vm = crearViewModel()
        coEvery { repository.obtenerRecetas(any()) } returns Result.success(listOf(editada) + semilla.drop(1))

        assertTrue(vm.editarReceta(110))
        val borrador = vm.uiState.value.borrador
        assertEquals(110, borrador.idEdicion)
        assertEquals("Mousse del chef", borrador.nombre)
        assertEquals("90'", borrador.tiempo)
        assertEquals("20", borrador.porciones)
        assertEquals(setOf("Ariba Chocolate Puro"), borrador.productosSeleccionados)

        vm.actualizarBorrador { it.copy(nombre = "Mousse editada") }
        vm.publicarBorrador()

        assertEquals("/media/a.jpg", request.captured.imagen)
        assertEquals("/media/b.mp4", request.captured.video)
        assertEquals("Mousse editada", request.captured.titulo)
        assertEquals("Avanzada", request.captured.dificultad)
        assertEquals(110, vm.uiState.value.recetaPublicadaId)
        assertTrue(vm.uiState.value.publicadaFueEdicion)
        assertEquals("Mousse editada", vm.obtenerRecetaPorId(110)!!.titulo)
        coVerify(exactly = 0) { repository.crearReceta(any(), any()) }
    }

    @Test
    fun `al editar se puede quitar el video`() {
        val request = slot<RecetaRequest>()
        coEvery { repository.actualizarReceta(110, capture(request), USUARIO) } returns Result.success(TestData.receta(110))
        val vm = crearViewModel()
        vm.editarReceta(110)

        vm.limpiarVideoBorrador()
        vm.publicarBorrador()

        assertNull(request.captured.video)
        assertEquals("/media/a.jpg", request.captured.imagen)
    }

    @Test
    fun `cliente no puede editar una receta ajena`() {
        val vm = crearViewModel()

        assertFalse(vm.editarReceta(111))
        assertEquals(MENSAJE_SIN_PERMISO_RECETA, vm.uiState.value.mensaje)
        assertFalse(vm.uiState.value.borrador.esEdicion)
    }

    @Test
    fun `limpiarSiEsEdicion descarta una edicion pero conserva un borrador nuevo`() {
        val vm = crearViewModel()
        vm.llenarBorrador()
        vm.limpiarSiEsEdicion()
        assertEquals("Tartaleta Caravella", vm.uiState.value.borrador.nombre)

        vm.editarReceta(110)
        vm.limpiarSiEsEdicion()
        assertFalse(vm.uiState.value.borrador.esEdicion)
        assertEquals("", vm.uiState.value.borrador.nombre)
    }

    // ---- Eliminar ----

    @Test
    fun `eliminar una receta propia la borra en el servidor y avisa`() {
        coEvery { repository.eliminarReceta(110, USUARIO) } returns Result.success(Unit)
        val vm = crearViewModel()
        var avisado = false

        vm.eliminarReceta(110) { avisado = true }

        assertTrue(avisado)
        assertNull(vm.obtenerRecetaPorId(110))
        assertEquals("Receta eliminada", vm.uiState.value.mensaje)
    }

    @Test
    fun `cliente no puede eliminar una receta ajena y no se llama al servidor`() {
        val vm = crearViewModel(rol = Rol.CLIENTE)
        var avisado = false

        vm.eliminarReceta(100) { avisado = true }

        assertFalse(avisado)
        assertEquals(MENSAJE_SIN_PERMISO_RECETA, vm.uiState.value.mensaje)
        coVerify(exactly = 0) { repository.eliminarReceta(any(), any()) }
        assertTrue(vm.uiState.value.recetas.any { it.id == 100 })
    }

    @Test
    fun `chef no puede eliminar la receta oficial de otro`() {
        val vm = crearViewModel(rol = Rol.CHEF)

        assertFalse(vm.uiState.value.puedeEliminar(vm.obtenerRecetaPorId(100)!!))
        vm.eliminarReceta(100)

        coVerify(exactly = 0) { repository.eliminarReceta(any(), any()) }
    }

    @Test
    fun `admin elimina una receta oficial ajena`() {
        coEvery { repository.eliminarReceta(100, OTRO) } returns Result.success(Unit)
        val vm = crearViewModel(OTRO, Rol.ADMIN)

        vm.eliminarReceta(100)

        assertNull(vm.obtenerRecetaPorId(100))
        coVerify(exactly = 1) { repository.eliminarReceta(100, OTRO) }
    }

    @Test
    fun `si el servidor responde 403 se muestra su mensaje y la receta se queda`() {
        coEvery { repository.eliminarReceta(110, USUARIO) } returns
            Result.failure(Exception("Solo el autor o un administrador puede eliminar esta receta"))
        val vm = crearViewModel()
        var avisado = false

        vm.eliminarReceta(110) { avisado = true }

        assertFalse(avisado)
        assertEquals("Solo el autor o un administrador puede eliminar esta receta", vm.uiState.value.mensaje)
        assertTrue(vm.uiState.value.recetas.any { it.id == 110 })

        vm.mensajeMostrado()
        assertNull(vm.uiState.value.mensaje)
    }

    @Test
    fun `invitado no puede eliminar ni siquiera sin id`() {
        val vm = crearViewModel(null, Rol.ADMIN)

        vm.eliminarReceta(110)

        assertEquals(MENSAJE_SIN_PERMISO_RECETA, vm.uiState.value.mensaje)
        coVerify(exactly = 0) { repository.eliminarReceta(any(), any()) }
    }
}
