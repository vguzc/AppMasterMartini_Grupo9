package com.example.appmastermartini_grupo9.model

import org.junit.Assert.assertEquals
import org.junit.Test

class BuscadorOpcionesTest {

    private val comunas = listOf("Las Condes", "Ñuñoa", "Peñalolén", "Providencia", "San Joaquín")

    @Test
    fun `sin texto devuelve todas`() {
        assertEquals(comunas, BuscadorOpciones.filtrar(comunas, "  "))
    }

    @Test
    fun `busca sin mayusculas ni tildes`() {
        assertEquals(listOf("Ñuñoa"), BuscadorOpciones.filtrar(comunas, "nunoa"))
        assertEquals(listOf("San Joaquín"), BuscadorOpciones.filtrar(comunas, "JOAQUIN"))
    }

    @Test
    fun `busca por parte del nombre`() {
        assertEquals(listOf("Las Condes", "Providencia"), BuscadorOpciones.filtrar(comunas, "d"))
        assertEquals(emptyList<String>(), BuscadorOpciones.filtrar(comunas, "Arica"))
    }
}
