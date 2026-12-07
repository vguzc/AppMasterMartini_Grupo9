package com.example.appmastermartini_grupo9.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.appmastermartini_grupo9.model.OpcionesReceta
import com.example.appmastermartini_grupo9.ui.theme.MartiniGreen
import com.example.appmastermartini_grupo9.viewmodel.RecetasRemotasViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecetaFormScreen(
    viewModel: RecetasRemotasViewModel,
    onClose: () -> Unit
) {
    val estado by viewModel.uiState.collectAsState()
    val form = estado.formulario
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(estado.guardadoExitoso) {
        if (estado.guardadoExitoso) {
            viewModel.cierreFormularioProcesado()
            onClose()
        }
    }
    LaunchedEffect(estado.mensaje) {
        if (!estado.guardadoExitoso) {
            estado.mensaje?.let {
                snackbar.showSnackbar(it)
                viewModel.mensajeMostrado()
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text(if (form.esEdicion) "Editar receta" else "Nueva receta", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CampoTexto(
                etiqueta = "Nombre de la receta",
                valor = form.titulo,
                error = form.errores["titulo"],
                onCambio = { v -> viewModel.onFormularioChange { it.copy(titulo = v) } }
            )
            CampoTexto(
                etiqueta = "Descripción breve (opcional)",
                valor = form.descripcion,
                error = null,
                lineas = 2,
                onCambio = { v -> viewModel.onFormularioChange { it.copy(descripcion = v) } }
            )

            Selector("Categoría", OpcionesReceta.categorias, form.categoria) { v ->
                viewModel.onFormularioChange { it.copy(categoria = v) }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoTexto(
                    etiqueta = "Porciones",
                    valor = form.porciones,
                    error = form.errores["porciones"],
                    numerico = true,
                    modifier = Modifier.weight(1f),
                    onCambio = { v -> viewModel.onFormularioChange { it.copy(porciones = v.filter(Char::isDigit)) } }
                )
                CampoTexto(
                    etiqueta = "Tiempo (min)",
                    valor = form.tiempoMinutos,
                    error = form.errores["tiempoMinutos"],
                    numerico = true,
                    modifier = Modifier.weight(1f),
                    onCambio = { v -> viewModel.onFormularioChange { it.copy(tiempoMinutos = v.filter(Char::isDigit)) } }
                )
            }

            Selector("Dificultad", OpcionesReceta.dificultades, form.dificultad) { v ->
                viewModel.onFormularioChange { it.copy(dificultad = v) }
            }
            Selector("Producto Master Martini utilizado", OpcionesReceta.productos, form.productoMartini) { v ->
                viewModel.onFormularioChange { it.copy(productoMartini = v) }
            }

            CampoTexto(
                etiqueta = "Ingredientes (uno por línea)",
                valor = form.ingredientes,
                error = form.errores["ingredientes"],
                lineas = 4,
                onCambio = { v -> viewModel.onFormularioChange { it.copy(ingredientes = v) } }
            )
            CampoTexto(
                etiqueta = "Pasos de preparación (uno por línea)",
                valor = form.pasos,
                error = form.errores["pasos"],
                lineas = 4,
                onCambio = { v -> viewModel.onFormularioChange { it.copy(pasos = v) } }
            )

            Button(
                onClick = { viewModel.guardarReceta() },
                enabled = !estado.guardando,
                colors = ButtonDefaults.buttonColors(containerColor = MartiniGreen),
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) {
                if (estado.guardando) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Guardando en el servidor...")
                } else {
                    Text(if (form.esEdicion) "Guardar cambios" else "Publicar receta", fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun CampoTexto(
    etiqueta: String,
    valor: String,
    error: String?,
    onCambio: (String) -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    lineas: Int = 1,
    numerico: Boolean = false
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = lineas == 1,
        minLines = lineas,
        keyboardOptions = if (numerico) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default,
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Selector(
    titulo: String,
    opciones: List<String>,
    seleccionada: String,
    onSeleccion: (String) -> Unit
) {
    Column {
        Text(titulo, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            opciones.forEach { opcion ->
                FilterChip(
                    selected = opcion == seleccionada,
                    onClick = { onSeleccion(opcion) },
                    label = { Text(opcion) }
                )
            }
        }
    }
}
