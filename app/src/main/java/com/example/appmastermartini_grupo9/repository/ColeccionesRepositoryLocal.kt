package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.model.CarpetaRecetas

class ColeccionesRepositoryLocal : ColeccionesRepository {

    override fun obtenerGuardadasIniciales(): Set<Int> = setOf(100, 101, 105, 108, 103)

    override fun obtenerCarpetasIniciales(): List<CarpetaRecetas> {
        return listOf(
            CarpetaRecetas(
                id = 1,
                nombre = "Vitrina Pastelería",
                recetasOficialesIds = listOf(100, 101, 109),
                esPrivada = false,
                esGrupo = false,
                actualizadoHace = "2d."
            ),
            CarpetaRecetas(
                id = 2,
                nombre = "Ideas con Ariba",
                recetasOficialesIds = listOf(105, 100, 102),
                esPrivada = false,
                esGrupo = true,
                actualizadoHace = "4d."
            ),
            CarpetaRecetas(
                id = 3,
                nombre = "Bollería & Masas",
                recetasOficialesIds = listOf(106, 103, 109),
                esPrivada = true,
                esGrupo = false,
                actualizadoHace = "1sem."
            ),
            CarpetaRecetas(
                id = 4,
                nombre = "Heladería & Café",
                recetasOficialesIds = listOf(108, 101, 100),
                esPrivada = false,
                esGrupo = false,
                actualizadoHace = "2sem."
            )
        )
    }
}
