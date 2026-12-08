package com.example.appmastermartini_grupo9.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage

/**
 * Portada de un curso (M24): la URL de una imagen subida a ms-cursos si la hay (con [imagenRes]
 * mientras carga o si falla) o el recurso del APK de los cursos semilla.
 */
@Composable
fun PortadaCurso(
    imagenUrl: String?,
    @DrawableRes imagenRes: Int,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    if (imagenUrl != null) {
        val respaldo = painterResource(imagenRes)
        AsyncImage(
            model = imagenUrl,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            placeholder = respaldo,
            error = respaldo,
            modifier = modifier
        )
    } else {
        Image(
            painter = painterResource(imagenRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}
