package com.example.appmastermartini_grupo9.model

enum class Rol(val etiqueta: String) {
    INVITADO("Invitado"),
    CLIENTE("Cliente"),
    CHEF("Chef"),
    ADMIN("Administrador");

    val puedeComentar: Boolean get() = this != INVITADO

    val puedePublicar: Boolean get() = this != INVITADO

    val puedePublicarRecetaOficial: Boolean get() = this == CHEF || this == ADMIN

    val puedeModerar: Boolean get() = this == ADMIN

    val puedeCambiarRoles: Boolean get() = this == ADMIN

    /** Autor con sesión o ADMIN (decisión M16; el admin también puede con recetas oficiales). */
    fun puedeEditarReceta(esPropia: Boolean): Boolean = (esPropia && this != INVITADO) || this == ADMIN

    fun puedeEliminarReceta(esPropia: Boolean): Boolean = puedeEditarReceta(esPropia)

    val puedeEliminarComentariosAjenos: Boolean get() = puedeModerar

    /** Crear cursos: CHEF o ADMIN (M17). */
    val puedeCrearCursos: Boolean get() = this == CHEF || this == ADMIN

    /**
     * Editar o eliminar un curso: su autor o un ADMIN, como ms-cursos (M17). Un curso sin autor
     * (semilla de Master Martini) nunca es propio: solo el ADMIN.
     */
    fun puedeEditarCurso(esPropio: Boolean): Boolean = (esPropio && this != INVITADO) || this == ADMIN

    companion object {
        val asignables: List<Rol> = listOf(CLIENTE, CHEF, ADMIN)

        fun desdeTexto(texto: String?): Rol =
            asignables.find { it.name.equals(texto?.trim(), ignoreCase = true) } ?: CLIENTE
    }
}
