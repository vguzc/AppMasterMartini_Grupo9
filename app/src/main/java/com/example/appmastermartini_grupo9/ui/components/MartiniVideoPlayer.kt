package com.example.appmastermartini_grupo9.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Build
import android.view.ViewGroup
import android.view.WindowManager
import androidx.annotation.OptIn
import androidx.annotation.RawRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeMute
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.RawResourceDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.appmastermartini_grupo9.model.OrientacionVideo
import com.example.appmastermartini_grupo9.model.ProporcionVideo
import kotlinx.coroutines.delay

/**
 * Reproductor único de la app. Muestra el video completo en su proporción real
 * (el contenedor toma el alto que corresponde al ancho, sin pasar de [altoMaximo];
 * si no calza, relleno negro) y tiene pantalla completa, que gira según el video y
 * usa el mismo player, así que no se pierde la posición.
 *
 * Acepta un recurso `R.raw` ([videoRes]) o una URI ([videoUri], por ejemplo
 * `http://10.0.2.2:8082/media/<uuid>.mp4`).
 *
 * @param altoMaximo alto máximo del contenedor; sin valor, el 60% del alto de la pantalla.
 */
@OptIn(UnstableApi::class)
@Composable
fun MartiniVideoPlayer(
    modifier: Modifier = Modifier,
    @RawRes videoRes: Int = 0,
    videoUri: Uri? = null,
    autoPlay: Boolean = true,
    initialMuted: Boolean = false,
    contentDescription: String = "Video de receta",
    altoMaximo: Dp = Dp.Unspecified,
    onReproducir: () -> Unit = {}
) {
    val context = LocalContext.current

    val mediaUri: Uri? = remember(videoRes, videoUri) {
        when {
            videoUri != null -> videoUri
            videoRes != 0 -> RawResourceDataSource.buildRawResourceUri(videoRes)
            else -> null
        }
    }

    if (mediaUri == null) return

    var isPlaying by remember { mutableStateOf(autoPlay) }
    var isMuted by remember { mutableStateOf(initialMuted) }
    var showPlayPauseIndicator by remember { mutableStateOf(false) }
    var pantallaCompleta by remember { mutableStateOf(false) }
    var proporcion by remember(mediaUri) { mutableFloatStateOf(ProporcionVideo.PROPORCION_POR_DEFECTO) }

    val exoPlayer = remember(context, mediaUri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(mediaUri))
            prepare()
            playWhenReady = autoPlay
            repeatMode = Player.REPEAT_MODE_ALL
            volume = if (initialMuted) 0f else 1f
        }
    }

    LaunchedEffect(showPlayPauseIndicator) {
        if (showPlayPauseIndicator) {
            delay(700)
            showPlayPauseIndicator = false
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                exoPlayer.pause()
                isPlaying = false
            }
        }
        val escuchaTamano = object : Player.Listener {
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    proporcion = ProporcionVideo.proporcion(
                        anchoVideo = videoSize.width,
                        altoVideo = videoSize.height,
                        rotacionSinAplicar = videoSize.unappliedRotationDegrees,
                        proporcionPixel = videoSize.pixelWidthHeightRatio
                    )
                }
            }

            override fun onIsPlayingChanged(reproduciendo: Boolean) {
                if (reproduciendo) isPlaying = true
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        exoPlayer.addListener(escuchaTamano)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            exoPlayer.removeListener(escuchaTamano)
            exoPlayer.release()
        }
    }

    val alternarReproduccion = {
        if (exoPlayer.isPlaying) {
            exoPlayer.pause()
            isPlaying = false
        } else {
            exoPlayer.play()
            isPlaying = true
            onReproducir()
        }
        showPlayPauseIndicator = true
    }
    val alternarSilencio = {
        isMuted = !isMuted
        exoPlayer.volume = if (isMuted) 0f else 1f
    }

    val altoPantalla = LocalConfiguration.current.screenHeightDp.dp
    val altoTope = if (altoMaximo == Dp.Unspecified) altoPantalla * 0.6f else altoMaximo

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val topeReal = if (constraints.hasBoundedHeight) minOf(altoTope, maxHeight) else altoTope
        val alto = ProporcionVideo.altoContenedor(maxWidth.value, proporcion, topeReal.value).dp

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(alto)
                .background(Color.Black)
                .semantics { this.contentDescription = contentDescription }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = alternarReproduccion
                )
        ) {
            AndroidView(
                factory = { ctx -> crearVistaVideo(ctx) },
                update = { vista -> vista.player = if (pantallaCompleta) null else exoPlayer },
                onRelease = { vista -> vista.player = null },
                modifier = Modifier.fillMaxSize()
            )

            IndicadorReproduccion(
                visible = showPlayPauseIndicator && !pantallaCompleta,
                reproduciendo = isPlaying,
                modifier = Modifier.align(Alignment.Center)
            )

            ControlesVideo(
                silenciado = isMuted,
                pantallaCompleta = false,
                onSilencio = alternarSilencio,
                onPantallaCompleta = { pantallaCompleta = true },
                modifier = Modifier.align(Alignment.BottomEnd)
            )
        }
    }

    if (pantallaCompleta) {
        VideoPantallaCompleta(
            exoPlayer = exoPlayer,
            orientacion = ProporcionVideo.orientacionPantallaCompleta(proporcion),
            silenciado = isMuted,
            reproduciendo = isPlaying,
            mostrarIndicador = showPlayPauseIndicator,
            onTocar = alternarReproduccion,
            onSilencio = alternarSilencio,
            onSalir = { pantallaCompleta = false }
        )
    }
}

@OptIn(UnstableApi::class)
private fun crearVistaVideo(ctx: Context): PlayerView =
    PlayerView(ctx).apply {
        useController = false
        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
        setShutterBackgroundColor(android.graphics.Color.BLACK)
        setBackgroundColor(android.graphics.Color.BLACK)
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
    }

/**
 * Pantalla completa en un diálogo que ocupa toda la ventana: oculta las barras del
 * sistema y gira la actividad según el video. Al salir (atrás o el botón) devuelve
 * la orientación anterior. El player es el mismo de la vista normal.
 */
@Composable
private fun VideoPantallaCompleta(
    exoPlayer: ExoPlayer,
    orientacion: OrientacionVideo,
    silenciado: Boolean,
    reproduciendo: Boolean,
    mostrarIndicador: Boolean,
    onTocar: () -> Unit,
    onSilencio: () -> Unit,
    onSalir: () -> Unit
) {
    val actividad = LocalContext.current.buscarActividad()

    DisposableEffect(actividad, orientacion) {
        val anterior = actividad?.requestedOrientation
        actividad?.requestedOrientation = when (orientacion) {
            OrientacionVideo.HORIZONTAL -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            OrientacionVideo.VERTICAL -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        onDispose {
            if (actividad != null && anterior != null) actividad.requestedOrientation = anterior
        }
    }

    Dialog(
        onDismissRequest = onSalir,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val ventana = (LocalView.current.parent as? DialogWindowProvider)?.window
        DisposableEffect(ventana) {
            ventana?.let { w ->
                w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                w.setDimAmount(0f)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    w.attributes = w.attributes.apply {
                        layoutInDisplayCutoutMode =
                            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                    }
                }
                WindowCompat.setDecorFitsSystemWindows(w, false)
                WindowCompat.getInsetsController(w, w.decorView).apply {
                    systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    hide(WindowInsetsCompat.Type.systemBars())
                }
            }
            onDispose { }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onTocar
                )
        ) {
            AndroidView(
                factory = { ctx -> crearVistaVideo(ctx).apply { player = exoPlayer } },
                onRelease = { vista -> vista.player = null },
                modifier = Modifier.fillMaxSize()
            )

            IndicadorReproduccion(
                visible = mostrarIndicador,
                reproduciendo = reproduciendo,
                modifier = Modifier.align(Alignment.Center)
            )

            ControlesVideo(
                silenciado = silenciado,
                pantallaCompleta = true,
                onSilencio = onSilencio,
                onPantallaCompleta = onSalir,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
            )
        }
    }
}

@Composable
private fun IndicadorReproduccion(visible: Boolean, reproduciendo: Boolean, modifier: Modifier) {
    AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut(), modifier = modifier) {
        Surface(
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.55f),
            modifier = Modifier.size(54.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (reproduciendo) Icons.Default.PlayArrow else Icons.Default.Pause,
                    contentDescription = if (reproduciendo) "Reproduciendo" else "Pausado",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
private fun ControlesVideo(
    silenciado: Boolean,
    pantallaCompleta: Boolean,
    onSilencio: () -> Unit,
    onPantallaCompleta: () -> Unit,
    modifier: Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.padding(10.dp)
    ) {
        BotonVideo(
            icono = if (silenciado) Icons.AutoMirrored.Filled.VolumeMute else Icons.AutoMirrored.Filled.VolumeUp,
            descripcion = if (silenciado) "Activar audio" else "Silenciar",
            onClick = onSilencio
        )
        BotonVideo(
            icono = if (pantallaCompleta) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
            descripcion = if (pantallaCompleta) "Salir de pantalla completa" else "Pantalla completa",
            onClick = onPantallaCompleta
        )
    }
}

@Composable
private fun BotonVideo(icono: ImageVector, descripcion: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.52f),
        modifier = Modifier.size(36.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icono,
                contentDescription = descripcion,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private tailrec fun Context.buscarActividad(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.buscarActividad()
    else -> null
}
