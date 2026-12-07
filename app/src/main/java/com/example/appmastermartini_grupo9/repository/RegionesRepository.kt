package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.model.Region

interface RegionesRepository {
    fun regiones(): List<Region>

    /** Comunas de la región, en orden alfabético; vacía si la región no existe. */
    fun comunasDe(region: String): List<String>
}
