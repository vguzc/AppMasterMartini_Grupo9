package com.example.appmastermartini_grupo9.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appmastermartini_grupo9.ui.components.EstadoError
import com.example.appmastermartini_grupo9.model.BloqueLeccion
import com.example.appmastermartini_grupo9.model.CursoGastronomico
import com.example.appmastermartini_grupo9.model.EspecialidadCurso
import com.example.appmastermartini_grupo9.model.InscripcionCurso
import com.example.appmastermartini_grupo9.model.LeccionCurso
import com.example.appmastermartini_grupo9.model.QuizEnCurso
import com.example.appmastermartini_grupo9.model.Rol
import com.example.appmastermartini_grupo9.model.ValidadorQuiz
import com.example.appmastermartini_grupo9.model.bloquesLeccion
import com.example.appmastermartini_grupo9.navigation.Screen
import com.example.appmastermartini_grupo9.ui.components.MartiniTopHeader
import com.example.appmastermartini_grupo9.ui.components.MartiniVideoPlayer
import com.example.appmastermartini_grupo9.ui.components.PortadaCurso
import com.example.appmastermartini_grupo9.ui.theme.MartiniGoldAccent
import com.example.appmastermartini_grupo9.ui.theme.MartiniWhite
import com.example.appmastermartini_grupo9.viewmodel.CursosViewModel
import com.example.appmastermartini_grupo9.viewmodel.MainViewModel
import kotlinx.coroutines.flow.first
import java.text.Normalizer
import java.util.Locale

@Composable
fun CursosScreen(
    mainViewModel: MainViewModel = viewModel(),
    cursosViewModel: CursosViewModel = viewModel(),
    onCrearCurso: () -> Unit = {},
    onEditarCurso: (Int) -> Unit = {},
    onEliminarCurso: (CursoGastronomico) -> Unit = {},
    eliminandoCursoId: Int? = null
) {
    val estado by cursosViewModel.uiState.collectAsState()
    val cursos = estado.cursos
    val inscritos = estado.inscritos
    val suscritoPro = estado.suscritoPro
    val context = LocalContext.current
    var cursoId by rememberSaveable { mutableStateOf<Int?>(null) }
    var leccionId by rememberSaveable { mutableStateOf<Int?>(null) }
    var busqueda by rememberSaveable { mutableStateOf("") }
    var especialidad by rememberSaveable { mutableStateOf<EspecialidadCurso?>(null) }

    val curso = cursos.firstOrNull { it.id == cursoId }
    val leccion = curso?.lecciones?.firstOrNull { it.id == leccionId }
    val quiz = estado.quiz?.takeIf { it.cursoId == curso?.id }
    val volver = {
        when {
            quiz != null -> cursosViewModel.cerrarQuiz()
            leccionId != null -> leccionId = null
            else -> cursoId = null
        }
    }

    BackHandler(enabled = curso != null, onBack = volver)

    val certificadoNuevo = estado.certificadoNuevo
    val cerrarFelicitacion = {
        cursosViewModel.cerrarFelicitacion()
        leccionId = null
    }
    BackHandler(enabled = certificadoNuevo != null, onBack = cerrarFelicitacion)

    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            cursosViewModel.mensajeMostrado()
        }
    }

    if (estado.pedirLogin) {
        AlertDialog(
            onDismissRequest = { cursosViewModel.loginSolicitudAtendida() },
            title = { Text("Inicia sesión") },
            text = { Text("Para inscribirte y guardar tu progreso necesitas una cuenta.") },
            confirmButton = {
                Button(onClick = {
                    cursosViewModel.loginSolicitudAtendida()
                    mainViewModel.navigateTo(Screen.Login)
                }) { Text("Iniciar sesión") }
            },
            dismissButton = {
                TextButton(onClick = { cursosViewModel.loginSolicitudAtendida() }) { Text("Ahora no") }
            }
        )
    }

    when {
        certificadoNuevo != null -> PantallaFelicitacion(
            certificado = certificadoNuevo,
            onCerrar = cerrarFelicitacion
        )
        curso != null && quiz != null -> PantallaQuiz(
            curso = curso,
            quiz = quiz,
            onElegir = { pregunta, opcion -> cursosViewModel.elegirRespuesta(pregunta, opcion) },
            onEnviar = { cursosViewModel.enviarQuiz() },
            onReintentar = { cursosViewModel.reintentarQuiz() },
            onVolver = {
                cursosViewModel.cerrarQuiz()
                leccionId = null
            }
        )
        curso != null && leccion != null -> {
            val siguiente = curso.lecciones.getOrNull(curso.lecciones.indexOf(leccion) + 1)
            PantallaLeccion(
                curso = curso,
                leccion = leccion,
                onBack = volver,
                onCompletar = { cursosViewModel.completarLeccion(curso.id, leccion.id) },
                onSiguiente = { leccionId = siguiente?.id },
                tieneSiguiente = siguiente != null,
                quizDisponible = estado.inscripciones[curso.id]?.quizDisponible == true,
                onRendirQuiz = { cursosViewModel.abrirQuiz(curso.id) }
            )
        }
        curso != null -> DetalleCurso(
            curso = curso,
            tieneAcceso = curso.id in inscritos || (!curso.esGratuito && suscritoPro),
            inscripcion = estado.inscripciones[curso.id],
            onBack = volver,
            onInscribir = {
                cursosViewModel.inscribirCurso(curso.id)
                if (estado.usuarioId != null) leccionId = curso.lecciones.firstOrNull()?.id
            },
            onComprar = { activarPro -> cursosViewModel.comprarCurso(curso.id, activarPro) },
            onAbrirLeccion = {
                if (curso.id !in inscritos) cursosViewModel.inscribirCurso(curso.id)
                leccionId = it.id
            },
            onRendirQuiz = { cursosViewModel.abrirQuiz(curso.id) }
        )
        else -> CatalogoCursos(
            cursos = cursos,
            cargando = estado.cargando,
            error = estado.error,
            onReintentar = { cursosViewModel.cargarCursos() },
            inscritos = inscritos,
            suscritoPro = suscritoPro,
            busqueda = busqueda,
            onBusqueda = { busqueda = it },
            especialidad = especialidad,
            onEspecialidad = { especialidad = it },
            onBack = { mainViewModel.navigateBack() },
            puedeCrearCursos = estado.puedeCrearCursos,
            esAdmin = estado.rol == Rol.ADMIN,
            misCursos = estado.misCursos,
            puedeEditar = { estado.puedeEditar(it) },
            eliminandoCursoId = eliminandoCursoId,
            onCrearCurso = onCrearCurso,
            onEditarCurso = { onEditarCurso(it.id) },
            onEliminarCurso = onEliminarCurso,
            onAbrir = { cursoId = it.id },
            onContinuar = { cursoEnProgreso ->
                cursoId = cursoEnProgreso.id
                leccionId = cursoEnProgreso.lecciones.firstOrNull { !it.completada }?.id
            }
        )
    }
}


@Composable
private fun CatalogoCursos(
    cursos: List<CursoGastronomico>,
    cargando: Boolean,
    error: String?,
    onReintentar: () -> Unit,
    inscritos: Set<Int>,
    suscritoPro: Boolean,
    busqueda: String,
    onBusqueda: (String) -> Unit,
    especialidad: EspecialidadCurso?,
    onEspecialidad: (EspecialidadCurso?) -> Unit,
    onBack: () -> Unit,
    puedeCrearCursos: Boolean,
    esAdmin: Boolean,
    misCursos: List<CursoGastronomico>,
    puedeEditar: (CursoGastronomico) -> Boolean,
    eliminandoCursoId: Int?,
    onCrearCurso: () -> Unit,
    onEditarCurso: (CursoGastronomico) -> Unit,
    onEliminarCurso: (CursoGastronomico) -> Unit,
    onAbrir: (CursoGastronomico) -> Unit,
    onContinuar: (CursoGastronomico) -> Unit
) {
    var porEliminar by remember { mutableStateOf<CursoGastronomico?>(null) }
    porEliminar?.let { curso ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar curso") },
            text = {
                Text(
                    "Se borrará «${curso.titulo}» con sus lecciones. " +
                        "Si ya tiene alumnos inscritos, el servidor no permitirá eliminarlo."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onEliminarCurso(curso)
                        porEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { porEliminar = null }) { Text("Cancelar") } }
        )
    }

    val cursosEnProgreso = cursos.filter { curso ->
        curso.id in inscritos && curso.lecciones.any { !it.completada }
    }
    val consulta = normalizarBusqueda(busqueda.trim())
    val cursosFiltrados = cursos.filter { curso ->
        val coincideEspecialidad = especialidad == null || especialidad in curso.especialidades
        val campos = listOf(curso.titulo, curso.chef, curso.insumoClave) +
            curso.especialidades.map { it.etiqueta }
        coincideEspecialidad && (consulta.isEmpty() || campos.any { normalizarBusqueda(it).contains(consulta) })
    }

    ColumnaCursos {
        MartiniTopHeader(title = "Cursos", onBackClick = onBack)

        if (cursos.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
                when {
                    cargando -> CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    error != null -> EstadoError(mensaje = error, onReintentar = onReintentar)
                    else -> Text("Aún no hay cursos publicados.", style = MaterialTheme.typography.bodyLarge)
                }
            }
            return@ColumnaCursos
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                "Master Martini Academy",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary
            )
            Text("Aprende con los chefs de la marca", style = MaterialTheme.typography.headlineSmall)
        }

        if (puedeCrearCursos) {
            Button(
                onClick = onCrearCurso,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Crear curso")
            }
            TituloSeccion("Mis cursos")
            if (esAdmin) {
                Text(
                    "Como administrador ves y puedes editar todos los cursos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (misCursos.isEmpty()) {
                Text(
                    "Todavía no has creado cursos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            misCursos.forEach { curso ->
                FilaMiCurso(
                    curso = curso,
                    editable = puedeEditar(curso),
                    eliminando = eliminandoCursoId == curso.id,
                    onAbrir = { onAbrir(curso) },
                    onEditar = { onEditarCurso(curso) },
                    onEliminar = { porEliminar = curso }
                )
            }
        }

        if (cursosEnProgreso.isNotEmpty()) {
            TituloSeccion("Mis cursos en progreso")
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(end = 4.dp)
            ) {
                items(cursosEnProgreso, key = { it.id }) { curso ->
                    TarjetaEnProgreso(curso = curso, onContinuar = { onContinuar(curso) })
                }
            }
        }

        TituloSeccion("Catálogo de cursos")
        OutlinedTextField(
            value = busqueda,
            onValueChange = onBusqueda,
            label = { Text("Buscar por curso, chef o insumo") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        FiltroEspecialidad(especialidad, onEspecialidad)

        if (cursosFiltrados.isEmpty()) {
            Text(
                if (especialidad != null && cursos.none { especialidad in it.especialidades }) {
                    "Todavía no hay cursos de ${especialidad.etiqueta}."
                } else {
                    "No encontramos cursos con estos filtros."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        cursosFiltrados.forEach { curso ->
            TarjetaCurso(
                curso = curso,
                tieneAcceso = curso.id in inscritos || (!curso.esGratuito && suscritoPro),
                onClick = { onAbrir(curso) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TarjetaCurso(curso: CursoGastronomico, tieneAcceso: Boolean, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = colorFondoCurso(curso))
    ) {
        PortadaConBadges(curso)
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                curso.especialidades.forEach { ChipEspecialidad(it.etiqueta) }
            }
            Text(
                curso.titulo,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(curso.chef, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Valoracion(curso.rating, curso.reviewsCount)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                DatoCurso(Icons.Default.SignalCellularAlt, curso.nivel)
                DatoCurso(Icons.Default.Schedule, curso.duracion)
                DatoCurso(Icons.AutoMirrored.Filled.MenuBook, cantidad(curso.leccionesCount, "lección", "lecciones"))
            }
            if (tieneAcceso) {
                Text(
                    "Con acceso · Ver curso",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Precio(curso)
            }
        }
    }
}

@Composable
private fun FilaMiCurso(
    curso: CursoGastronomico,
    editable: Boolean,
    eliminando: Boolean,
    onAbrir: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        onClick = onAbrir,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colorFondoCurso(curso))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PortadaCurso(
                curso.imagenUrl, curso.imagenRes,
                Modifier.size(56.dp).clip(RoundedCornerShape(12.dp))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(curso.titulo, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    cantidad(curso.lecciones.size, "lección", "lecciones") +
                        " · ${curso.precioTexto}" +
                        if (curso.autorId == null) " · Master Martini" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (editable) {
                IconButton(onClick = onEditar, enabled = !eliminando) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar ${curso.titulo}")
                }
                if (eliminando) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    IconButton(onClick = onEliminar) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Eliminar ${curso.titulo}",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaEnProgreso(curso: CursoGastronomico, onContinuar: () -> Unit) {
    Card(
        onClick = onContinuar,
        modifier = Modifier.width(280.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colorFondoCurso(curso))
    ) {
        Box {
            PortadaCurso(curso.imagenUrl, curso.imagenRes, Modifier.fillMaxWidth().aspectRatio(21f / 9f))
            BadgeSiglas(curso, modifier = Modifier.align(Alignment.TopStart).padding(10.dp))
        }
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(curso.titulo, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            ProgresoCurso(curso)
            Text("Continuar →", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun FiltroEspecialidad(
    especialidad: EspecialidadCurso?,
    onEspecialidad: (EspecialidadCurso?) -> Unit
) {
    val opciones = listOf<EspecialidadCurso?>(null) + EspecialidadCurso.entries
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        opciones.forEach { opcion ->
            FilterChip(
                selected = especialidad == opcion,
                onClick = { onEspecialidad(opcion) },
                label = { Text(opcion?.etiqueta ?: "Todas") },
                modifier = Modifier.heightIn(min = 48.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    }
}


@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetalleCurso(
    curso: CursoGastronomico,
    tieneAcceso: Boolean,
    inscripcion: InscripcionCurso?,
    onBack: () -> Unit,
    onInscribir: () -> Unit,
    onComprar: (Boolean) -> Unit,
    onAbrirLeccion: (LeccionCurso) -> Unit,
    onRendirQuiz: () -> Unit
) {
    var mostrarCompra by rememberSaveable(curso.id) { mutableStateOf(false) }
    val pendiente = curso.lecciones.firstOrNull { !it.completada }
    val terminado = inscripcion?.terminada == true
    val quizDisponible = inscripcion?.quizDisponible == true

    ColumnaCursos {
        MartiniTopHeader(title = "Detalle del curso", onBackClick = onBack)
        Card(shape = RoundedCornerShape(24.dp)) { PortadaConBadges(curso) }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            curso.especialidades.forEach { ChipEspecialidad(it.etiqueta) }
        }
        Text(curso.titulo, style = MaterialTheme.typography.headlineMedium)
        Valoracion(curso.rating, curso.reviewsCount)

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = colorFondoCurso(curso),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FilaFicha(Icons.Default.Person, "Chef", curso.chef)
                FilaFicha(Icons.Default.SignalCellularAlt, "Nivel", curso.nivel)
                FilaFicha(
                    Icons.Default.Schedule,
                    "Duración",
                    "${curso.duracion} · ${cantidad(curso.leccionesCount, "lección", "lecciones")}" +
                        if (curso.modulos.isNotEmpty()) " en ${cantidad(curso.modulos.size, "módulo", "módulos")}" else ""
                )
                FilaFicha(Icons.Default.Inventory2, "Insumo clave", curso.insumoClave)
            }
        }

        if (terminado) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                    Text(
                        "Curso terminado",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        when {
            tieneAcceso -> {
                ProgresoCurso(curso)
                if (pendiente != null) {
                    BotonCurso("Continuar curso") { onAbrirLeccion(pendiente) }
                } else if (quizDisponible && !terminado && curso.preguntas.isNotEmpty()) {
                    BotonCurso("Rendir quiz final") { onRendirQuiz() }
                }
            }
            curso.esGratuito -> BotonCurso("Empezar curso gratis") { onInscribir() }
            else -> {
                Precio(curso)
                BotonCurso("Comprar curso") { mostrarCompra = true }
            }
        }

        TituloSeccion("Sobre este curso")
        Text(curso.descripcionDetallada, style = MaterialTheme.typography.bodyLarge)

        TituloSeccion("Contenido del curso")
        val numerosModulo = curso.modulos.map { it.numero }.toSet()
        val grupos = curso.modulos.map { it.numero to "Módulo ${it.numero} · ${it.titulo}" } +
            listOf(null to (if (curso.modulos.isEmpty()) null else "Otras lecciones"))
        grupos.forEach { (numero, titulo) ->
            val lecciones = curso.lecciones.filter { l ->
                if (numero != null) l.modulo == numero else l.modulo !in numerosModulo
            }
            if (lecciones.isNotEmpty()) {
                if (titulo != null) {
                    Text(
                        titulo,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                lecciones.forEach { leccion ->
                    FilaLeccion(
                        leccion = leccion,
                        bloqueada = !tieneAcceso,
                        onClick = if (tieneAcceso) ({ onAbrirLeccion(leccion) }) else null
                    )
                }
            }
        }

        if (curso.preguntas.isNotEmpty()) {
            TarjetaQuiz(curso, tieneAcceso, inscripcion, onRendirQuiz)
        } else {
            Text(
                "Este curso no tiene quiz final: lo terminas, con certificado, al completar todas las lecciones.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (mostrarCompra) {
        DialogoCompraCurso(
            curso = curso,
            onDismiss = { mostrarCompra = false },
            onConfirmarCompra = {
                onComprar(false)
                mostrarCompra = false
            },
            onActivarMembresiaPro = {
                onComprar(true)
                mostrarCompra = false
            }
        )
    }
}

@Composable
private fun FilaFicha(icono: ImageVector, etiqueta: String, valor: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        Column {
            Text(etiqueta, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(valor, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun TarjetaQuiz(
    curso: CursoGastronomico,
    tieneAcceso: Boolean,
    inscripcion: InscripcionCurso?,
    onRendirQuiz: () -> Unit
) {
    val disponible = tieneAcceso && inscripcion?.quizDisponible == true
    val aprobado = inscripcion?.quizAprobado == true
    val mejor = inscripcion?.quizPorcentaje
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (aprobado) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Icon(
                    when {
                        aprobado -> Icons.Default.EmojiEvents
                        disponible -> Icons.Default.Quiz
                        else -> Icons.Default.Lock
                    },
                    contentDescription = null,
                    tint = if (disponible || aprobado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Quiz final", style = MaterialTheme.typography.titleMedium)
                    Text(
                        when {
                            aprobado -> "Aprobado con $mejor%"
                            disponible && mejor != null -> "Mejor resultado: $mejor% · necesitas ${ValidadorQuiz.PORCENTAJE_APROBACION}%"
                            disponible -> "${curso.preguntas.size} preguntas · apruebas con ${ValidadorQuiz.PORCENTAJE_APROBACION}%"
                            else -> "Completa las ${curso.lecciones.size} lecciones para desbloquearlo"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (disponible) {
                OutlinedButton(
                    onClick = onRendirQuiz,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    shape = RoundedCornerShape(50)
                ) { Text(if (aprobado) "Volver a rendir" else "Rendir quiz") }
            }
        }
    }
}

@Composable
private fun FilaLeccion(leccion: LeccionCurso, bloqueada: Boolean, onClick: (() -> Unit)?) {
    val estado = when {
        bloqueada -> "Requiere inscripción"
        leccion.completada -> "Completada"
        else -> "Pendiente"
    }
    val contenido: @Composable () -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AnimatedContent(
                targetState = when {
                    bloqueada -> 0
                    leccion.completada -> 2
                    else -> 1
                },
                transitionSpec = { (scaleIn(initialScale = 0.6f) + fadeIn()) togetherWith fadeOut() },
                label = "estadoLeccion"
            ) { estadoIcono ->
                when (estadoIcono) {
                    0 -> Icon(Icons.Default.Lock, contentDescription = "Bloqueada", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    2 -> Icon(Icons.Default.CheckCircle, contentDescription = "Completada", tint = MaterialTheme.colorScheme.primary)
                    else -> Icon(Icons.Default.PlayCircle, contentDescription = "Pendiente", tint = MaterialTheme.colorScheme.secondary)
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("${leccion.numero}. ${leccion.titulo}", style = MaterialTheme.typography.titleMedium)
                Text(
                    "${leccion.duracionTexto} · $estado",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
    if (onClick != null) {
        Surface(onClick = onClick, shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant) { contenido() }
    } else {
        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant) { contenido() }
    }
}


@Composable
private fun PantallaLeccion(
    curso: CursoGastronomico,
    leccion: LeccionCurso,
    onBack: () -> Unit,
    onCompletar: () -> Unit,
    onSiguiente: () -> Unit,
    tieneSiguiente: Boolean,
    quizDisponible: Boolean,
    onRendirQuiz: () -> Unit
) {
    val scroll = key(leccion.id) { rememberScrollState() }
    var revisada by rememberSaveable(leccion.id) { mutableStateOf(false) }
    LaunchedEffect(leccion.id) {
        snapshotFlow { scroll.canScrollForward }.first { puedeBajar -> !puedeBajar }
        revisada = true
    }
    val ultimaYCompleta = !tieneSiguiente && curso.lecciones.all { it.completada }

    ColumnaCursos(scrollState = scroll) {
        MartiniTopHeader(title = "Lección ${curso.lecciones.indexOf(leccion) + 1} de ${curso.lecciones.size}", onBackClick = onBack)
        Text(curso.titulo, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
        Text(leccion.titulo, style = MaterialTheme.typography.headlineSmall)
        DatoCurso(Icons.Default.Schedule, leccion.duracionTexto)
        ProgresoCurso(curso)

        val videoUri = remember(leccion.videoUri, leccion.videoUrl) { leccion.videoUri ?: leccion.videoUrl?.let(Uri::parse) }
        if (leccion.videoRes != 0 || videoUri != null) {
            MartiniVideoPlayer(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)),
                videoRes = leccion.videoRes,
                videoUri = videoUri,
                autoPlay = false,
                contentDescription = "Video de la lección",
                onReproducir = { revisada = true }
            )
            Text(
                "Video de referencia de técnica de pastelería.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (leccion.contenido.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                ContenidoLeccion(leccion.contenido, modifier = Modifier.padding(16.dp))
            }
        }

        AnimatedContent(
            targetState = leccion.completada,
            transitionSpec = {
                (scaleIn(initialScale = 0.7f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)) +
                    fadeIn(tween(200))) togetherWith fadeOut(tween(150))
            },
            label = "leccionCompletada"
        ) { completada ->
            if (completada) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.heightIn(min = 52.dp).padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Lección completada",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    BotonCurso("Marcar como completada", enabled = revisada) { onCompletar() }
                    if (!revisada) {
                        Text(
                            "Lee la lección hasta el final o reproduce el video para marcarla.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        val irAlQuiz = ultimaYCompleta && quizDisponible && curso.preguntas.isNotEmpty()
        OutlinedButton(
            onClick = when {
                tieneSiguiente -> onSiguiente
                irAlQuiz -> onRendirQuiz
                else -> onBack
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            shape = RoundedCornerShape(50)
        ) {
            Text(
                when {
                    tieneSiguiente -> "Siguiente lección"
                    irAlQuiz -> "Ir al quiz final"
                    else -> "Volver al curso"
                },
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
private fun ContenidoLeccion(texto: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        bloquesLeccion(texto).forEachIndexed { indice, bloque ->
            when (bloque) {
                is BloqueLeccion.Titulo -> Text(
                    bloque.texto,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = if (indice == 0) 0.dp else 8.dp)
                )
                is BloqueLeccion.Vineta -> Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("•", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.secondary)
                    Text(bloque.texto, style = MaterialTheme.typography.bodyLarge)
                }
                is BloqueLeccion.Paso -> Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                bloque.numero.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                    Text(bloque.texto, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                }
                is BloqueLeccion.Parrafo -> Text(bloque.texto, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}


@Composable
private fun PantallaQuiz(
    curso: CursoGastronomico,
    quiz: QuizEnCurso,
    onElegir: (Int, Int) -> Unit,
    onEnviar: () -> Unit,
    onReintentar: () -> Unit,
    onVolver: () -> Unit
) {
    val resultado = quiz.resultado
    ColumnaCursos(scrollKey = if (resultado == null) 0 else 1) {
        MartiniTopHeader(title = "Quiz final", onBackClick = onVolver)
        Text(curso.titulo, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)

        if (resultado == null) {
            Text(
                "Responde las ${curso.preguntas.size} preguntas. Apruebas con ${ValidadorQuiz.PORCENTAJE_APROBACION}% o más.",
                style = MaterialTheme.typography.bodyLarge
            )
        } else {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (resultado.aprobado) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                val colorTexto = if (resultado.aprobado) MaterialTheme.colorScheme.onSecondaryContainer
                else MaterialTheme.colorScheme.onErrorContainer
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        if (resultado.aprobado) Icons.Default.EmojiEvents else Icons.Default.Cancel,
                        contentDescription = null,
                        tint = colorTexto,
                        modifier = Modifier.size(36.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            if (resultado.aprobado) "¡Aprobado!" else "No aprobado",
                            style = MaterialTheme.typography.titleLarge,
                            color = colorTexto
                        )
                        Text(
                            "${resultado.correctas} de ${resultado.total} correctas (${resultado.porcentaje}%)" +
                                if (resultado.aprobado) {
                                    if (resultado.inscripcion.terminada) " · Curso terminado" else ""
                                } else " · necesitas ${ValidadorQuiz.PORCENTAJE_APROBACION}%",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorTexto
                        )
                    }
                }
            }
        }

        curso.preguntas.forEachIndexed { indice, pregunta ->
            val error = quiz.errores[ValidadorQuiz.campo(pregunta.numero)]
            val correcta = resultado?.detalle?.getOrNull(indice)
            Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp).selectableGroup(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Pregunta ${pregunta.numero}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )
                        if (correcta != null) {
                            Icon(
                                if (correcta) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                contentDescription = if (correcta) "Correcta" else "Incorrecta",
                                tint = if (correcta) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    Text(pregunta.enunciado, style = MaterialTheme.typography.titleMedium)
                    pregunta.opciones.forEachIndexed { opcion, texto ->
                        val elegida = quiz.respuestas[pregunta.numero] == opcion
                        Row(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                .selectable(
                                    selected = elegida,
                                    enabled = resultado == null && !quiz.enviando,
                                    role = Role.RadioButton,
                                    onClick = { onElegir(pregunta.numero, opcion) }
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = elegida, onClick = null, enabled = resultado == null && !quiz.enviando)
                            Spacer(Modifier.width(8.dp))
                            Text(texto, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    if (error != null) {
                        Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        when {
            resultado == null -> {
                if (quiz.enviando) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                } else {
                    BotonCurso("Enviar respuestas") { onEnviar() }
                }
            }
            resultado.aprobado -> BotonCurso("Volver al curso") { onVolver() }
            else -> {
                BotonCurso("Intentar de nuevo") { onReintentar() }
                OutlinedButton(
                    onClick = onVolver,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    shape = RoundedCornerShape(50)
                ) { Text("Repasar lecciones", style = MaterialTheme.typography.titleMedium) }
            }
        }
    }
}


@Composable
private fun ColumnaCursos(
    scrollKey: Int? = null,
    scrollState: ScrollState = key(scrollKey) { rememberScrollState() },
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.widthIn(max = 640.dp).fillMaxSize()
                .verticalScroll(scrollState).padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = content
        )
    }
}

@Composable
private fun TituloSeccion(texto: String) {
    Text(texto, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun PortadaConBadges(curso: CursoGastronomico) {
    Box {
        PortadaCurso(curso.imagenUrl, curso.imagenRes, Modifier.fillMaxWidth().aspectRatio(16f / 9f))
        BadgeSiglas(curso, modifier = Modifier.align(Alignment.TopStart).padding(12.dp))
        BadgeOferta(curso, modifier = Modifier.align(Alignment.TopEnd).padding(12.dp))
    }
}

@Composable
private fun BadgeSiglas(curso: CursoGastronomico, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.size(44.dp).background(Color(curso.colorBadgeHex), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(curso.siglasBadge, style = MaterialTheme.typography.titleMedium, color = MartiniWhite)
    }
}

@Composable
private fun BadgeOferta(curso: CursoGastronomico, modifier: Modifier = Modifier) {
    val texto = when {
        curso.esGratuito -> "Gratis"
        curso.descuentoBadge != null -> curso.descuentoBadge
        else -> "Pro"
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = if (curso.esGratuito) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
        modifier = modifier
    ) {
        Text(
            texto,
            style = MaterialTheme.typography.labelLarge,
            color = if (curso.esGratuito) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun ChipEspecialidad(texto: String) {
    Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
        Text(
            texto,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun Valoracion(rating: Float, resenas: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        for (i in 1..5) {
            val icono = when {
                rating >= i -> Icons.Default.Star
                rating >= i - 0.5f -> Icons.AutoMirrored.Filled.StarHalf
                else -> Icons.Default.StarBorder
            }
            Icon(icono, contentDescription = null, tint = MartiniGoldAccent, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(6.dp))
        Text(
            "${String.format(Locale.forLanguageTag("es-CL"), "%.1f", rating)} (${formatoMiles(resenas)} reseñas)",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DatoCurso(icono: ImageVector, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
        Text(texto, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun Precio(curso: CursoGastronomico) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            curso.precioTexto,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )
        curso.precioOriginal?.let {
            Text(
                it,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textDecoration = TextDecoration.LineThrough
            )
        }
    }
}

@Composable
private fun ProgresoCurso(curso: CursoGastronomico) {
    val total = curso.lecciones.size
    val completadas = curso.lecciones.count { it.completada }
    if (total == 0) return
    val progreso by animateFloatAsState(
        targetValue = completadas.toFloat() / total,
        animationSpec = tween(durationMillis = 600),
        label = "progresoCurso"
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "$completadas de ${cantidad(total, "lección completada", "lecciones completadas")}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LinearProgressIndicator(
            progress = { progreso },
            modifier = Modifier.fillMaxWidth().heightIn(min = 8.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun BotonCurso(texto: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Text(texto, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun DialogoCompraCurso(
    curso: CursoGastronomico,
    onDismiss: () -> Unit,
    onConfirmarCompra: () -> Unit,
    onActivarMembresiaPro: () -> Unit
) {
    var opcion by rememberSaveable { mutableStateOf(0) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Acceso al curso") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(curso.titulo, style = MaterialTheme.typography.titleMedium)
                Precio(curso)
                listOf("Solo este curso · ${curso.precioTexto}", "Membresía Academy Pro (todos los cursos)").forEachIndexed { indice, texto ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = opcion == indice, onClick = { opcion = indice })
                        Text(texto)
                    }
                }
                Text(
                    "Compra de demostración.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = if (opcion == 0) onConfirmarCompra else onActivarMembresiaPro) {
                Text("Confirmar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}


@Composable
private fun colorFondoCurso(curso: CursoGastronomico): Color {
    val esquema = MaterialTheme.colorScheme
    return if (esquema.background.luminance() < 0.5f) {
        Color(curso.colorBadgeHex).copy(alpha = 0.22f).compositeOver(esquema.surface)
    } else {
        Color(curso.colorFondoCardHex)
    }
}

private val marcasDiacriticas = Regex("\\p{M}+")

private fun normalizarBusqueda(texto: String): String =
    Normalizer.normalize(texto, Normalizer.Form.NFD).replace(marcasDiacriticas, "").lowercase()

/** "1 lección", "3 lecciones". */
private fun cantidad(n: Int, singular: String, plural: String): String = "$n ${if (n == 1) singular else plural}"

private fun formatoMiles(numero: Int): String = String.format(Locale.US, "%,d", numero).replace(',', '.')
