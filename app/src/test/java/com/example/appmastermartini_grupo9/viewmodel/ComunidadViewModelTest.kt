package com.example.appmastermartini_grupo9.viewmodel

import com.example.appmastermartini_grupo9.model.Rol
import com.example.appmastermartini_grupo9.repository.ComunidadRepository
import com.example.appmastermartini_grupo9.repository.ComunidadRepositoryLocal
import com.example.appmastermartini_grupo9.TestData
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ComunidadViewModelTest {

    private val viewModel = ComunidadViewModel()
    private val recetas = (100..112).map { TestData.recetaOficial(it) }

    private fun estado() = viewModel.uiState.value

    @Test
    fun `al iniciar carga publicaciones e interacciones del repositorio local`() {
        val repo = ComunidadRepositoryLocal()
        assertEquals(repo.obtenerPublicacionesIniciales().map { it.id }, estado().publicaciones.map { it.id })
        assertEquals(setOf(201), estado().postsLikeadosIds)
        assertEquals(setOf(202), estado().postsRepostedIds)
        assertEquals(setOf("201-1", "205-2"), estado().comentariosLikeadosIds)
        assertTrue(estado().postsGuardadosIds.isEmpty())
    }

    @Test
    fun `usa los datos que entrega el repositorio`() {
        val repo = mockk<ComunidadRepository>()
        every { repo.obtenerPublicacionesIniciales() } returns emptyList()
        every { repo.obtenerLikesIniciales() } returns setOf(1)
        every { repo.obtenerRepostsIniciales() } returns emptySet()
        every { repo.obtenerLikesComentariosIniciales() } returns emptySet()

        val vm = ComunidadViewModel(repo)

        assertTrue(vm.uiState.value.publicaciones.isEmpty())
        assertEquals(setOf(1), vm.uiState.value.postsLikeadosIds)
    }

    @Test
    fun `likes, reposts, guardados y likes de comentarios alternan`() {
        val postId = 205

        viewModel.toggleLikePost(postId)
        assertTrue(postId in estado().postsLikeadosIds)
        viewModel.toggleLikePost(postId)
        assertFalse(postId in estado().postsLikeadosIds)

        viewModel.toggleRepostPost(postId)
        assertTrue(postId in estado().postsRepostedIds)
        viewModel.toggleRepostPost(postId)
        assertFalse(postId in estado().postsRepostedIds)

        viewModel.toggleGuardarPost(postId)
        assertTrue(postId in estado().postsGuardadosIds)
        viewModel.toggleGuardarPost(postId)
        assertFalse(postId in estado().postsGuardadosIds)

        viewModel.toggleLikeComentario(postId, 1)
        assertTrue("205-1" in estado().comentariosLikeadosIds)
        viewModel.toggleLikeComentario(postId, 1)
        assertFalse("205-1" in estado().comentariosLikeadosIds)

        assertNotNull(viewModel.obtenerPostPorId(postId))
    }

    @Test
    fun `comentar una receta crea su hilo en comunidad y no duplica hilos`() {
        val receta = recetas.first { viewModel.obtenerHiloDeRecetaOficial(it.id) == null }

        assertTrue(viewModel.agregarComentarioAReceta(receta, "¿A qué temperatura se templa?", autor = "Ana", rol = Rol.CLIENTE))
        val hilo = viewModel.obtenerHiloDeRecetaOficial(receta.id)!!
        assertEquals(hilo.id, estado().publicaciones.first().id)
        assertEquals("Consultas y resultados: ${receta.titulo}", hilo.titulo)
        assertEquals("Ana", hilo.comentarios.last().autor)

        assertEquals(hilo.id, viewModel.obtenerOCrearHiloDeReceta(receta))
        assertFalse(viewModel.agregarComentario(hilo.id, "   ", autor = "Ana", rol = Rol.CLIENTE))
        assertEquals(1, viewModel.obtenerPostPorId(hilo.id)!!.comentarios.size)
    }

    @Test
    fun `responder un comentario guarda a quien responde`() {
        val post = viewModel.obtenerPostPorId(201)!!

        viewModel.agregarComentario(201, " Gracias ", autor = "Diego Muñoz", rol = Rol.CLIENTE, parentComentarioId = 1)

        val nuevo = viewModel.obtenerPostPorId(201)!!.comentarios.last()
        assertEquals(post.comentarios.size + 1, viewModel.obtenerPostPorId(201)!!.comentarios.size)
        assertEquals("Gracias", nuevo.texto)
        assertEquals(1, nuevo.parentComentarioId)
        assertEquals("Diego Muñoz", nuevo.autor)
    }

    @Test
    fun `publicar en el foro agrega la publicacion propia`() {
        val id = viewModel.publicarEnForoComunidad(
            tipoPublicacion = "Consulta", titulo = " Duda ", descripcion = "¿Cómo temperar?",
            productosSeleccionados = listOf("Ariba"), recetaAsociadaId = null, imagenUri = null, imagenRes = 0,
            autor = "Ana", rolAutor = "Heladería", rol = Rol.CLIENTE
        )!!
        val post = viewModel.obtenerPostPorId(id)!!
        assertEquals(id, estado().publicaciones.first().id)
        assertEquals("Duda", post.titulo)
        assertEquals("Ana", post.autor)
        assertEquals("Heladería", post.rolAutor)
        assertTrue(post.esPropiaUsuario)
    }

    @Test
    fun `un invitado no comenta, no abre hilos ni publica`() {
        val receta = recetas.first { viewModel.obtenerHiloDeRecetaOficial(it.id) == null }
        val comentariosAntes = viewModel.obtenerPostPorId(201)!!.comentarios.size
        val publicacionesAntes = estado().publicaciones.size

        assertFalse(viewModel.agregarComentario(201, "Hola", autor = "Invitado", rol = Rol.INVITADO))
        assertFalse(viewModel.agregarComentarioAReceta(receta, "Hola", autor = "Invitado", rol = Rol.INVITADO))
        assertNull(
            viewModel.publicarEnForoComunidad(
                tipoPublicacion = "Comunidad", titulo = "x", descripcion = "y", productosSeleccionados = emptyList(),
                recetaAsociadaId = null, imagenUri = null, imagenRes = 0, autor = "Invitado", rolAutor = "", rol = Rol.INVITADO
            )
        )

        assertEquals(comentariosAntes, viewModel.obtenerPostPorId(201)!!.comentarios.size)
        assertEquals(publicacionesAntes, estado().publicaciones.size)
        assertNull(viewModel.obtenerHiloDeRecetaOficial(receta.id))
    }

    @Test
    fun `solo el admin borra comentarios ajenos y se van tambien sus respuestas`() {
        viewModel.agregarComentario(201, "Respuesta", autor = "Diego", rol = Rol.CLIENTE, parentComentarioId = 1)
        val antes = viewModel.obtenerPostPorId(201)!!.comentarios.size

        assertFalse(viewModel.eliminarComentario(201, 1, Rol.CLIENTE))
        assertFalse(viewModel.eliminarComentario(201, 1, Rol.CHEF))
        assertEquals(antes, viewModel.obtenerPostPorId(201)!!.comentarios.size)

        assertTrue(viewModel.eliminarComentario(201, 1, Rol.ADMIN))
        val comentarios = viewModel.obtenerPostPorId(201)!!.comentarios
        assertTrue(comentarios.none { it.id == 1 || it.parentComentarioId == 1 })
        assertEquals(antes - 2, comentarios.size)
    }

    @Test
    fun `eliminar publicacion propia o como moderador`() {
        viewModel.sincronizarConUsuario("Valentina Soto")
        assertFalse(viewModel.eliminarPublicacion(202, Rol.CLIENTE))
        assertFalse(viewModel.eliminarPublicacion(201, Rol.INVITADO))
        assertFalse(viewModel.eliminarPublicacion(-1, Rol.ADMIN))

        assertTrue(viewModel.eliminarPublicacion(201, Rol.CLIENTE))
        assertTrue(viewModel.eliminarPublicacion(202, Rol.ADMIN))
        assertNull(viewModel.obtenerPostPorId(201))
        assertNull(viewModel.obtenerPostPorId(202))
    }

    @Test
    fun `sincronizar con el usuario marca solo sus publicaciones como propias`() {
        viewModel.sincronizarConUsuario("cristóbal vera")
        val publicaciones = estado().publicaciones
        assertTrue(publicaciones.filter { it.autor == "Cristóbal Vera" }.all { it.esPropiaUsuario })
        assertTrue(publicaciones.filter { it.autor != "Cristóbal Vera" }.none { it.esPropiaUsuario })

        viewModel.sincronizarConUsuario("")
        assertFalse(estado().publicaciones.any { it.esPropiaUsuario })
    }
}
