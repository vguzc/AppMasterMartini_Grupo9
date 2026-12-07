package com.example.appmastermartini_grupo9.repository

import android.content.Context
import com.example.appmastermartini_grupo9.model.Region
import com.google.gson.Gson

/** Lee las regiones y comunas de `assets/regiones_comunas.json` (se lee una sola vez). */
class RegionesRepositoryLocal(
    private val leerJson: () -> String
) : RegionesRepository {

    private val datos: List<Region> by lazy {
        Gson().fromJson(leerJson(), ArchivoRegiones::class.java).regiones
    }

    override fun regiones(): List<Region> = datos

    override fun comunasDe(region: String): List<String> =
        datos.firstOrNull { it.nombre == region }?.comunas.orEmpty()

    private data class ArchivoRegiones(val regiones: List<Region>)

    companion object {
        const val ARCHIVO = "regiones_comunas.json"

        fun desdeAssets(context: Context): RegionesRepositoryLocal {
            val appContext = context.applicationContext
            return RegionesRepositoryLocal {
                appContext.assets.open(ARCHIVO).bufferedReader(Charsets.UTF_8).use { it.readText() }
            }
        }
    }
}
