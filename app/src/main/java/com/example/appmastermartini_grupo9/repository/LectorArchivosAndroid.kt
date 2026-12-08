package com.example.appmastermartini_grupo9.repository

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import com.example.appmastermartini_grupo9.model.ArchivoParaSubir
import java.io.FileNotFoundException

class LectorArchivosAndroid(private val contentResolver: ContentResolver) : LectorArchivos {

    override fun leer(uri: Uri): ArchivoParaSubir? {
        val tipo = contentResolver.getType(uri)
            ?: MimeTypeMap.getSingleton().getMimeTypeFromExtension(
                MimeTypeMap.getFileExtensionFromUrl(uri.toString()).lowercase()
            )
            ?: return null
        var nombre = uri.lastPathSegment ?: "archivo"
        var tamano = -1L
        runCatching {
            contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val iNombre = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val iTamano = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (iNombre >= 0) cursor.getString(iNombre)?.let { nombre = it }
                    if (iTamano >= 0 && !cursor.isNull(iTamano)) tamano = cursor.getLong(iTamano)
                }
            }
        }
        return ArchivoParaSubir(nombre = nombre, tipoMime = tipo, tamano = tamano) {
            contentResolver.openInputStream(uri) ?: throw FileNotFoundException("No se pudo abrir $uri")
        }
    }
}
