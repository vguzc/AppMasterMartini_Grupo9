package com.example.appmastermartini_grupo9.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appmastermartini_grupo9.model.BorradorLeccion
import com.example.appmastermartini_grupo9.model.BorradorModulo
import com.example.appmastermartini_grupo9.model.BorradorPregunta
import com.example.appmastermartini_grupo9.model.EspecialidadCurso
import com.example.appmastermartini_grupo9.model.NIVELES_CURSO
import com.example.appmastermartini_grupo9.model.OPCIONES_POR_PREGUNTA
import com.example.appmastermartini_grupo9.model.ValidadorPreguntas
import com.example.appmastermartini_grupo9.model.ValidadorQuiz
import com.example.appmastermartini_grupo9.repository.MediaCurso
import com.example.appmastermartini_grupo9.ui.components.MartiniTopHeader
import com.example.appmastermartini_grupo9.ui.components.PortadaCurso
import com.example.appmastermartini_grupo9.viewmodel.EditorCursoViewModel

/**
 * Formulario "Crear curso" / "Editar curso" (M24). Toda la lógica (validación, subida de archivos,
 * permisos) está en [EditorCursoViewModel]; esta pantalla solo muestra el borrador y avisa los cambios.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditorCursoScreen(
    editorViewModel: EditorCursoViewModel = viewModel(),
    onCerrar: () -> Unit,
    onGuardado: (cursoId: Int) -> Unit
) {
    val context = LocalContext.current
    val estado by editorViewModel.uiState.collectAsState()
    val borrador = estado.borrador
    val guardando = estado.guardando != null
    val cerrar = {
        editorViewModel.cerrar()
        onCerrar()
    }
    BackHandler(onBack = cerrar)

    estado.cursoGuardadoId?.let { id ->
        LaunchedEffect(id) {
            Toast.makeText(
                context,
                if (estado.guardadoFueEdicion) "Curso actualizado" else "¡Curso publicado! Ya está en el catálogo.",
                Toast.LENGTH_LONG
            ).show()
            editorViewModel.guardadoVisto()
            onGuardado(id)
        }
    }

    // ---- Portada (galería o cámara) y videos de lección ----
    var uriCamara by remember { mutableStateOf<Uri?>(null) }
    var leccionDelVideo by rememberSaveable { mutableStateOf<Long?>(null) }
    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) editorViewModel.elegirPortada(uri)
    }
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { exito ->
        val uri = uriCamara
        if (exito && uri != null) editorViewModel.elegirPortada(uri)
    }
    val permisoCamara = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) {
            crearUriTemporal(context).also { uriCamara = it; camara.launch(it) }
        } else {
            Toast.makeText(context, "Permiso de cámara requerido para tomar la foto", Toast.LENGTH_SHORT).show()
        }
    }
    val abrirCamara: () -> Unit = {
        val tienePermiso = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (tienePermiso) {
            crearUriTemporal(context).also { uriCamara = it; camara.launch(it) }
        } else {
            permisoCamara.launch(Manifest.permission.CAMERA)
        }
    }
    val selectorVideo = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val clave = leccionDelVideo
        if (uri != null && clave != null) editorViewModel.elegirVideoLeccion(clave, uri)
        leccionDelVideo = null
    }

    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding().imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.widthIn(max = 640.dp).fillMaxSize()
                .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            MartiniTopHeader(title = if (borrador.esEdicion) "Editar curso" else "Crear curso", onBackClick = cerrar)

            when {
                estado.cargando -> Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                estado.errorCarga != null -> Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(estado.errorCarga!!, style = MaterialTheme.typography.bodyLarge)
                    Button(onClick = cerrar) { Text("Volver") }
                }
                else -> {
                    Text(
                        "Tu curso aparecerá en el catálogo para todos. El quiz final (opcional) va al final del formulario.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Seccion("Portada")
                    PortadaCurso(
                        imagenUrl = borrador.portadaUri?.toString() ?: MediaCurso.url(borrador.portadaActual),
                        imagenRes = MediaCurso.imagenRes(borrador.portadaActual),
                        modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(20.dp)),
                        contentDescription = "Portada del curso"
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { galeria.launch("image/*") }, enabled = !guardando) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Galería")
                        }
                        OutlinedButton(onClick = abrirCamara, enabled = !guardando) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Cámara")
                        }
                    }

                    Seccion("Datos del curso")
                    Campo("Título", borrador.titulo) { v -> editorViewModel.actualizar { it.copy(titulo = v) } }
                    Campo("Resumen (aparece en el catálogo)", borrador.resumen, lineas = 2) { v ->
                        editorViewModel.actualizar { it.copy(resumen = v) }
                    }
                    Campo("Descripción detallada (opcional)", borrador.descripcion, lineas = 4) { v ->
                        editorViewModel.actualizar { it.copy(descripcion = v) }
                    }

                    Text("Especialidades", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        EspecialidadCurso.entries.forEach { e ->
                            FilterChip(
                                selected = e in borrador.especialidades,
                                onClick = { editorViewModel.alternarEspecialidad(e) },
                                label = { Text(e.etiqueta) }
                            )
                        }
                    }

                    Text("Nivel", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        (NIVELES_CURSO + listOfNotNull(borrador.nivel.takeIf { it.isNotBlank() && it !in NIVELES_CURSO }))
                            .forEach { nivel ->
                                FilterChip(
                                    selected = borrador.nivel == nivel,
                                    onClick = { editorViewModel.actualizar { it.copy(nivel = nivel) } },
                                    label = { Text(nivel) }
                                )
                            }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Campo("Duración (ej. 2h 30m)", borrador.duracion, Modifier.weight(1f)) { v ->
                            editorViewModel.actualizar { it.copy(duracion = v) }
                        }
                        Campo("Precio CLP (0 = gratis)", borrador.precio, Modifier.weight(1f), numerico = true) { v ->
                            editorViewModel.actualizar { it.copy(precio = v) }
                        }
                    }
                    Campo("Insumo clave (ej. Cobertura Ariba)", borrador.insumoClave) { v ->
                        editorViewModel.actualizar { it.copy(insumoClave = v) }
                    }

                    Seccion("Módulos y lecciones")
                    Text(
                        "Escribe cada lección con los títulos # Objetivo, # Insumos, # Paso a paso y # Errores comunes. " +
                            "Usa \"- \" para viñetas y \"1. \" para pasos numerados.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    borrador.modulos.forEachIndexed { i, modulo ->
                        TarjetaModulo(
                            numero = i + 1,
                            modulo = modulo,
                            sePuedeQuitar = borrador.modulos.size > 1,
                            habilitado = !guardando,
                            editorViewModel = editorViewModel,
                            onElegirVideo = { clave ->
                                leccionDelVideo = clave
                                selectorVideo.launch("video/mp4")
                            }
                        )
                    }
                    OutlinedButton(
                        onClick = { editorViewModel.agregarModulo() },
                        enabled = !guardando,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Agregar módulo")
                    }

                    Seccion("Quiz final")
                    Text(
                        if (borrador.preguntas.isEmpty()) {
                            "Opcional. Sin quiz, el curso termina (y entrega el certificado) al completar todas las lecciones. " +
                                "Con quiz: ${ValidadorPreguntas.MINIMO} a ${ValidadorPreguntas.MAXIMO} preguntas de " +
                                "$OPCIONES_POR_PREGUNTA opciones; se aprueba con ${ValidadorQuiz.PORCENTAJE_APROBACION}%."
                        } else {
                            "${ValidadorPreguntas.MINIMO} a ${ValidadorPreguntas.MAXIMO} preguntas de $OPCIONES_POR_PREGUNTA opciones. " +
                                "Marca la correcta con el círculo. Se aprueba con ${ValidadorQuiz.PORCENTAJE_APROBACION}%. " +
                                "Cambiar el quiz no borra el progreso ni los certificados ya entregados."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    borrador.preguntas.forEachIndexed { i, pregunta ->
                        TarjetaPregunta(
                            numero = i + 1,
                            pregunta = pregunta,
                            esPrimera = i == 0,
                            esUltima = i == borrador.preguntas.lastIndex,
                            habilitado = !guardando,
                            editorViewModel = editorViewModel
                        )
                    }
                    if (borrador.preguntas.size < ValidadorPreguntas.MAXIMO) {
                        OutlinedButton(
                            onClick = { editorViewModel.agregarPregunta() },
                            enabled = !guardando,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (borrador.preguntas.isEmpty()) "Agregar quiz" else "Agregar pregunta")
                        }
                    }

                    estado.error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                    estado.guardando?.let { paso ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Text("$paso No cierres la pantalla.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Button(
                        onClick = { editorViewModel.guardar() },
                        enabled = !guardando,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(if (borrador.esEdicion) "Guardar cambios" else "Publicar curso")
                    }
                    Spacer(Modifier.size(24.dp))
                }
            }
        }
    }
}

@Composable
private fun TarjetaModulo(
    numero: Int,
    modulo: BorradorModulo,
    sePuedeQuitar: Boolean,
    habilitado: Boolean,
    editorViewModel: EditorCursoViewModel,
    onElegirVideo: (claveLeccion: Long) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Módulo $numero",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                if (sePuedeQuitar) {
                    IconButton(onClick = { editorViewModel.quitarModulo(modulo.clave) }, enabled = habilitado) {
                        Icon(Icons.Default.Delete, contentDescription = "Quitar módulo $numero")
                    }
                }
            }
            Campo("Título del módulo", modulo.titulo) { editorViewModel.tituloModulo(modulo.clave, it) }
            modulo.lecciones.forEachIndexed { j, leccion ->
                TarjetaLeccion(
                    numero = j + 1,
                    leccion = leccion,
                    sePuedeQuitar = modulo.lecciones.size > 1,
                    habilitado = habilitado,
                    editorViewModel = editorViewModel,
                    onElegirVideo = { onElegirVideo(leccion.clave) }
                )
            }
            TextButton(onClick = { editorViewModel.agregarLeccion(modulo.clave) }, enabled = habilitado) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Agregar lección")
            }
        }
    }
}

@Composable
private fun TarjetaLeccion(
    numero: Int,
    leccion: BorradorLeccion,
    sePuedeQuitar: Boolean,
    habilitado: Boolean,
    editorViewModel: EditorCursoViewModel,
    onElegirVideo: () -> Unit
) {
    Card(shape = RoundedCornerShape(14.dp)) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Lección $numero", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                if (sePuedeQuitar) {
                    IconButton(onClick = { editorViewModel.quitarLeccion(leccion.clave) }, enabled = habilitado) {
                        Icon(Icons.Default.Delete, contentDescription = "Quitar lección $numero")
                    }
                }
            }
            Campo("Título de la lección", leccion.titulo) { v ->
                editorViewModel.actualizarLeccion(leccion.clave) { it.copy(titulo = v) }
            }
            Campo("Duración (ej. 12 mins)", leccion.duracion) { v ->
                editorViewModel.actualizarLeccion(leccion.clave) { it.copy(duracion = v) }
            }
            Campo("Contenido", leccion.contenido, lineas = 8) { v ->
                editorViewModel.actualizarLeccion(leccion.clave) { it.copy(contenido = v) }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    if (leccion.tieneVideo) Icons.Default.PlayCircle else Icons.Default.VideoLibrary,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    when {
                        leccion.videoUri != null -> "Video nuevo elegido (se sube al guardar)"
                        leccion.videoActual != null -> "Tiene video"
                        else -> "Sin video (opcional, MP4)"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onElegirVideo, enabled = habilitado) {
                    Text(if (leccion.tieneVideo) "Cambiar" else "Elegir video")
                }
                if (leccion.tieneVideo) {
                    TextButton(onClick = { editorViewModel.quitarVideoLeccion(leccion.clave) }, enabled = habilitado) {
                        Text("Quitar")
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaPregunta(
    numero: Int,
    pregunta: BorradorPregunta,
    esPrimera: Boolean,
    esUltima: Boolean,
    habilitado: Boolean,
    editorViewModel: EditorCursoViewModel
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Pregunta $numero",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { editorViewModel.moverPregunta(pregunta.clave, -1) }, enabled = habilitado && !esPrimera) {
                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Subir pregunta $numero")
                }
                IconButton(onClick = { editorViewModel.moverPregunta(pregunta.clave, 1) }, enabled = habilitado && !esUltima) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Bajar pregunta $numero")
                }
                IconButton(onClick = { editorViewModel.quitarPregunta(pregunta.clave) }, enabled = habilitado) {
                    Icon(Icons.Default.Delete, contentDescription = "Quitar pregunta $numero")
                }
            }
            Campo("Enunciado", pregunta.enunciado, lineas = 2) { editorViewModel.enunciadoPregunta(pregunta.clave, it) }
            pregunta.opciones.forEachIndexed { i, opcion ->
                val letra = ('A' + i).toString()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = pregunta.correcta == i,
                        onClick = { editorViewModel.marcarCorrecta(pregunta.clave, i) },
                        enabled = habilitado,
                        modifier = Modifier.semantics { contentDescription = "Marcar opción $letra como correcta" }
                    )
                    Campo("Opción $letra", opcion, modifier = Modifier.weight(1f)) {
                        editorViewModel.opcionPregunta(pregunta.clave, i, it)
                    }
                }
            }
            Text(
                pregunta.correcta?.let { "Correcta: opción ${'A' + it}" } ?: "Marca la opción correcta",
                style = MaterialTheme.typography.bodySmall,
                color = if (pregunta.correcta == null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun Seccion(texto: String) {
    Text(texto, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun Campo(
    etiqueta: String,
    valor: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    lineas: Int = 1,
    numerico: Boolean = false,
    onCambio: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        singleLine = lineas == 1,
        minLines = lineas,
        keyboardOptions = if (numerico) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    )
}
