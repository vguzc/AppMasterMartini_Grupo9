package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.TestData
import com.example.appmastermartini_grupo9.data.remote.RecetaApiService
import com.example.appmastermartini_grupo9.data.remote.dto.RecetaDto
import com.example.appmastermartini_grupo9.data.remote.dto.RecetaRequest
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class RecetaRepositoryTest {

    private lateinit var api: RecetaApiService
    private lateinit var repository: RecetaRepositoryRemoto

    private val request = RecetaRequest(
        titulo = "Croissant Maxime", descripcion = "", categoria = "Bollería", porciones = 12,
        tiempoMinutos = 240, dificultad = "Avanzada", ingredientes = "Harina", pasos = "Laminar",
        productoMartini = "Maxime"
    )

    @Before
    fun setUp() {
        api = mockk()
        repository = RecetaRepositoryRemoto(api)
    }

    @Test
    fun `obtenerRecetas devuelve la lista cuando el servidor responde 200`() = runTest {
        val lista = listOf(TestData.receta(1), TestData.receta(2))
        coEvery { api.listar(null) } returns Response.success(lista)

        val resultado = repository.obtenerRecetas()

        assertTrue(resultado.isSuccess)
        assertEquals(2, resultado.getOrNull()?.size)
    }

    @Test
    fun `obtenerRecetas envia la categoria como filtro`() = runTest {
        coEvery { api.listar("Gelato") } returns Response.success(emptyList())

        repository.obtenerRecetas("Gelato")

        coVerify(exactly = 1) { api.listar("Gelato") }
    }

    @Test
    fun `sin conexion devuelve mensaje amigable`() = runTest {
        coEvery { api.listar(any()) } throws IOException("timeout")

        val resultado = repository.obtenerRecetas()

        assertTrue(resultado.isFailure)
        assertEquals(MENSAJE_SIN_CONEXION, resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `obtenerReceta con id inexistente devuelve el mensaje del backend`() = runTest {
        coEvery { api.obtener(99) } returns TestData.errorHttp(404, """{"status":404,"mensaje":"Receta con id 99 no encontrada"}""")

        val resultado = repository.obtenerReceta(99)

        assertEquals("Receta con id 99 no encontrada", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `crearReceta devuelve la receta creada con id`() = runTest {
        coEvery { api.crear(request, 7) } returns Response.success(201, TestData.receta(10, "Croissant Maxime"))

        val resultado = repository.crearReceta(request, 7)

        assertEquals(10L, resultado.getOrNull()?.id)
        coVerify(exactly = 1) { api.crear(request, 7) }
    }

    @Test
    fun `crearReceta con error de validacion junta los mensajes por campo`() = runTest {
        coEvery { api.crear(any(), any()) } returns TestData.errorHttp(
            400, """{"status":400,"mensaje":"Datos inválidos","errores":{"titulo":"El título es obligatorio"}}"""
        )

        val resultado = repository.crearReceta(request, 7)

        assertEquals("El título es obligatorio", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `actualizarReceta llama PUT con el id correcto`() = runTest {
        coEvery { api.actualizar(5, request, 7) } returns Response.success(TestData.receta(5))

        val resultado = repository.actualizarReceta(5, request, 7)

        assertTrue(resultado.isSuccess)
        coVerify { api.actualizar(5, request, 7) }
    }

    @Test
    fun `eliminarReceta exitosa con 204 sin cuerpo`() = runTest {
        coEvery { api.eliminar(3, 4) } returns Response.success(204, Unit)

        assertTrue(repository.eliminarReceta(3, 4).isSuccess)
        coVerify(exactly = 1) { api.eliminar(3, 4) }
    }

    @Test
    fun `eliminarReceta ajena devuelve el mensaje del 403`() = runTest {
        coEvery { api.eliminar(3, 7) } returns TestData.errorHttp(
            403, """{"status":403,"mensaje":"Solo el autor o un administrador puede eliminar esta receta"}"""
        )

        val resultado = repository.eliminarReceta(3, 7)

        assertEquals("Solo el autor o un administrador puede eliminar esta receta", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `eliminarReceta inexistente falla`() = runTest {
        coEvery { api.eliminar(3, 4) } returns TestData.errorHttp(404, """{"status":404,"mensaje":"No existe"}""")

        assertEquals("No existe", repository.eliminarReceta(3, 4).exceptionOrNull()?.message)
    }

    @Test
    fun `eliminarReceta sin conexion falla con mensaje amigable`() = runTest {
        coEvery { api.eliminar(any(), any()) } throws IOException()

        assertEquals(MENSAJE_SIN_CONEXION, repository.eliminarReceta(1, 4).exceptionOrNull()?.message)
    }

    @Test
    fun `error sin JSON muestra el codigo HTTP`() = runTest {
        coEvery { api.listar(any()) } returns TestData.errorHttp<List<RecetaDto>>(500, "Internal error")

        assertEquals("Error del servidor (código 500)", repository.obtenerRecetas().exceptionOrNull()?.message)
    }

    @Test
    fun `excepcion inesperada se convierte en failure`() = runTest {
        coEvery { api.listar(any()) } throws IllegalStateException("algo raro")

        assertEquals("algo raro", repository.obtenerRecetas().exceptionOrNull()?.message)
    }
}
