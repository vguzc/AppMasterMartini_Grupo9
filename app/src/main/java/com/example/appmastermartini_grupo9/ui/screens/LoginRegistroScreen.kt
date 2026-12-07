package com.example.appmastermartini_grupo9.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.appmastermartini_grupo9.model.ValidadorAuth
import com.example.appmastermartini_grupo9.R
import com.example.appmastermartini_grupo9.model.Rol
import com.example.appmastermartini_grupo9.navigation.Screen
import com.example.appmastermartini_grupo9.ui.theme.MartiniGreen
import com.example.appmastermartini_grupo9.ui.theme.MartiniGreenDark
import com.example.appmastermartini_grupo9.ui.utils.ValidacionesChile
import com.example.appmastermartini_grupo9.viewmodel.AuthViewModel
import com.example.appmastermartini_grupo9.viewmodel.DireccionUiState
import com.example.appmastermartini_grupo9.viewmodel.DireccionViewModel
import com.example.appmastermartini_grupo9.ui.components.SelectorDireccion
import com.example.appmastermartini_grupo9.viewmodel.RecuperarClaveViewModel
import com.example.appmastermartini_grupo9.viewmodel.EstadoViewModel
import com.example.appmastermartini_grupo9.viewmodel.MainViewModel
import com.example.appmastermartini_grupo9.viewmodel.PerfilViewModel
import com.example.appmastermartini_grupo9.viewmodel.UsuarioViewModel

enum class ModoAuth {
    LOGIN,
    REGISTRO
}

@Composable
fun LoginRegistroScreen(
    navController: NavController = rememberNavController(),
    mainViewModel: MainViewModel = viewModel(),
    usuarioViewModel: UsuarioViewModel = viewModel(),
    perfilViewModel: PerfilViewModel? = null,
    estadoViewModel: EstadoViewModel? = null,
    authViewModel: AuthViewModel = viewModel(),
    recuperarClaveViewModel: RecuperarClaveViewModel = viewModel(),
    direccionViewModel: DireccionViewModel = viewModel(factory = DireccionViewModel.Factory),
    modoInicial: ModoAuth = ModoAuth.LOGIN
) {
    val context = LocalContext.current
    var modoActual by rememberSaveable { mutableStateOf(modoInicial) }

    val authState by authViewModel.uiState.collectAsState()
    val direccionState by direccionViewModel.uiState.collectAsState()

    LaunchedEffect(authState.usuarioAutenticado) {
        val usuario = authState.usuarioAutenticado ?: return@LaunchedEffect
        val handle = usuario.handle?.removePrefix("@").orEmpty()
        val rolCuenta = Rol.desdeTexto(usuario.rol)
        mainViewModel.iniciarSesionConDatos(
            nombre = usuario.nombre,
            correo = usuario.correo,
            handle = handle,
            especialidad = usuario.tipoNegocio,
            rol = rolCuenta
        )
        mainViewModel.establecerUsuarioRemoto(usuario.id)
        estadoViewModel?.guardarSesion(
            iniciada = true,
            nombre = usuario.nombre,
            correo = usuario.correo,
            handle = handle,
            usuarioId = usuario.id,
            rol = rolCuenta.name
        )
        perfilViewModel?.limpiarImagen()
        Toast.makeText(context, "¡Bienvenido, ${usuario.nombre}!", Toast.LENGTH_SHORT).show()
        authViewModel.autenticacionProcesada()
        navController.navigate(Screen.Home.route) {
            popUpTo(0) { inclusive = true }
        }
    }

    LaunchedEffect(authState.error) {
        authState.error?.let { mensaje ->
            Toast.makeText(context, mensaje, Toast.LENGTH_LONG).show()
            authViewModel.errorMostrado()
        }
    }

    BackHandler(enabled = modoActual == ModoAuth.REGISTRO) {
        modoActual = ModoAuth.LOGIN
    }

    var mostrarDialogoRecuperar by rememberSaveable { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (modoActual == ModoAuth.REGISTRO || navController.previousBackStackEntry != null) {
                IconButton(
                    onClick = {
                        if (modoActual == ModoAuth.REGISTRO) modoActual = ModoAuth.LOGIN
                        else navController.popBackStack()
                    },
                    modifier = Modifier.align(Alignment.Start)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Image(
                painter = painterResource(id = R.drawable.logo_nb),
                contentDescription = "Logo Master Martini",
                modifier = Modifier
                    .width(190.dp)
                    .height(60.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(11.dp))
                        .background(if (modoActual == ModoAuth.LOGIN) MaterialTheme.colorScheme.surface else Color.Transparent)
                        .clickable { modoActual = ModoAuth.LOGIN }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Iniciar Sesión",
                        fontWeight = if (modoActual == ModoAuth.LOGIN) FontWeight.Bold else FontWeight.Medium,
                        color = if (modoActual == ModoAuth.LOGIN) MartiniGreen else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        fontSize = 14.5.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(11.dp))
                        .background(if (modoActual == ModoAuth.REGISTRO) MaterialTheme.colorScheme.surface else Color.Transparent)
                        .clickable { modoActual = ModoAuth.REGISTRO }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Crear Cuenta",
                        fontWeight = if (modoActual == ModoAuth.REGISTRO) FontWeight.Bold else FontWeight.Medium,
                        color = if (modoActual == ModoAuth.REGISTRO) MartiniGreen else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        fontSize = 14.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            AnimatedContent(
                targetState = modoActual,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "AnimacionAuth"
            ) { modo ->
                if (modo == ModoAuth.LOGIN) {
                    FormularioLogin(
                        onForgotPasswordClick = { emailIngresado ->
                            recuperarClaveViewModel.iniciar(emailIngresado)
                            mostrarDialogoRecuperar = true
                        },
                        procesando = authState.cargando,
                        onLoginSubmit = { email, password ->
                            authViewModel.login(email, password)
                        },
                        onIrARegistro = { modoActual = ModoAuth.REGISTRO },
                        onExplorarComoInvitado = {
                            mainViewModel.entrarComoInvitado()
                            Toast.makeText(context, "Modo invitado: Explorando Descubre", Toast.LENGTH_SHORT).show()
                            navController.navigate(Screen.Home.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                } else {
                    FormularioRegistro(
                        procesando = authState.cargando,
                        direccion = direccionState,
                        onRegionChange = direccionViewModel::onRegionChange,
                        onComunaChange = direccionViewModel::onComunaChange,
                        onDireccionChange = direccionViewModel::onDireccionChange,
                        onErroresDireccion = direccionViewModel::mostrarErrores,
                        onSignUpSubmit = { nombre, email, password, phone, rut, tipoNegocio ->
                            val direccion = direccionState.direccion.trim()
                            usuarioViewModel.onNombreChange(nombre)
                            usuarioViewModel.onHandleChange(email.substringBefore("@"))
                            usuarioViewModel.onCorreoChange(email)
                            usuarioViewModel.onTelefonoChange(phone)
                            usuarioViewModel.onDireccionChange(direccion)
                            usuarioViewModel.onRutChange(rut)
                            authViewModel.registrar(
                                nombre = nombre,
                                correo = email,
                                clave = password,
                                telefono = phone,
                                rut = rut,
                                tipoNegocio = tipoNegocio,
                                region = direccionState.region,
                                comuna = direccionState.comuna,
                                direccion = direccion
                            )
                        },
                        onBackToLogin = { modoActual = ModoAuth.LOGIN }
                    )
                }
            }
        }
    }

    if (mostrarDialogoRecuperar) {
        RecuperarClaveDialogo(
            viewModel = recuperarClaveViewModel,
            onCerrar = { mostrarDialogoRecuperar = false },
            onClaveRestablecida = {
                mostrarDialogoRecuperar = false
                modoActual = ModoAuth.LOGIN
                Toast.makeText(context, "Inicia sesión con tu nueva contraseña", Toast.LENGTH_LONG).show()
            }
        )
    }
}

@Composable
private fun FormularioLogin(
    procesando: Boolean,
    onForgotPasswordClick: (String) -> Unit,
    onLoginSubmit: (email: String, pass: String) -> Unit,
    onIrARegistro: () -> Unit,
    onExplorarComoInvitado: () -> Unit = {}
) {
    val colorIcono = MartiniGreen.copy(alpha = 0.7f)

    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    var emailError by rememberSaveable { mutableStateOf<String?>(null) }
    var passwordError by rememberSaveable { mutableStateOf<String?>(null) }
    val procesandoLogin = procesando

    fun validar(): Boolean {
        val errores = ValidadorAuth.validarLogin(email, password)
        emailError = errores[ValidadorAuth.CORREO]
        passwordError = errores[ValidadorAuth.CLAVE]
        return errores.isEmpty()
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AuthTextField(
            label = "Correo electrónico",
            value = email,
            onValueChange = {
                email = it
                if (emailError != null) emailError = null
            },
            placeholder = "ejemplo@mastermartini.cl",
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Email,
                    contentDescription = "Correo",
                    tint = if (emailError != null) MaterialTheme.colorScheme.error else colorIcono,
                    modifier = Modifier.size(20.dp)
                )
            },
            isError = emailError != null,
            errorMessage = emailError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        Spacer(modifier = Modifier.height(14.dp))

        AuthTextField(
            label = "Contraseña",
            value = password,
            onValueChange = {
                password = it
                if (passwordError != null) passwordError = null
            },
            placeholder = "Ingresa tu contraseña",
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = "Contraseña",
                    tint = if (passwordError != null) MaterialTheme.colorScheme.error else colorIcono,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña",
                        tint = colorIcono,
                        modifier = Modifier.size(20.dp)
                    )
                }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            isError = passwordError != null,
            errorMessage = passwordError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 20.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Text(
                text = "¿Olvidaste tu contraseña?",
                color = MartiniGreen,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onForgotPasswordClick(email) }
                    .padding(4.dp)
            )
        }

        Button(
            onClick = {
                if (validar() && !procesandoLogin) {
                    onLoginSubmit(email.trim(), password)
                }
            },
            enabled = !procesandoLogin,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MartiniGreen,
                disabledContainerColor = MartiniGreen.copy(alpha = 0.65f)
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            if (procesandoLogin) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Iniciando sesión...",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Text(
                    text = "Iniciar Sesión",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (procesandoLogin) {
            Text(
                text = "Validando tus datos con el servidor...",
                style = MaterialTheme.typography.bodySmall,
                color = MartiniGreenDark,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 6.dp)
        ) {
            Text(
                text = "¿No tienes una cuenta? ",
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                fontSize = 14.sp
            )
            Text(
                text = "Regístrate",
                color = MartiniGreen,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable(onClick = onIrARegistro)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }

        TextButton(
            onClick = onExplorarComoInvitado,
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Text(
                text = "Explorar como invitado",
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private val TIPOS_NEGOCIO = listOf("Pastelería", "Panadería", "Chocolatería", "Heladería", "Restaurante", "Emprendedor")

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FormularioRegistro(
    procesando: Boolean,
    direccion: DireccionUiState,
    onRegionChange: (String) -> Unit,
    onComunaChange: (String) -> Unit,
    onDireccionChange: (String) -> Unit,
    onErroresDireccion: (Map<String, String>) -> Unit,
    onSignUpSubmit: (
        nombre: String, email: String, pass: String, phone: String,
        rut: String, tipoNegocio: String?
    ) -> Unit,
    onBackToLogin: () -> Unit
) {
    val colorIcono = MartiniGreen.copy(alpha = 0.7f)

    var nombre by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var confirmPasswordVisible by rememberSaveable { mutableStateOf(false) }
    var phone by rememberSaveable { mutableStateOf("") }
    var rut by remember { mutableStateOf("") }

    var nombreError by rememberSaveable { mutableStateOf<String?>(null) }
    var emailError by rememberSaveable { mutableStateOf<String?>(null) }
    var passwordError by rememberSaveable { mutableStateOf<String?>(null) }
    val procesandoRegistro = procesando
    var esNegocio by rememberSaveable { mutableStateOf(false) }
    var tipoNegocio by rememberSaveable { mutableStateOf<String?>(null) }
    var mostrarErrorRubro by rememberSaveable { mutableStateOf(false) }
    var confirmPasswordError by rememberSaveable { mutableStateOf<String?>(null) }
    var phoneError by rememberSaveable { mutableStateOf<String?>(null) }
    var rutError by remember { mutableStateOf<String?>(null) }

    fun validar(): Boolean {
        val errores = ValidadorAuth.validarRegistro(
            nombre = nombre, correo = email, clave = password, confirmacion = confirmPassword,
            telefono = phone, direccion = direccion.direccion, rut = rut,
            region = direccion.region, comuna = direccion.comuna, comunasDeRegion = direccion.comunasDisponibles
        )
        nombreError = errores[ValidadorAuth.NOMBRE]
        emailError = errores[ValidadorAuth.CORREO]
        passwordError = errores[ValidadorAuth.CLAVE]
        confirmPasswordError = errores[ValidadorAuth.CONFIRMACION]
        phoneError = errores[ValidadorAuth.TELEFONO]
        onErroresDireccion(errores)
        rutError = errores[ValidadorAuth.RUT]
        mostrarErrorRubro = esNegocio && tipoNegocio == null
        return errores.isEmpty() && !mostrarErrorRubro
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AuthTextField(
            label = "Nombre completo",
            value = nombre,
            onValueChange = {
                nombre = it
                if (nombreError != null) nombreError = null
            },
            placeholder = "ej. Carlos Morales",
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = "Nombre",
                    tint = if (nombreError != null) MaterialTheme.colorScheme.error else colorIcono,
                    modifier = Modifier.size(20.dp)
                )
            },
            isError = nombreError != null,
            errorMessage = nombreError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
        )

        Spacer(modifier = Modifier.height(12.dp))

        AuthTextField(
            label = "Correo electrónico",
            value = email,
            onValueChange = {
                email = it
                if (emailError != null) emailError = null
            },
            placeholder = "carlos@pasteleria.cl",
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Email,
                    contentDescription = "Email",
                    tint = if (emailError != null) MaterialTheme.colorScheme.error else colorIcono,
                    modifier = Modifier.size(20.dp)
                )
            },
            isError = emailError != null,
            errorMessage = emailError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        Spacer(modifier = Modifier.height(12.dp))

        AuthTextField(
            label = "Teléfono de contacto",
            value = phone,
            onValueChange = {
                phone = it
                if (phoneError != null) phoneError = null
            },
            placeholder = "+56 9 1234 5678",
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Phone,
                    contentDescription = "Teléfono",
                    tint = if (phoneError != null) MaterialTheme.colorScheme.error else colorIcono,
                    modifier = Modifier.size(20.dp)
                )
            },
            isError = phoneError != null,
            errorMessage = phoneError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )

        Spacer(modifier = Modifier.height(12.dp))

        SelectorDireccion(
            estado = direccion,
            onRegionChange = onRegionChange,
            onComunaChange = onComunaChange,
            onDireccionChange = onDireccionChange
        )

        Spacer(modifier = Modifier.height(12.dp))

        AuthTextField(
            label = "RUT",
            value = rut,
            onValueChange = {
                rut = it
                rutError = null
            },
            placeholder = "12.345.678-5",
            isError = rutError != null,
            errorMessage = rutError
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "¿Cómo usarás Master Martini?",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.fillMaxWidth()
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !esNegocio,
                onClick = {
                    esNegocio = false
                    mostrarErrorRubro = false
                },
                label = { Text("Para mí") }
            )
            FilterChip(
                selected = esNegocio,
                onClick = { esNegocio = true },
                label = { Text("Para mi negocio") }
            )
        }
        if (esNegocio) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "¿Cuál es el rubro de tu negocio?",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth()
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TIPOS_NEGOCIO.forEach { opcion ->
                    FilterChip(
                        selected = tipoNegocio == opcion,
                        onClick = {
                            tipoNegocio = opcion
                            mostrarErrorRubro = false
                        },
                        label = { Text(opcion) }
                    )
                }
            }
            if (mostrarErrorRubro) {
                Text(
                    text = "Selecciona un rubro para continuar",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        AuthTextField(
            label = "Contraseña",
            value = password,
            onValueChange = {
                password = it
                if (passwordError != null) passwordError = null
            },
            placeholder = "Mínimo 6 caracteres",
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = "Contraseña",
                    tint = if (passwordError != null) MaterialTheme.colorScheme.error else colorIcono,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = "Mostrar contraseña",
                        tint = colorIcono,
                        modifier = Modifier.size(20.dp)
                    )
                }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            isError = passwordError != null,
            errorMessage = passwordError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        Spacer(modifier = Modifier.height(12.dp))

        AuthTextField(
            label = "Confirmar contraseña",
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                if (confirmPasswordError != null) confirmPasswordError = null
            },
            placeholder = "Repite tu contraseña",
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = "Confirmar contraseña",
                    tint = if (confirmPasswordError != null) MaterialTheme.colorScheme.error else colorIcono,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                    Icon(
                        imageVector = if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = "Mostrar confirmación",
                        tint = colorIcono,
                        modifier = Modifier.size(20.dp)
                    )
                }
            },
            visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            isError = confirmPasswordError != null,
            errorMessage = confirmPasswordError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (validar() && !procesandoRegistro) {
                    onSignUpSubmit(
                        nombre.trim(), email.trim(), password, ValidacionesChile.normalizarTelefono(phone).orEmpty(),
                        ValidacionesChile.normalizarRut(rut).orEmpty(),
                        tipoNegocio.takeIf { esNegocio }
                    )
                }
            },
            enabled = !procesandoRegistro,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MartiniGreen,
                disabledContainerColor = MartiniGreen.copy(alpha = 0.65f)
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            if (procesandoRegistro) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Creando cuenta...",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Text(
                    text = "Crear Cuenta",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (procesandoRegistro) {
            Text(
                text = "Registrando tu perfil pastelero en Master Martini...",
                style = MaterialTheme.typography.bodySmall,
                color = MartiniGreenDark,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Text(
                text = "¿Ya tienes una cuenta? ",
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                fontSize = 14.sp
            )
            Text(
                text = "Inicia sesión",
                color = MartiniGreen,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable(onClick = onBackToLogin)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
internal fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    label: String? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    errorMessage: String? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp
                ),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                modifier = Modifier.padding(bottom = 5.dp, start = 2.dp)
            )
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                    fontSize = 14.sp
                )
            },
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            singleLine = true,
            isError = isError,
            visualTransformation = visualTransformation,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                focusedBorderColor = MartiniGreen,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                errorBorderColor = MaterialTheme.colorScheme.error,
                cursorColor = MartiniGreen
            ),
            keyboardOptions = keyboardOptions,
            modifier = Modifier.fillMaxWidth()
        )
        if (isError && !errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 6.dp, top = 4.dp)
            )
        }
    }
}
