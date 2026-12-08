package com.example.appmastermartini_grupo9.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import com.example.appmastermartini_grupo9.model.Rol
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.LaunchedEffect
import coil.compose.AsyncImage
import com.example.appmastermartini_grupo9.R
import com.example.appmastermartini_grupo9.navigation.Screen
import com.example.appmastermartini_grupo9.ui.components.ImagenInteligente
import com.example.appmastermartini_grupo9.ui.components.MartiniProfileAvatar
import com.example.appmastermartini_grupo9.ui.theme.AppMasterMartini_Grupo9Theme
import com.example.appmastermartini_grupo9.ui.theme.MartiniCharcoal
import com.example.appmastermartini_grupo9.ui.theme.MartiniDarkKhaki
import com.example.appmastermartini_grupo9.ui.theme.MartiniGreen
import com.example.appmastermartini_grupo9.ui.theme.MartiniGreenContainer
import com.example.appmastermartini_grupo9.ui.theme.MartiniGreenDark
import com.example.appmastermartini_grupo9.ui.theme.MartiniKhaki
import com.example.appmastermartini_grupo9.viewmodel.AuthViewModel
import com.example.appmastermartini_grupo9.viewmodel.DireccionViewModel
import com.example.appmastermartini_grupo9.ui.components.SelectorDireccion
import com.example.appmastermartini_grupo9.viewmodel.CursosViewModel
import com.example.appmastermartini_grupo9.viewmodel.EstadoViewModel
import com.example.appmastermartini_grupo9.viewmodel.ColeccionesViewModel
import com.example.appmastermartini_grupo9.viewmodel.ComunidadViewModel
import com.example.appmastermartini_grupo9.viewmodel.ConfiguracionViewModel
import com.example.appmastermartini_grupo9.viewmodel.MainViewModel
import com.example.appmastermartini_grupo9.viewmodel.RecetasDescubreViewModel
import com.example.appmastermartini_grupo9.viewmodel.PerfilViewModel
import java.io.File
import kotlin.math.roundToInt

fun crearUriTemporal(context: Context): Uri {
    val tempFile = File.createTempFile("perfil_temp_", ".jpg", context.cacheDir).apply {
        createNewFile()
        deleteOnExit()
    }
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        tempFile
    )
}

private data class PinUsuarioItem(
    val uniqueKey: String,
    val titulo: String,
    val categoria: String,
    val tiempo: String,
    val textoAccion: String,
    val eliminaReceta: Boolean = false,
    val imagenRes: Int,
    val imagenModelo: Any? = null,
    val onOpen: () -> Unit,
    val onRemoveOrUnbookmark: (() -> Unit)? = null
)

private const val CARPETA_TODAS_GUARDADAS_ID = -100

private data class MediaSlide(
    val resId: Int,
    val uri: Uri? = null
)

private data class CarpetaVistaUi(
    val id: Int,
    val nombre: String,
    val conteoRecetas: Int,
    val actualizadoTexto: String,
    val esPrivada: Boolean,
    val slides: List<MediaSlide>
)

@Composable
fun PerfilFotoScreen(
    viewModel: PerfilViewModel = viewModel(),
    mainViewModel: MainViewModel = viewModel(),
    recetasViewModel: RecetasDescubreViewModel = viewModel(),
    coleccionesViewModel: ColeccionesViewModel = viewModel(),
    comunidadViewModel: ComunidadViewModel = viewModel(),
    configuracionViewModel: ConfiguracionViewModel = viewModel(),
    estadoViewModel: EstadoViewModel = viewModel(),
    cursosViewModel: CursosViewModel = viewModel()
) {
    val imagenUri by viewModel.imagenUri.collectAsState()
    val modoOscuroActivo by estadoViewModel.activo.collectAsState()
    val mostrarMensajeGuardado by estadoViewModel.mostrarMensaje.collectAsState()

    val sesionActiva by mainViewModel.sesionActiva.collectAsState()
    val nombreUsuario by mainViewModel.nombreUsuario.collectAsState()
    val correoUsuario by mainViewModel.correoUsuario.collectAsState()

    val todasLasRecetas = recetasViewModel.uiState.collectAsState().value.recetas
    val estadoColecciones by coleccionesViewModel.uiState.collectAsState()
    val recetasGuardadasIds = estadoColecciones.recetasGuardadasIds
    val carpetasUsuario = estadoColecciones.carpetas
    val publicaciones = comunidadViewModel.uiState.collectAsState().value.publicaciones
    val eliminarMiReceta: (Int) -> Unit = { recetaId ->
        recetasViewModel.eliminarReceta(recetaId) { coleccionesViewModel.olvidarReceta(recetaId) }
    }
    val estadoCursos by cursosViewModel.uiState.collectAsState()
    var mostrarCertificados by rememberSaveable { mutableStateOf(false) }
    val scrollPerfil = rememberScrollState()
    LaunchedEffect(mostrarCertificados, sesionActiva, estadoCursos.usuarioId) {
        if (!sesionActiva) {
            mostrarCertificados = false
        } else if (mostrarCertificados && estadoCursos.usuarioId != null) {
            cursosViewModel.cargarCertificados()
        }
    }

    val context = LocalContext.current
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }
    var permisoCamaraConcedido by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val galeriaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.actualizarImagen(it) }
    }

    val camaraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { exito ->
        if (exito && tempCameraUri != null) {
            viewModel.actualizarImagen(tempCameraUri)
        }
    }

    val permisoCamaraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        permisoCamaraConcedido = concedido
        if (concedido) {
            val uri = crearUriTemporal(context)
            tempCameraUri = uri
            camaraLauncher.launch(uri)
        } else {
            Toast.makeText(context, "Se requiere permiso de cámara", Toast.LENGTH_SHORT).show()
        }
    }

    var pestanaActiva by rememberSaveable { mutableIntStateOf(0) }
    var filtroCategoriaTodos by rememberSaveable { mutableStateOf("Todas") }
    var filtroCarpetasGuardadas by rememberSaveable { mutableStateOf("Todas") }
    var filtroCategoriaSubidas by rememberSaveable { mutableStateOf("Todas") }

    var busqueda by rememberSaveable { mutableStateOf("") }

    var mostrarConfiguracion by rememberSaveable { mutableStateOf(false) }
    var carpetaAbiertaId by rememberSaveable { mutableIntStateOf(-1) }
    var mostrarDialogoNuevaCarpeta by remember { mutableStateOf(false) }
    var mostrarDialogoEditarCarpeta by remember { mutableStateOf(false) }
    var mostrarDialogoEditarFotoPerfil by remember { mutableStateOf(false) }

    BackHandler {
        if (mostrarCertificados) {
            mostrarCertificados = false
        } else if (carpetaAbiertaId != -1) {
            carpetaAbiertaId = -1
        } else if (mostrarConfiguracion) {
            mostrarConfiguracion = false
        } else {
            mainViewModel.navigateBack()
        }
    }

    val misRecetasSubidas = todasLasRecetas.filter { it.esPropiaUsuario }
    val recetasGuardadas = todasLasRecetas.filter { recetasGuardadasIds.contains(it.id) }
    val todasRecetasUsuario = misRecetasSubidas + recetasGuardadas.filter { guardada ->
        misRecetasSubidas.none { it.id == guardada.id }
    }

    val pinesTodos = todasRecetasUsuario.map { rec ->
        PinUsuarioItem(
            uniqueKey = "all_${rec.id}",
            titulo = rec.titulo,
            categoria = rec.categoria,
            tiempo = rec.tiempo,
            textoAccion = if (rec.esPropiaUsuario) "Eliminar receta" else "Quitar de guardadas",
            eliminaReceta = rec.esPropiaUsuario,
            imagenRes = rec.imagenRes,
            imagenModelo = rec.imagenUrl,
            onOpen = { mainViewModel.navigateTo(Screen.RecetaDetalle(rec.id)) },
            onRemoveOrUnbookmark = {
                if (rec.esPropiaUsuario) {
                    eliminarMiReceta(rec.id)
                } else {
                    coleccionesViewModel.toggleGuardarReceta(rec.id)
                }
            }
        )
    }

    val pinesSubidos = misRecetasSubidas.map { rec ->
        PinUsuarioItem(
            uniqueKey = "own_${rec.id}",
            titulo = rec.titulo,
            categoria = rec.categoria,
            tiempo = rec.tiempo,
            textoAccion = "Eliminar receta",
            eliminaReceta = true,
            imagenRes = rec.imagenRes,
            imagenModelo = rec.imagenUrl,
            onOpen = { mainViewModel.navigateTo(Screen.RecetaDetalle(rec.id)) },
            onRemoveOrUnbookmark = { eliminarMiReceta(rec.id) }
        )
    }

    val pinesGuardados = recetasGuardadas.map { rec ->
        PinUsuarioItem(
            uniqueKey = "saved_${rec.id}",
            titulo = rec.titulo,
            categoria = rec.categoria,
            tiempo = rec.tiempo,
            textoAccion = "Quitar de guardadas",
            imagenRes = rec.imagenRes,
            imagenModelo = rec.imagenUrl,
            onOpen = { mainViewModel.navigateTo(Screen.RecetaDetalle(rec.id)) },
            onRemoveOrUnbookmark = { coleccionesViewModel.toggleGuardarReceta(rec.id) }
        )
    }

    if (mostrarDialogoNuevaCarpeta) {
        var nombreNueva by remember { mutableStateOf("") }
        var esPrivadaNueva by remember { mutableStateOf(false) }
        val seleccionadasIds = remember { mutableStateListOf<Int>() }
        var errorNombre by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { mostrarDialogoNuevaCarpeta = false },
            title = {
                Text(
                    text = "Nueva carpeta",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = nombreNueva,
                        onValueChange = {
                            nombreNueva = it
                            errorNombre = false
                        },
                        label = { Text("Nombre de la carpeta") },
                        placeholder = { Text("Ej: Tartas de verano, Postres Ariba...") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (errorNombre) {
                        Text(
                            text = "Escribe un nombre para tu carpeta.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    FilterChip(
                        selected = esPrivadaNueva,
                        onClick = { esPrivadaNueva = !esPrivadaNueva },
                        label = { Text("Carpeta privada") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MartiniGreenContainer,
                            selectedLabelColor = MartiniGreen
                        )
                    )

                    Text(
                        text = "Selecciona recetas para incluir:",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )

                    todasLasRecetas.forEach { rec ->
                        val marcada = seleccionadasIds.contains(rec.id)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    if (marcada) seleccionadasIds.remove(rec.id) else seleccionadasIds.add(rec.id)
                                }
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (rec.imagenUrl != null) {
                                AsyncImage(
                                    model = rec.imagenUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = rec.imagenRes),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                            }
                            Text(
                                text = rec.titulo,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = if (marcada) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (marcada) MartiniGreen else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nombreNueva.trim().isEmpty()) {
                            errorNombre = true
                        } else {
                            coleccionesViewModel.crearCarpeta(
                                nombre = nombreNueva,
                                esPrivada = esPrivadaNueva,
                                esGrupo = false,
                                recetasInicialesIds = seleccionadasIds.toList()
                            )
                            pestanaActiva = 1
                            filtroCarpetasGuardadas = "Todas"
                            mostrarDialogoNuevaCarpeta = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MartiniGreen),
                    shape = RoundedCornerShape(50)
                ) {
                    Text("Crear carpeta", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoNuevaCarpeta = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (mostrarDialogoEditarFotoPerfil) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoEditarFotoPerfil = false },
            title = {
                Text(
                    text = "Foto de perfil",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Actualiza tu fotografía de perfil pastelero:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val concedido = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED
                                permisoCamaraConcedido = concedido
                                if (concedido) {
                                    val uri = crearUriTemporal(context)
                                    tempCameraUri = uri
                                    camaraLauncher.launch(uri)
                                } else {
                                    permisoCamaraLauncher.launch(Manifest.permission.CAMERA)
                                }
                                mostrarDialogoEditarFotoPerfil = false
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = MartiniGreen),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Cámara", color = Color.White)
                        }

                        Button(
                            onClick = {
                                galeriaLauncher.launch("image/*")
                                mostrarDialogoEditarFotoPerfil = false
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = MartiniDarkKhaki),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Galería", color = Color.White)
                        }
                    }

                    if (imagenUri != null) {
                        OutlinedButton(
                            onClick = {
                                viewModel.limpiarImagen()
                                mostrarDialogoEditarFotoPerfil = false
                                Toast.makeText(context, "Foto de perfil restablecida", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Quitar foto actual", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { mostrarDialogoEditarFotoPerfil = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (mostrarConfiguracion) {
        ConfiguracionUsuarioScreen(
            mainViewModel = mainViewModel,
            recetasViewModel = recetasViewModel,
            coleccionesViewModel = coleccionesViewModel,
            configuracionViewModel = configuracionViewModel,
            imagenUri = imagenUri,
            onVerPerfil = { mostrarConfiguracion = false },
            modoOscuroActivo = modoOscuroActivo == true,
            mostrarMensajeGuardado = mostrarMensajeGuardado,
            onToggleModoOscuro = { estadoViewModel.alternarEstado() },
            onCerrarSesion = { estadoViewModel.guardarSesion(false) },
            onIrContacto = {
                mostrarConfiguracion = false
                mainViewModel.navigateTo(Screen.Registro)
            },
            onBack = { mostrarConfiguracion = false }
        )
        return
    }

    if (carpetaAbiertaId != -1) {
        if (carpetaAbiertaId == CARPETA_TODAS_GUARDADAS_ID) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 16.dp)),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = { carpetaAbiertaId = -1 },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Volver a Guardadas",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Todas",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = if (pinesGuardados.size == 1) "1 receta guardada" else "${pinesGuardados.size} recetas guardadas",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.62f)
                            )
                        }
                    }

                    if (pinesGuardados.isEmpty()) {
                        EmptyPinterestBoardState(
                            titulo = "Aún no tienes recetas guardadas",
                            subtitulo = "Toca el ícono de marcador en Descubre para guardar tus recetas favoritas aquí.",
                            textoBoton = "Explorar recetas",
                            onClick = {
                                carpetaAbiertaId = -1
                                mainViewModel.navigateBottomTab(Screen.Recetas)
                            }
                        )
                    } else {
                        ListaRecetasPerfil(pines = pinesGuardados)
                    }
                }

            }
            return
        }

        val carpetaActual = carpetasUsuario.find { it.id == carpetaAbiertaId }

        if (carpetaActual == null) {
            carpetaAbiertaId = -1
        } else {
            if (mostrarDialogoEditarCarpeta) {
                AlertDialog(
                    onDismissRequest = { mostrarDialogoEditarCarpeta = false },
                    title = {
                        Text(
                            text = "Organizar \"${carpetaActual.nombre}\"",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    },
                    text = {
                        Column(
                            modifier = Modifier.verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            todasLasRecetas.forEach { rec ->
                                val incluida = carpetaActual.recetasOficialesIds.contains(rec.id)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            coleccionesViewModel.toggleRecetaEnCarpeta(carpetaActual.id, rec.id)
                                        }
                                        .padding(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (rec.imagenUrl != null) {
                                        AsyncImage(
                                            model = rec.imagenUrl,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                        )
                                    } else {
                                        Image(
                                            painter = painterResource(id = rec.imagenRes),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                        )
                                    }
                                    Text(
                                        text = rec.titulo,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = if (incluida) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (incluida) MartiniGreen else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = { mostrarDialogoEditarCarpeta = false },
                            colors = ButtonDefaults.buttonColors(containerColor = MartiniGreen),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text("Listo", color = Color.White)
                        }
                    }
                )
            }

            val ids = carpetaActual.recetasOficialesIds
            val pinesCarpeta = todasLasRecetas.filter { ids.contains(it.id) }.map { rec ->
                PinUsuarioItem(
                    uniqueKey = "folder_rec_${rec.id}",
                    titulo = rec.titulo,
                    categoria = rec.categoria,
                    tiempo = rec.tiempo,
                    textoAccion = "Quitar de la carpeta",
                    imagenRes = rec.imagenRes,
                    imagenModelo = rec.imagenUrl,
                    onOpen = { mainViewModel.navigateTo(Screen.RecetaDetalle(rec.id)) },
                    onRemoveOrUnbookmark = {
                        coleccionesViewModel.toggleRecetaEnCarpeta(carpetaActual.id, rec.id)
                    }
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 16.dp)),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                onClick = { carpetaAbiertaId = -1 },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Volver a colecciones",
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = carpetaActual.nombre,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = if (pinesCarpeta.size == 1) "1 receta" else "${pinesCarpeta.size} recetas",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.62f)
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(onClick = { mostrarDialogoEditarCarpeta = true }) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Añadir receta",
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            IconButton(
                                onClick = {
                                    coleccionesViewModel.eliminarCarpeta(carpetaActual.id)
                                    carpetaAbiertaId = -1
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Eliminar colección",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }

                    if (pinesCarpeta.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Esta colección está vacía",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Button(
                                    onClick = { mostrarDialogoEditarCarpeta = true },
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(containerColor = MartiniGreen)
                                ) {
                                    Text("Agregar recetas", color = Color.White)
                                }
                            }
                        }
                    } else {
                        ListaRecetasPerfil(pines = pinesCarpeta)
                    }
                }

            }
            return
        }
    }

    if (mostrarCertificados && sesionActiva) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            IconButton(onClick = { mostrarCertificados = false }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver al perfil")
            }
            SeccionMisCertificados(
                certificados = estadoCursos.certificados,
                cargando = estadoCursos.cargandoCertificados || estadoCursos.usuarioId == null,
                error = estadoCursos.errorCertificados,
                onReintentar = { cursosViewModel.cargarCertificados() },
                onIrACursos = {
                    mostrarCertificados = false
                    mainViewModel.navigateTo(Screen.Cursos)
                }
            )
        }
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .verticalScroll(scrollPerfil)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color(0xFF0F3529), MartiniGreen)))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { mainViewModel.navigateBack() },
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.45f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver",
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = { mostrarConfiguracion = true },
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.45f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Configuración",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    val nombrePerfil = if (sesionActiva) nombreUsuario.trim().ifBlank { "Mi perfil" } else "Invitado"
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.18f),
                        modifier = Modifier.size(96.dp)
                    ) {
                        if (imagenUri != null) {
                            AsyncImage(
                                model = imagenUri,
                                contentDescription = "Foto de perfil",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = nombrePerfil.take(1).uppercase(),
                                    color = Color.White,
                                    fontSize = 40.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Text(
                        text = nombrePerfil,
                        modifier = Modifier.padding(top = 10.dp),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            letterSpacing = (-0.5).sp
                        ),
                        color = Color.White
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
                    ) {
                        if (!sesionActiva) {
                            Button(
                                onClick = { mainViewModel.navigateTo(Screen.Login) },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MartiniGreen,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.height(44.dp)
                            ) {
                                Text(
                                    text = "Iniciar Sesión / Registrarse",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    ),
                                    color = Color.White
                                )
                            }
                        } else {
                            Button(
                                onClick = { mostrarDialogoEditarFotoPerfil = true },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color.Black
                                ),
                                modifier = Modifier.height(44.dp)
                            ) {
                                Text(
                                    text = "Cambiar foto",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp
                                    ),
                                    color = Color.Black
                                )
                            }
                        }
                    }
                }
            }

            if (sesionActiva) {
                Surface(
                    onClick = { mostrarCertificados = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .padding(top = 16.dp)
                        .heightIn(min = 72.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Mis certificados",
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .padding(top = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SelectorRecetasPerfil(
                    cantidades = listOf(recetasGuardadas.size, misRecetasSubidas.size, todasRecetasUsuario.size),
                    seleccionada = pestanaActiva,
                    onSeleccionar = { pestanaActiva = it }
                )

                OutlinedTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    label = { Text("Buscar en mis recetas") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (busqueda.isNotEmpty()) {
                            IconButton(onClick = { busqueda = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Limpiar búsqueda")
                            }
                        }
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                )

                when (pestanaActiva) {
                    0 -> {
                        val guardadasFiltradas = pinesGuardados.filter { pin ->
                            busqueda.isBlank() || pin.titulo.contains(busqueda, ignoreCase = true) || pin.categoria.contains(busqueda, ignoreCase = true)
                        }

                        if (guardadasFiltradas.isEmpty()) {
                            EmptyPinterestBoardState(
                                titulo = "Aún no tienes recetas guardadas",
                                subtitulo = "Toca el ícono de marcador en cualquier receta del catálogo para guardarla y verla públicamente aquí.",
                                textoBoton = "Explorar recetas",
                                onClick = { mainViewModel.navigateBottomTab(Screen.Recetas) }
                            )
                        } else {
                            ListaRecetasPerfil(pines = guardadasFiltradas)
                        }
                    }

                    1 -> {
                        val subidasFiltradas = pinesSubidos.filter { pin ->
                            busqueda.isBlank() || pin.titulo.contains(busqueda, ignoreCase = true) || pin.categoria.contains(busqueda, ignoreCase = true)
                        }

                        if (subidasFiltradas.isEmpty()) {
                            EmptyPinterestBoardState(
                                titulo = "Aún no has subido recetas",
                                subtitulo = "Toca «Subir receta» para añadir una preparación al catálogo.",
                                textoBoton = "Subir receta",
                                onClick = { mainViewModel.navigateTo(Screen.CrearReceta) }
                            )
                        } else {
                            ListaRecetasPerfil(pines = subidasFiltradas)
                        }
                    }

                    else -> {
                        val todasFiltradas = pinesTodos.filter { pin ->
                            busqueda.isBlank() || pin.titulo.contains(busqueda, ignoreCase = true) || pin.categoria.contains(busqueda, ignoreCase = true)
                        }

                        if (todasFiltradas.isEmpty()) {
                            EmptyPinterestBoardState(
                                titulo = "No hay recetas disponibles",
                                subtitulo = "Tus recetas guardadas y subidas aparecerÃ¡n reunidas en esta vista.",
                                textoBoton = "Explorar recetas",
                                onClick = { mainViewModel.navigateBottomTab(Screen.Recetas) }
                            )
                        } else {
                            ListaRecetasPerfil(pines = todasFiltradas)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CollectionSwipeableCard(
    nombre: String,
    conteoRecetas: Int,
    actualizadoTexto: String,
    esPrivada: Boolean,
    slides: List<MediaSlide>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val placeholderColor = MaterialTheme.colorScheme.surfaceVariant
    val pageCount = slides.size.coerceAtLeast(1)
    val pagerState = rememberPagerState(pageCount = { pageCount })

    Column(
        modifier = modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(164.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(placeholderColor)
        ) {
            if (slides.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(onClick = onClick)
                ) {
                    Icon(
                        imageVector = Icons.Default.Bookmark,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f),
                        modifier = Modifier.size(32.dp)
                    )
                }
            } else {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val slide = slides[page]
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(onClick = onClick)
                    ) {
                        if (slide.uri != null) {
                            AsyncImage(
                                model = slide.uri,
                                contentDescription = nombre,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Image(
                                painter = painterResource(id = slide.resId),
                                contentDescription = nombre,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                if (slides.size > 1) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.52f)
                                    )
                                )
                            )
                    )

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 9.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(slides.size.coerceAtMost(6)) { index ->
                            val activo = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .height(5.dp)
                                    .width(if (activo) 14.dp else 5.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (activo) Color.White else Color.White.copy(alpha = 0.48f)
                                    )
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.52f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "${pagerState.currentPage + 1}/${slides.size}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 0.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            if (esPrivada) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.58f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .size(24.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Colección privada",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 2.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = nombre,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (conteoRecetas == 1) "1 Receta" else "$conteoRecetas Recetas",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f)
                )
                Text(
                    text = actualizadoTexto,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.48f)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelectorRecetasPerfil(
    cantidades: List<Int>,
    seleccionada: Int,
    onSeleccionar: (Int) -> Unit
) {
    val opciones = listOf(
        "Guardadas" to Icons.Default.Bookmark,
        "Subidas" to Icons.Default.Add,
        "Todas" to Icons.Default.Description
    )
    val escalaFuente = LocalDensity.current.fontScale
    val colores = MaterialTheme.colorScheme

    BoxWithConstraints(modifier = Modifier.fillMaxWidth().selectableGroup()) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            maxItemsInEachRow = if (maxWidth >= 320.dp * escalaFuente) 3 else 1,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            opciones.forEachIndexed { indice, (etiqueta, icono) ->
                val activa = seleccionada == indice
                Surface(
                    selected = activa,
                    onClick = { onSeleccionar(indice) },
                    modifier = Modifier.weight(1f).heightIn(min = 72.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = if (activa) colores.primary else colores.surfaceVariant,
                    contentColor = if (activa) colores.onPrimary else colores.onSurfaceVariant
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
                    ) {
                        Icon(
                            imageVector = if (activa) Icons.Default.CheckCircle else icono,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = etiqueta,
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = cantidades[indice].toString(),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ListaRecetasPerfil(pines: List<PinUsuarioItem>) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        pines.forEach { pin ->
            key(pin.uniqueKey) {
                var confirmarEliminacion by rememberSaveable { mutableStateOf(false) }
                TarjetaVistaReceta(
                    titulo = pin.titulo,
                    detalle = listOf(pin.categoria, pin.tiempo).filter { it.isNotBlank() }.joinToString(" · "),
                    imagenRes = pin.imagenRes,
                    imagenModelo = pin.imagenModelo,
                    onClick = pin.onOpen,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1.5f),
                    acciones = {
                        pin.onRemoveOrUnbookmark?.let { quitar ->
                            OutlinedButton(
                                onClick = {
                                    if (pin.eliminaReceta) confirmarEliminacion = true else quitar()
                                },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Text(pin.textoAccion)
                            }
                        }
                    }
                )
                if (confirmarEliminacion) {
                    AlertDialog(
                        onDismissRequest = { confirmarEliminacion = false },
                        title = { Text("¿Eliminar esta receta?") },
                        text = { Text(pin.titulo) },
                        confirmButton = {
                            TextButton(onClick = {
                                confirmarEliminacion = false
                                pin.onRemoveOrUnbookmark?.invoke()
                            }) {
                                Text("Eliminar receta")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { confirmarEliminacion = false }) { Text("Cancelar") }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyPinterestBoardState(
    titulo: String,
    subtitulo: String,
    textoBoton: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f)
            )
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = MartiniGreen)
            ) {
                Text(textoBoton, color = Color.White)
            }
        }
    }
}

@Composable
private fun ConfiguracionUsuarioScreen(
    mainViewModel: MainViewModel,
    recetasViewModel: RecetasDescubreViewModel,
    coleccionesViewModel: ColeccionesViewModel,
    configuracionViewModel: ConfiguracionViewModel,
    imagenUri: Uri?,
    onVerPerfil: () -> Unit,
    modoOscuroActivo: Boolean,
    mostrarMensajeGuardado: Boolean,
    onToggleModoOscuro: () -> Unit,
    onCerrarSesion: () -> Unit = {},
    onIrContacto: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val sesionActiva by mainViewModel.sesionActiva.collectAsState()
    val nombreUsuario by mainViewModel.nombreUsuario.collectAsState()
    val handleUsuario by mainViewModel.handleUsuario.collectAsState()
    val correoUsuario by mainViewModel.correoUsuario.collectAsState()
    val telefonoUsuario by mainViewModel.telefonoUsuario.collectAsState()
    val especialidadUsuario by mainViewModel.especialidadUsuario.collectAsState()
    val rol by mainViewModel.rol.collectAsState()

    val authViewModel: AuthViewModel = viewModel(viewModelStoreOwner = LocalActivity.current as ComponentActivity)
    val cursosViewModel: CursosViewModel = viewModel(viewModelStoreOwner = LocalActivity.current as ComponentActivity)
    val authState by authViewModel.uiState.collectAsState()
    val usuarioIdRemoto by mainViewModel.usuarioIdRemoto.collectAsState()
    val direccionViewModel: DireccionViewModel = viewModel(factory = DireccionViewModel.Factory)
    val direccionState by direccionViewModel.uiState.collectAsState()
    LaunchedEffect(authState.mensaje) {
        authState.mensaje?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            authViewModel.mensajeMostrado()
        }
    }

    val preferencias by configuracionViewModel.uiState.collectAsState()
    val notifPushGeneral = preferencias.notifPushGeneral
    val notifRecetasYCursos = preferencias.notifRecetasYCursos
    val notifCatalogoProductos = preferencias.notifCatalogoProductos
    val boletinCorreo = preferencias.boletinCorreo

    val perfilPublicoComunidad = preferencias.perfilPublicoComunidad
    val altaCalidadSoloWifi = preferencias.altaCalidadSoloWifi

    val todasLasRecetas = recetasViewModel.uiState.collectAsState().value.recetas
    val estadoColecciones by coleccionesViewModel.uiState.collectAsState()
    val recetasGuardadasIds = estadoColecciones.recetasGuardadasIds
    val carpetasUsuario = estadoColecciones.carpetas

    var editNombre by remember(nombreUsuario) { mutableStateOf(nombreUsuario) }
    var editCorreo by remember(correoUsuario) { mutableStateOf(correoUsuario) }
    var editTelefono by remember(telefonoUsuario) { mutableStateOf(telefonoUsuario) }
    var editEspecialidad by remember(especialidadUsuario) { mutableStateOf(especialidadUsuario) }

    var tamanoCacheBytes by remember { mutableStateOf(calcularBytesDirectorio(context.cacheDir)) }

    var mostrarDialogoGestionCuenta by remember { mutableStateOf(false) }
    var mostrarDialogoVisibilidad by remember { mutableStateOf(false) }
    var mostrarDialogoNotificaciones by remember { mutableStateOf(false) }
    var mostrarDialogoPrivacidad by remember { mutableStateOf(false) }
    var mostrarDialogoAlmacenamiento by remember { mutableStateOf(false) }
    var mostrarDialogoSeguridad by remember { mutableStateOf(false) }
    var mostrarDialogoFaq by remember { mutableStateOf(false) }
    var mostrarDialogoLegal by remember { mutableStateOf(false) }
    var mostrarDialogoCerrarSesion by remember { mutableStateOf(false) }
    var mostrarDialogoEliminarCuenta by remember { mutableStateOf(false) }
    var mostrarDialogoPassword by remember { mutableStateOf(false) }
    var mostrarPanelRoles by remember { mutableStateOf(false) }

    LaunchedEffect(mostrarDialogoGestionCuenta, usuarioIdRemoto) {
        val id = usuarioIdRemoto
        if (mostrarDialogoGestionCuenta && id != null) direccionViewModel.cargarDeUsuario(id)
    }

    if (mostrarDialogoGestionCuenta) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoGestionCuenta = false },
            title = {
                Text(
                    text = "Gestión de la cuenta",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Datos personales",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    OutlinedTextField(
                        value = editNombre,
                        onValueChange = { editNombre = it },
                        label = { Text("Nombre completo") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editCorreo,
                        onValueChange = { editCorreo = it },
                        label = { Text("Correo electrónico") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editTelefono,
                        onValueChange = { editTelefono = it },
                        label = { Text("Teléfono de contacto") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editEspecialidad,
                        onValueChange = { editEspecialidad = it },
                        label = { Text("Especialidad / Ciudad") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (usuarioIdRemoto != null) {
                        Text(
                            text = "Dirección",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        SelectorDireccion(
                            estado = direccionState,
                            onRegionChange = direccionViewModel::onRegionChange,
                            onComunaChange = direccionViewModel::onComunaChange,
                            onDireccionChange = direccionViewModel::onDireccionChange
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (usuarioIdRemoto != null && !direccionViewModel.validar(obligatoria = false)) {
                            return@Button
                        }
                        mainViewModel.actualizarDatosCuenta(
                            nombre = editNombre,
                            correo = editCorreo,
                            telefono = editTelefono,
                            especialidad = editEspecialidad
                        )
                        usuarioIdRemoto?.let { id ->
                            authViewModel.actualizarCuenta(
                                id, editNombre, editCorreo, editTelefono, editEspecialidad,
                                region = direccionState.region,
                                comuna = direccionState.comuna,
                                direccion = direccionState.direccion
                            )
                        } ?: Toast.makeText(context, "Datos de cuenta actualizados", Toast.LENGTH_SHORT).show()
                        mostrarDialogoGestionCuenta = false
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = MartiniGreen)
                ) {
                    Text("Guardar cambios", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoGestionCuenta = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (mostrarDialogoVisibilidad) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoVisibilidad = false },
            title = {
                Text(
                    text = "Visibilidad del perfil",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Configura quién puede ver tu perfil y tus recetas.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    SettingsSwitchRow(
                        titulo = "Perfil público",
                        subtitulo = "Muestra tus recetas a otros usuarios de la app.",
                        checked = perfilPublicoComunidad,
                        onCheckedChange = { configuracionViewModel.togglePerfilPublicoComunidad() }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { mostrarDialogoVisibilidad = false },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = MartiniGreen)
                ) {
                    Text("Listo", color = Color.White)
                }
            }
        )
    }

    if (mostrarDialogoNotificaciones) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoNotificaciones = false },
            title = {
                Text(
                    text = "Notificaciones y avisos",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SettingsSwitchRow(
                        titulo = "Notificaciones Push",
                        subtitulo = "Alertas generales en el dispositivo",
                        checked = notifPushGeneral,
                        onCheckedChange = { configuracionViewModel.toggleNotifPushGeneral() }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    SettingsSwitchRow(
                        titulo = "Recetas y Cursos",
                        subtitulo = "Nuevas fórmulas oficiales ✓ Martini y clases",
                        checked = notifPushGeneral && notifRecetasYCursos,
                        enabled = notifPushGeneral,
                        onCheckedChange = { configuracionViewModel.toggleNotifRecetasYCursos() }
                    )
                    SettingsSwitchRow(
                        titulo = "Catálogo profesional",
                        subtitulo = "Lanzamientos de Ariba, Caravella y Decor Up",
                        checked = notifPushGeneral && notifCatalogoProductos,
                        enabled = notifPushGeneral,
                        onCheckedChange = { configuracionViewModel.toggleNotifCatalogoProductos() }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    SettingsSwitchRow(
                        titulo = "Boletín por correo",
                        subtitulo = "Resumen técnico mensual y recetarios descargables",
                        checked = boletinCorreo,
                        onCheckedChange = { configuracionViewModel.toggleBoletinCorreo() }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { mostrarDialogoNotificaciones = false },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = MartiniGreen)
                ) {
                    Text("Cerrar", color = Color.White)
                }
            }
        )
    }

    if (mostrarDialogoPrivacidad) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoPrivacidad = false },
            title = {
                Text(
                    text = "Privacidad y datos",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Controla los permisos otorgados y la gestión de tu información personal.",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    SettingsActionRow(
                        icon = Icons.Default.CameraAlt,
                        iconTint = MartiniGreen,
                        titulo = "Permisos del dispositivo",
                        subtitulo = "Cámara y almacenamiento en ajustes del sistema Android",
                        onClick = {
                            val intent = Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null)
                            )
                            context.startActivity(intent)
                        }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                    SettingsActionRow(
                        icon = Icons.Default.Download,
                        iconTint = MartiniGreen,
                        titulo = "Descargar copia de mis datos",
                        subtitulo = "Exportar resumen de recetas subidas, colecciones y notas",
                        onClick = {
                            val propias = todasLasRecetas.count { it.esPropiaUsuario }
                            val guardadas = recetasGuardadasIds.size
                            val carpetas = carpetasUsuario.size
                            Toast.makeText(
                                context,
                                "Copia de datos generada: $propias recetas subidas, $guardadas guardadas y $carpetas carpetas",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { mostrarDialogoPrivacidad = false },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = MartiniGreen)
                ) {
                    Text("Listo", color = Color.White)
                }
            }
        )
    }

    if (mostrarDialogoAlmacenamiento) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoAlmacenamiento = false },
            title = {
                Text(
                    text = "Almacenamiento y caché",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Archivos temporales y fotos",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Espacio ocupado: ${formatearTamanoCache(tamanoCacheBytes)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                            )
                        }
                        Button(
                            onClick = {
                                limpiarArchivosTemporales(context.cacheDir)
                                tamanoCacheBytes = calcularBytesDirectorio(context.cacheDir)
                                Toast.makeText(context, "Caché liberada correctamente", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = MartiniGreen)
                        ) {
                            Text("Limpiar", color = Color.White)
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                    SettingsSwitchRow(
                        titulo = "Videos en HD solo con Wi-Fi",
                        subtitulo = "Ahorra datos móviles al ver clases de Martini Academy",
                        checked = altaCalidadSoloWifi,
                        onCheckedChange = { configuracionViewModel.toggleAltaCalidadSoloWifi() }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { mostrarDialogoAlmacenamiento = false },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = MartiniGreen)
                ) {
                    Text("Listo", color = Color.White)
                }
            }
        )
    }

    if (mostrarDialogoSeguridad) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoSeguridad = false },
            title = {
                Text(
                    text = "Seguridad e inicio de sesión",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SettingsActionRow(
                        icon = Icons.Default.Lock,
                        iconTint = MartiniGreen,
                        titulo = "Cambiar contraseña",
                        subtitulo = "Actualiza tu contraseña de acceso",
                        onClick = {
                            mostrarDialogoSeguridad = false
                            mostrarDialogoPassword = true
                        }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                    SettingsActionRow(
                        icon = Icons.Default.Security,
                        iconTint = MartiniGreen,
                        titulo = "Sesiones activas",
                        subtitulo = "Este dispositivo Android • Santiago, CL",
                        badgeText = if (sesionActiva) "Activa" else "Invitado",
                        onClick = {
                            Toast.makeText(context, "1 dispositivo conectado actualmente", Toast.LENGTH_SHORT).show()
                        }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Autenticación en dos pasos (2FA)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Código SMS al iniciar sesión",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MartiniGreenContainer.copy(alpha = 0.7f)
                        ) {
                            Text(
                                text = "Activado",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MartiniGreenDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { mostrarDialogoSeguridad = false },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = MartiniGreen)
                ) {
                    Text("Listo", color = Color.White)
                }
            }
        )
    }

    if (mostrarPanelRoles && rol.puedeCambiarRoles) {
        AdministracionRolesDialogo(
            usuarioIdActual = usuarioIdRemoto,
            rolActual = rol,
            onCerrar = { mostrarPanelRoles = false }
        )
    }

    if (mostrarDialogoPassword) {
        var passActual by remember { mutableStateOf("") }
        var passNueva by remember { mutableStateOf("") }
        var passConfirmar by remember { mutableStateOf("") }
        var errorPass by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { mostrarDialogoPassword = false },
            title = {
                Text(
                    text = "Cambiar contraseña",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = passActual,
                        onValueChange = {
                            passActual = it
                            errorPass = null
                        },
                        label = { Text("Contraseña actual") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = passNueva,
                        onValueChange = {
                            passNueva = it
                            errorPass = null
                        },
                        label = { Text("Nueva contraseña (mín. 6 caracteres)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = passConfirmar,
                        onValueChange = {
                            passConfirmar = it
                            errorPass = null
                        },
                        label = { Text("Confirmar nueva contraseña") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (errorPass != null) {
                        Text(
                            text = errorPass!!,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        when {
                            passNueva.length < 6 -> errorPass = "La nueva contraseña debe tener al menos 6 caracteres."
                            passNueva != passConfirmar -> errorPass = "Las contraseñas no coinciden."
                            else -> {
                                mostrarDialogoPassword = false
                                Toast.makeText(context, "Contraseña actualizada correctamente", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = MartiniGreen)
                ) {
                    Text("Actualizar", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoPassword = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (mostrarDialogoCerrarSesion) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoCerrarSesion = false },
            title = {
                Text(
                    text = "¿Cerrar sesión?",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = "¿Deseas cerrar tu sesión activa de ${if (sesionActiva) nombreUsuario else "pastelero"} en este dispositivo?",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        mainViewModel.cerrarSesion()
                        onCerrarSesion()
                        mostrarDialogoCerrarSesion = false
                        onBack()
                        Toast.makeText(context, "Sesión cerrada", Toast.LENGTH_SHORT).show()
                        mainViewModel.navigateTo(Screen.Login)
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = MartiniGreen)
                ) {
                    Text("Cerrar sesión", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoCerrarSesion = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (mostrarDialogoEliminarCuenta) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoEliminarCuenta = false },
            title = {
                Text(
                    text = "¿Eliminar tu cuenta?",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = "Se cerrará tu sesión activa y se restablecerán tus datos personales de perfil en este dispositivo.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        usuarioIdRemoto?.let { id -> authViewModel.eliminarCuenta(id) }
                        mainViewModel.eliminarCuentaUsuario()
                        cursosViewModel.cancelarSuscripcionPro()
                        onCerrarSesion()
                        mostrarDialogoEliminarCuenta = false
                        Toast.makeText(context, "Cuenta eliminada y sesión cerrada", Toast.LENGTH_SHORT).show()
                        mainViewModel.navigateTo(Screen.Login)
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar cuenta", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoEliminarCuenta = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (mostrarDialogoFaq) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoFaq = false },
            title = {
                Text(
                    text = "Preguntas frecuentes",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FaqItem(
                        pregunta = "¿Qué significa el sello ✓ de palomita blanca en Descubre?",
                        respuesta = "Indica que la receta fue formulada y verificada por el equipo técnico de Master Martini Chile con proporciones exactas de línea profesional."
                    )
                    FaqItem(
                        pregunta = "¿Cómo organizo mis recetas guardadas?",
                        respuesta = "En tu perfil entra a la pestaña Guardadas: la carpeta 'Todas' agrupa todo lo guardado y con el ícono de carpeta puedes crear colecciones propias."
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { mostrarDialogoFaq = false },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = MartiniGreen)
                ) {
                    Text("Entendido", color = Color.White)
                }
            }
        )
    }

    if (mostrarDialogoLegal) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoLegal = false },
            title = {
                Text(
                    text = "Información legal y versión",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "App Master Martini Chile • Grupo Unigrà",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "• Términos de uso: Las fichas técnicas y formulaciones oficiales pertenecen a Master Martini / Unigrà.\n• Privacidad: Las fotografías capturadas con Cámara o Galería se procesan localmente mediante FileProvider seguro.\n• Licencias Open Source: Jetpack Compose Material 3, AndroidX Navigation, DataStore Preferences y Coil.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                    Text(
                        text = "Versión actual: 2.4.0 (Build Grupo 9)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MartiniGreen
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { mostrarDialogoLegal = false },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = MartiniGreen)
                ) {
                    Text("Cerrar", color = Color.White)
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp)),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver al perfil",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Text(
                    text = "Tu cuenta",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.size(40.dp))
            }

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        MartiniProfileAvatar(
                            avatarUri = imagenUri,
                            size = 64.dp
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (sesionActiva) nombreUsuario else "Invitado",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "@${if (sesionActiva) handleUsuario else "invitado"}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                            )
                            InsigniaRol(rol = rol)
                        }
                    }

                    Button(
                        onClick = onVerPerfil,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Text(
                            text = "Ver perfil",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp
                            )
                        )
                    }
                }
            }

            PinterestSectionHeader("Configuración")

            PinterestSettingsItem(
                titulo = "Gestión de la cuenta",
                subtitulo = "Nombre, correo, teléfono y dirección",
                onClick = { mostrarDialogoGestionCuenta = true }
            )

            PinterestSettingsItem(
                titulo = "Visibilidad del perfil",
                subtitulo = "Perfil público",
                onClick = { mostrarDialogoVisibilidad = true }
            )

            PinterestSettingsItem(
                titulo = "Notificaciones",
                subtitulo = "Alertas push, recetas, cursos y boletín",
                onClick = { mostrarDialogoNotificaciones = true }
            )

            PinterestSettingsItem(
                titulo = "Privacidad y datos",
                subtitulo = "Permisos de cámara y copia de datos",
                onClick = { mostrarDialogoPrivacidad = true }
            )

            PinterestSettingsItem(
                titulo = "Almacenamiento y rendimiento",
                subtitulo = "Caché temporal y ahorro de datos móviles",
                onClick = { mostrarDialogoAlmacenamiento = true }
            )

            if (rol.puedeCambiarRoles) {
                PinterestSectionHeader("Administración")

                PinterestSettingsItem(
                    titulo = "Gestionar roles",
                    subtitulo = if (usuarioIdRemoto != null) "Cambia el rol de las cuentas de Master Martini"
                    else "Requiere iniciar sesión con el servidor",
                    onClick = { mostrarPanelRoles = true }
                )
            }

            PinterestSectionHeader("Inicio de sesión y seguridad")

            PinterestSettingsItem(
                titulo = "Seguridad",
                subtitulo = "Cambio de contraseña y sesiones activas",
                onClick = { mostrarDialogoSeguridad = true }
            )

            PinterestSettingsItem(
                titulo = "Apariencia (Tema)",
                subtitulo = if (modoOscuroActivo) "Modo oscuro activo" else "Modo claro activo",
                trailingContent = {
                    Switch(
                        checked = modoOscuroActivo,
                        onCheckedChange = { onToggleModoOscuro() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MartiniKhaki,
                            checkedTrackColor = MartiniGreen
                        )
                    )
                },
                onClick = { onToggleModoOscuro() }
            )

            AnimatedVisibility(visible = mostrarMensajeGuardado) {
                Text(
                    text = "✓ Preferencia de tema guardada en DataStore",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (modoOscuroActivo) MartiniKhaki else MartiniGreen,
                    modifier = Modifier.padding(start = 2.dp)
                )
            }

            PinterestSectionHeader("Soporte y ayuda")

            PinterestSettingsItem(
                titulo = "Centro de ayuda (FAQ)",
                subtitulo = "Preguntas técnicas y formulaciones",
                onClick = { mostrarDialogoFaq = true }
            )

            PinterestSettingsItem(
                titulo = "Contacto con soporte técnico",
                subtitulo = "Atención Master Martini Chile",
                onClick = onIrContacto
            )

            PinterestSettingsItem(
                titulo = "Información legal y versión",
                subtitulo = "Términos, licencias • v2.4.0",
                onClick = { mostrarDialogoLegal = true }
            )

            PinterestSettingsItem(
                titulo = "Cambiar de cuenta / Login",
                subtitulo = "Iniciar sesión con otra cuenta o crear cuenta",
                onClick = { mainViewModel.navigateTo(Screen.Login) }
            )

            PinterestSettingsItem(
                titulo = "Cerrar sesión",
                subtitulo = "Finalizar sesión en este dispositivo",
                onClick = { mostrarDialogoCerrarSesion = true }
            )

            PinterestSettingsItem(
                titulo = "Eliminar cuenta",
                subtitulo = "Restablecer datos locales de la cuenta",
                isDestructive = true,
                onClick = { mostrarDialogoEliminarCuenta = true }
            )

            Spacer(modifier = Modifier.height(20.dp))
        }

    }
}

@Composable
private fun InsigniaRol(rol: Rol) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (rol == Rol.INVITADO) MaterialTheme.colorScheme.surfaceVariant else MartiniGreen,
        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
    ) {
        Text(
            text = rol.etiqueta,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (rol == Rol.INVITADO) MaterialTheme.colorScheme.onSurfaceVariant else Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun PinterestSectionHeader(titulo: String) {
    Text(
        text = titulo,
        style = MaterialTheme.typography.bodySmall.copy(
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.5.sp
        ),
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.60f),
        modifier = Modifier.padding(start = 2.dp, top = 10.dp, bottom = 2.dp)
    )
}

@Composable
private fun PinterestSettingsItem(
    titulo: String,
    subtitulo: String? = null,
    isDestructive: Boolean = false,
    trailingContent: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp, horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.5.sp
                ),
                color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground
            )
            if (subtitulo != null) {
                Text(
                    text = subtitulo,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f)
                )
            }
        }

        if (trailingContent != null) {
            trailingContent()
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.40f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SettingsSectionHeader(titulo: String) {
    Text(
        text = titulo,
        style = MaterialTheme.typography.titleSmall.copy(
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp
        ),
        color = MartiniGreen,
        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
    )
}

@Composable
private fun SettingsSwitchRow(
    titulo: String,
    subtitulo: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.45f)
            )
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 0.65f else 0.38f)
            )
        }
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = { onCheckedChange() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MartiniGreen
            )
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    iconTint: Color,
    titulo: String,
    subtitulo: String? = null,
    badgeText: String? = null,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(21.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
                if (subtitulo != null) {
                    Text(
                        text = subtitulo,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (badgeText != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MartiniGreenContainer.copy(alpha = 0.7f)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MartiniGreen,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun FaqItem(pregunta: String, respuesta: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = pregunta,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = respuesta,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
        )
    }
}

private fun calcularBytesDirectorio(dir: File?): Long {
    if (dir == null || !dir.exists()) return 0L
    return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
}

private fun limpiarArchivosTemporales(cacheDir: File?) {
    cacheDir?.listFiles()?.forEach { archivo ->
        if (archivo.isFile) {
            archivo.delete()
        }
    }
}

private fun formatearTamanoCache(bytes: Long): String {
    return when {
        bytes <= 0L -> "0 KB"
        bytes < 1024L * 1024L -> "${(bytes / 1024L).coerceAtLeast(1L)} KB"
        else -> String.format("%.1f MB", bytes / (1024f * 1024f))
    }
}

@Preview(showBackground = true)
@Composable
fun PerfilFotoScreenPreview() {
    AppMasterMartini_Grupo9Theme {
        PerfilFotoScreen()
    }
}
