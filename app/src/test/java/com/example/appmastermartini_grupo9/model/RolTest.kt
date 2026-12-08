package com.example.appmastermartini_grupo9.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RolTest {

    private fun permisos(rol: Rol) = listOf(
        rol.puedeComentar,
        rol.puedePublicar,
        rol.puedePublicarRecetaOficial,
        rol.puedeModerar,
        rol.puedeEliminarComentariosAjenos,
        rol.puedeCambiarRoles
    )

    @Test
    fun `invitado solo lee`() {
        assertEquals(listOf(false, false, false, false, false, false), permisos(Rol.INVITADO))
    }

    @Test
    fun `cliente comenta y publica`() {
        assertEquals(listOf(true, true, false, false, false, false), permisos(Rol.CLIENTE))
    }

    @Test
    fun `chef ademas publica recetas oficiales`() {
        assertEquals(listOf(true, true, true, false, false, false), permisos(Rol.CHEF))
    }

    @Test
    fun `admin ademas modera y cambia roles`() {
        assertEquals(listOf(true, true, true, true, true, true), permisos(Rol.ADMIN))
    }

    @Test
    fun `cada rol tiene permisos distintos`() {
        assertEquals(4, Rol.entries.map { permisos(it) }.toSet().size)
    }

    @Test
    fun `editar y eliminar receta segun rol x propia o ajena`() {
        // rol, propia, permitido (decisión M16: el autor con sesión o un ADMIN)
        val tabla = listOf(
            Triple(Rol.INVITADO, true, false),
            Triple(Rol.INVITADO, false, false),
            Triple(Rol.CLIENTE, true, true),
            Triple(Rol.CLIENTE, false, false),
            Triple(Rol.CHEF, true, true),
            Triple(Rol.CHEF, false, false),
            Triple(Rol.ADMIN, true, true),
            Triple(Rol.ADMIN, false, true)
        )
        tabla.forEach { (rol, propia, esperado) ->
            assertEquals("editar $rol propia=$propia", esperado, rol.puedeEditarReceta(propia))
            assertEquals("eliminar $rol propia=$propia", esperado, rol.puedeEliminarReceta(propia))
        }
    }

    @Test
    fun `crear cursos solo chef y admin`() {
        assertEquals(listOf(Rol.CHEF, Rol.ADMIN), Rol.entries.filter { it.puedeCrearCursos })
    }

    @Test
    fun `editar o eliminar curso - autor con sesion o admin`() {
        val tabla = listOf(
            Triple(Rol.INVITADO, true, false),
            Triple(Rol.INVITADO, false, false),
            Triple(Rol.CLIENTE, true, true),
            Triple(Rol.CLIENTE, false, false),
            Triple(Rol.CHEF, true, true),
            Triple(Rol.CHEF, false, false),
            Triple(Rol.ADMIN, true, true),
            Triple(Rol.ADMIN, false, true)
        )
        tabla.forEach { (rol, propio, esperado) ->
            assertEquals("curso $rol propio=$propio", esperado, rol.puedeEditarCurso(propio))
        }
    }

    @Test
    fun `desde texto del servidor`() {
        assertEquals(Rol.CLIENTE, Rol.desdeTexto("CLIENTE"))
        assertEquals(Rol.CHEF, Rol.desdeTexto("chef"))
        assertEquals(Rol.ADMIN, Rol.desdeTexto(" ADMIN "))
    }

    @Test
    fun `texto nulo o desconocido es cliente, nunca mas privilegios`() {
        assertEquals(Rol.CLIENTE, Rol.desdeTexto(null))
        assertEquals(Rol.CLIENTE, Rol.desdeTexto(""))
        assertEquals(Rol.CLIENTE, Rol.desdeTexto("JEFE"))
        assertEquals(Rol.CLIENTE, Rol.desdeTexto("INVITADO"))
    }

    @Test
    fun `roles asignables y etiquetas`() {
        assertEquals(listOf(Rol.CLIENTE, Rol.CHEF, Rol.ADMIN), Rol.asignables)
        assertEquals("Administrador", Rol.ADMIN.etiqueta)
    }
}
