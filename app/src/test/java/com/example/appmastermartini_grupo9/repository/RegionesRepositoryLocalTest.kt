package com.example.appmastermartini_grupo9.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class RegionesRepositoryLocalTest {

    // Las pruebas unitarias corren con el módulo app/ como carpeta de trabajo.
    private val repository = RegionesRepositoryLocal {
        File("src/main/assets/${RegionesRepositoryLocal.ARCHIVO}").readText(Charsets.UTF_8)
    }

    @Test
    fun `el json trae las 16 regiones y 346 comunas`() {
        assertEquals(16, repository.regiones().size)
        assertEquals(346, repository.regiones().sumOf { it.comunas.size })
    }

    @Test
    fun `las regiones van de norte a sur`() {
        val nombres = repository.regiones().map { it.nombre }
        assertEquals("Región de Arica y Parinacota", nombres.first())
        assertEquals("Región de Magallanes y de la Antártica Chilena", nombres.last())
    }

    @Test
    fun `comuna de ejemplo esta en su region y no en otra`() {
        assertTrue("Providencia" in repository.comunasDe("Región Metropolitana de Santiago"))
        assertTrue("Chillán" in repository.comunasDe("Región de Ñuble"))
        assertTrue("Providencia" !in repository.comunasDe("Región de Valparaíso"))
        assertEquals(52, repository.comunasDe("Región Metropolitana de Santiago").size)
    }

    @Test
    fun `region inexistente no tiene comunas`() {
        assertTrue(repository.comunasDe("Región Inventada").isEmpty())
        assertTrue(repository.comunasDe("").isEmpty())
    }

    @Test
    fun `ninguna comuna se repite dentro de una region y caben en la base`() {
        repository.regiones().forEach { region ->
            assertEquals(region.nombre, region.comunas.size, region.comunas.toSet().size)
            assertTrue(region.nombre.length <= 60)
            assertTrue(region.comunas.all { it.length <= 60 })
        }
    }
}
