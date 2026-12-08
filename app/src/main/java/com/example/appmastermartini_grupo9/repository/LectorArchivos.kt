package com.example.appmastermartini_grupo9.repository

import android.net.Uri
import com.example.appmastermartini_grupo9.model.ArchivoParaSubir

/** Convierte la foto o el video elegido (`content://`, `file://`) en un archivo para subir. */
fun interface LectorArchivos {
    /** null si el archivo no se puede abrir. */
    fun leer(uri: Uri): ArchivoParaSubir?
}
