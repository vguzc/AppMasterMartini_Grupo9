package com.example.appmastermartini_grupo9

import android.app.KeyguardManager
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.appmastermartini_grupo9.model.Rol
import com.example.appmastermartini_grupo9.navigation.NavigationEvent
import com.example.appmastermartini_grupo9.navigation.Screen
import com.example.appmastermartini_grupo9.ui.screens.CrearRecetaScreen
import com.example.appmastermartini_grupo9.ui.screens.FontSizeOnboardingScreen
import com.example.appmastermartini_grupo9.ui.screens.HomeScreen
import com.example.appmastermartini_grupo9.ui.screens.LoginRegistroScreen
import com.example.appmastermartini_grupo9.ui.screens.ModoAuth
import com.example.appmastermartini_grupo9.ui.screens.CursosScreen
import com.example.appmastermartini_grupo9.ui.screens.EditorCursoScreen
import com.example.appmastermartini_grupo9.ui.screens.PerfilCreadorScreen
import com.example.appmastermartini_grupo9.ui.screens.PerfilFotoScreen
import com.example.appmastermartini_grupo9.ui.screens.PostresMundoScreen
import com.example.appmastermartini_grupo9.ui.screens.ProfileScreen
import com.example.appmastermartini_grupo9.ui.screens.RecetaDetalleScreen
import com.example.appmastermartini_grupo9.ui.screens.RecetasScreen
import com.example.appmastermartini_grupo9.ui.screens.SettingsScreen
import com.example.appmastermartini_grupo9.ui.screens.SplashScreen
import com.example.appmastermartini_grupo9.ui.theme.AppMasterMartini_Grupo9Theme
import com.example.appmastermartini_grupo9.viewmodel.AuthViewModel
import com.example.appmastermartini_grupo9.viewmodel.ColeccionesViewModel
import com.example.appmastermartini_grupo9.viewmodel.ComunidadViewModel
import com.example.appmastermartini_grupo9.viewmodel.ConfiguracionViewModel
import com.example.appmastermartini_grupo9.viewmodel.CursosViewModel
import com.example.appmastermartini_grupo9.viewmodel.EditorCursoViewModel
import com.example.appmastermartini_grupo9.viewmodel.EstadoViewModel
import com.example.appmastermartini_grupo9.viewmodel.MainViewModel
import com.example.appmastermartini_grupo9.viewmodel.PerfilViewModel
import com.example.appmastermartini_grupo9.viewmodel.PostresViewModel
import com.example.appmastermartini_grupo9.viewmodel.RecetasDescubreViewModel
import com.example.appmastermartini_grupo9.viewmodel.UsuarioViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first

class MainActivity : ComponentActivity() {

    private val permisoRedLocal = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (!concedido) {
            Toast.makeText(
                this,
                "Sin acceso a la red local la app no podrá conectarse a los microservicios",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun pedirPermisoRedLocal() {
        val permiso = "android.permission.ACCESS_LOCAL_NETWORK"
        if (Build.VERSION.SDK_INT >= 37 &&
            ContextCompat.checkSelfPermission(this, permiso) != PackageManager.PERMISSION_GRANTED
        ) {
            permisoRedLocal.launch(permiso)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        getSystemService(KeyguardManager::class.java)?.requestDismissKeyguard(this, null)

        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        enableEdgeToEdge()
        pedirPermisoRedLocal()
        setContent {
            val mainViewModel: MainViewModel = viewModel()
            val recetasViewModel: RecetasDescubreViewModel = viewModel(factory = RecetasDescubreViewModel.Factory)
            val coleccionesViewModel: ColeccionesViewModel = viewModel()
            val comunidadViewModel: ComunidadViewModel = viewModel()
            val configuracionViewModel: ConfiguracionViewModel = viewModel()
            val cursosViewModel: CursosViewModel = viewModel()
            val editorCursoViewModel: EditorCursoViewModel = viewModel(factory = EditorCursoViewModel.Factory)
            val usuarioViewModel: UsuarioViewModel = viewModel()
            val estadoViewModel: EstadoViewModel = viewModel()
            val perfilViewModel: PerfilViewModel = viewModel()
            val authViewModel: AuthViewModel = viewModel()
            val postresViewModel: PostresViewModel = viewModel()
            val nombreSesion by mainViewModel.nombreUsuario.collectAsState()
            val usuarioIdRemoto by mainViewModel.usuarioIdRemoto.collectAsState()
            val rolSesion by mainViewModel.rol.collectAsState()
            val propietarioContenido by mainViewModel.propietarioContenido.collectAsState()

            val modoOscuroDataStore by estadoViewModel.activo.collectAsState()
            val sesionIniciadaDataStore by estadoViewModel.sesionIniciada.collectAsState()
            val usarModoOscuro = modoOscuroDataStore ?: isSystemInDarkTheme()

            val escalaFuente by estadoViewModel.escalaFuente.collectAsState()
            val onboardingFuenteMostrado by estadoViewModel.onboardingFuenteMostrado.collectAsState()

            LaunchedEffect(sesionIniciadaDataStore) {
                if (sesionIniciadaDataStore == true) {
                    mainViewModel.establecerUsuarioRemoto(estadoViewModel.usuarioIdGuardado.first())
                    estadoViewModel.usuarioGuardado.collectLatest { (nombre, correo, handle) ->
                        if (nombre.isNotBlank() && correo.isNotBlank()) {
                            // Se lee en cada cambio: al entrar con otra cuenta no debe quedar el rol de la anterior.
                            val rolGuardado = Rol.desdeTexto(estadoViewModel.rolGuardado.first())
                            mainViewModel.iniciarSesionConDatos(nombre, correo, handle, rol = rolGuardado)
                        }
                    }
                }
            }

            LaunchedEffect(propietarioContenido) {
                propietarioContenido?.let { nombre ->
                    comunidadViewModel.sincronizarConUsuario(nombre)
                }
            }

            LaunchedEffect(usuarioIdRemoto) {
                cursosViewModel.establecerUsuario(usuarioIdRemoto)
            }
            LaunchedEffect(usuarioIdRemoto, rolSesion) {
                recetasViewModel.establecerSesion(usuarioIdRemoto, rolSesion)
            }
            LaunchedEffect(usuarioIdRemoto, rolSesion) {
                cursosViewModel.establecerRol(rolSesion)
                editorCursoViewModel.establecerSesion(usuarioIdRemoto, rolSesion)
            }
            val mensajeEditorCurso = editorCursoViewModel.uiState.collectAsState().value.mensaje
            LaunchedEffect(mensajeEditorCurso) {
                mensajeEditorCurso?.let {
                    Toast.makeText(this@MainActivity, it, Toast.LENGTH_LONG).show()
                    editorCursoViewModel.mensajeMostrado()
                }
            }
            val mensajeRecetas = recetasViewModel.uiState.collectAsState().value.mensaje
            LaunchedEffect(mensajeRecetas) {
                mensajeRecetas?.let {
                    Toast.makeText(this@MainActivity, it, Toast.LENGTH_LONG).show()
                    recetasViewModel.mensajeMostrado()
                }
            }
            LaunchedEffect(nombreSesion) {
                cursosViewModel.establecerNombre(nombreSesion)
            }

            AppMasterMartini_Grupo9Theme(darkTheme = usarModoOscuro) {
                val densityActual = LocalDensity.current
                CompositionLocalProvider(
                    LocalDensity provides Density(
                        density = densityActual.density,
                        fontScale = densityActual.fontScale * escalaFuente
                    )
                ) {
                    val navController = rememberNavController()

                LaunchedEffect(key1 = Unit) {
                    mainViewModel.navigationEvents.collectLatest { event ->
                        when (event) {
                            is NavigationEvent.NavigateTo -> {
                                if (event.route == Screen.Home) {
                                    val popped = navController.popBackStack(Screen.Home.route, inclusive = false)
                                    if (!popped) {
                                        navController.navigate(Screen.Home.route) {
                                            launchSingleTop = true
                                        }
                                    }
                                } else {
                                    navController.navigate(route = event.route.route) {
                                        event.popUpToRoute?.let { popup ->
                                            popUpTo(route = popup.route) {
                                                inclusive = event.inclusive
                                                saveState = true
                                            }
                                        }
                                        launchSingleTop = event.singleTop
                                        restoreState = event.popUpToRoute != null
                                    }
                                }
                            }
                            is NavigationEvent.PopBackStack -> {
                                navController.popBackStack()
                            }
                            is NavigationEvent.NavigateUp -> {
                                navController.navigateUp()
                            }
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Splash.route,
                        enterTransition = { fadeIn(animationSpec = tween(200)) },
                        exitTransition = { fadeOut(animationSpec = tween(180)) }
                    ) {
                        composable(route = Screen.Splash.route) {
                            SplashScreen(
                                onSplashFinished = {
                                    val destino = when {
                                        onboardingFuenteMostrado != true -> Screen.FontOnboarding.route
                                        sesionIniciadaDataStore == true -> Screen.Home.route
                                        else -> Screen.Login.route
                                    }
                                    navController.navigate(destino) {
                                        popUpTo(Screen.Splash.route) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable(route = Screen.FontOnboarding.route) {
                            FontSizeOnboardingScreen(
                                escalaActual = escalaFuente,
                                onConfirmarEscala = { escalaElegida ->
                                    estadoViewModel.guardarEscalaFuente(escalaElegida)
                                    estadoViewModel.marcarOnboardingFuenteMostrado()
                                    val destino = if (sesionIniciadaDataStore == true) {
                                        Screen.Home.route
                                    } else {
                                        Screen.Login.route
                                    }
                                    navController.navigate(destino) {
                                        popUpTo(Screen.FontOnboarding.route) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                },
                                onOmitir = {
                                    estadoViewModel.marcarOnboardingFuenteMostrado()
                                    val destino = if (sesionIniciadaDataStore == true) {
                                        Screen.Home.route
                                    } else {
                                        Screen.Login.route
                                    }
                                    navController.navigate(destino) {
                                        popUpTo(Screen.FontOnboarding.route) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }
                        composable(route = Screen.Home.route) {
                            HomeScreen(
                                viewModel = mainViewModel,
                                recetasViewModel = recetasViewModel,
                                coleccionesViewModel = coleccionesViewModel
                            )
                        }

                        composable(route = Screen.Recetas.route) {
                            RecetasScreen(
                                viewModel = mainViewModel,
                                recetasViewModel = recetasViewModel,
                                coleccionesViewModel = coleccionesViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(route = Screen.Profile.route) {
                            ProfileScreen(
                                navController = navController,
                                viewModel = mainViewModel,
                                recetasViewModel = recetasViewModel
                            )
                        }

                        composable(route = Screen.CrearReceta.route) {
                            CrearRecetaScreen(
                                viewModel = mainViewModel,
                                recetasViewModel = recetasViewModel,
                                onClose = { navController.popBackStack() }
                            )
                        }

                        composable(route = Screen.Cursos.route) {
                            val estadoEditor by editorCursoViewModel.uiState.collectAsState()
                            CursosScreen(
                                mainViewModel = mainViewModel,
                                cursosViewModel = cursosViewModel,
                                onCrearCurso = {
                                    editorCursoViewModel.nuevoCurso()
                                    navController.navigate(Screen.EditorCurso.route)
                                },
                                onEditarCurso = { id ->
                                    editorCursoViewModel.editarCurso(id)
                                    navController.navigate(Screen.EditorCurso.route)
                                },
                                onEliminarCurso = { curso ->
                                    editorCursoViewModel.eliminarCurso(curso) { cursosViewModel.cargarCursos() }
                                },
                                eliminandoCursoId = estadoEditor.eliminandoId
                            )
                        }

                        composable(route = Screen.EditorCurso.route) {
                            EditorCursoScreen(
                                editorViewModel = editorCursoViewModel,
                                onCerrar = { navController.popBackStack() },
                                onGuardado = {
                                    cursosViewModel.cargarCursos()
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable(route = Screen.CamaraFoto.route) {
                            PerfilFotoScreen(
                                viewModel = perfilViewModel,
                                mainViewModel = mainViewModel,
                                recetasViewModel = recetasViewModel,
                                coleccionesViewModel = coleccionesViewModel,
                                comunidadViewModel = comunidadViewModel,
                                configuracionViewModel = configuracionViewModel,
                                estadoViewModel = estadoViewModel,
                                cursosViewModel = cursosViewModel
                            )
                        }

                        composable(
                            route = Screen.RecetaDetalle.ROUTE_PATTERN,
                            arguments = listOf(navArgument("recetaId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val recetaId = backStackEntry.arguments?.getInt("recetaId") ?: 100
                            RecetaDetalleScreen(
                                recetaId = recetaId,
                                viewModel = mainViewModel,
                                recetasViewModel = recetasViewModel,
                                coleccionesViewModel = coleccionesViewModel,
                                comunidadViewModel = comunidadViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }


                        composable(
                            route = Screen.PerfilCreador.ROUTE_PATTERN,
                            arguments = listOf(navArgument("autorNombre") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val autorNombre = backStackEntry.arguments?.getString("autorNombre") ?: "Don Saco Roto"
                            PerfilCreadorScreen(
                                autorNombre = autorNombre,
                                mainViewModel = mainViewModel,
                                recetasViewModel = recetasViewModel,
                                coleccionesViewModel = coleccionesViewModel,
                                onBack = {
                                    val popped = navController.popBackStack()
                                    if (!popped) {
                                        mainViewModel.navigateBottomTab(Screen.Home)
                                    }
                                }
                            )
                        }

                        composable(route = Screen.Login.route) {
                            LoginRegistroScreen(
                                navController = navController,
                                mainViewModel = mainViewModel,
                                usuarioViewModel = usuarioViewModel,
                                perfilViewModel = perfilViewModel,
                                estadoViewModel = estadoViewModel,
                                authViewModel = authViewModel,
                                modoInicial = ModoAuth.LOGIN
                            )
                        }

                        composable(route = Screen.Registro.route) {
                            LoginRegistroScreen(
                                navController = navController,
                                mainViewModel = mainViewModel,
                                usuarioViewModel = usuarioViewModel,
                                perfilViewModel = perfilViewModel,
                                estadoViewModel = estadoViewModel,
                                authViewModel = authViewModel,
                                modoInicial = ModoAuth.REGISTRO
                            )
                        }

                        composable(route = Screen.Settings.route) {
                            SettingsScreen(
                                navController = navController,
                                viewModel = mainViewModel,
                                estadoViewModel = estadoViewModel
                            )
                        }

                        composable(route = Screen.PostresMundo.route) {
                            PostresMundoScreen(
                                viewModel = postresViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                    }
                }
            }
        }
    }
}
}
