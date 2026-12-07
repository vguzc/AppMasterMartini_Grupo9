package com.example.appmastermartini_grupo9.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.appmastermartini_grupo9.data.remote.dto.RecetaDto
import com.example.appmastermartini_grupo9.model.OpcionesReceta
import com.example.appmastermartini_grupo9.ui.theme.MartiniGreen
import com.example.appmastermartini_grupo9.viewmodel.RecetasRemotasViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecetarioNubeScreen(
    viewModel: RecetasRemotasViewModel,
    onBack: () -> Unit,
    onNuevaReceta: () -> Unit,
    onEditarReceta: () -> Unit
) {
    val estado by viewModel.uiState.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var recetaAEliminar by remember { mutableStateOf<RecetaDto?>(null) }

    LaunchedEffect(Unit) { viewModel.cargarRecetas() }

    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            snackbar.showSnackbar(it)
            viewModel.mensajeMostrado()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Recetario Martini", fontWeight = FontWeight.Bold)
                        Text(
                            "Recetas guardadas en el servidor",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.cargarRecetas() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Recargar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            if (estado.puedeCrear) {
                ExtendedFloatingActionButton(
                    onClick = {
                        viewModel.nuevoFormulario()
                        onNuevaReceta()
                    },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Nueva receta") },
                    containerColor = MartiniGreen,
                    contentColor = Color.White
                )
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = estado.categoriaFiltro == null,
                        onClick = { viewModel.filtrarPorCategoria(null) },
                        label = { Text("Todas") }
                    )
                }
                items(OpcionesReceta.categorias) { categoria ->
                    FilterChip(
                        selected = estado.categoriaFiltro == categoria,
                        onClick = { viewModel.filtrarPorCategoria(categoria) },
                        label = { Text(categoria) }
                    )
                }
            }

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                when {
                    estado.cargando && estado.recetas.isEmpty() -> CircularProgressIndicator(color = MartiniGreen)

                    estado.error != null && estado.recetas.isEmpty() -> EstadoError(
                        mensaje = estado.error!!,
                        onReintentar = { viewModel.cargarRecetas() }
                    )

                    estado.recetas.isEmpty() -> Text(
                        if (estado.puedeCrear) {
                            "Aún no hay recetas en esta categoría.\nToca \"Nueva receta\" para publicar la primera."
                        } else {
                            "Aún no hay recetas en esta categoría."
                        },
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(32.dp)
                    )

                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(estado.recetas, key = { it.id }) { receta ->
                            TarjetaRecetaServidor(
                                receta = receta,
                                onEditar = {
                                    viewModel.editarReceta(receta)
                                    onEditarReceta()
                                }.takeIf { estado.puedeEditar(receta) },
                                onEliminar = { recetaAEliminar = receta }.takeIf { estado.puedeEliminar(receta) }
                            )
                        }
                    }
                }
            }
        }
    }

    recetaAEliminar?.let { receta ->
        AlertDialog(
            onDismissRequest = { recetaAEliminar = null },
            title = { Text("¿Eliminar receta?") },
            text = { Text("\"${receta.titulo}\" se borrará de la base de datos del servidor.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarReceta(receta.id)
                        recetaAEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { recetaAEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun TarjetaRecetaServidor(
    receta: RecetaDto,
    onEditar: (() -> Unit)?,
    onEliminar: (() -> Unit)?
) {
    var expandida by rememberSaveable(receta.id) { mutableStateOf(false) }

    Card(
        onClick = { expandida = !expandida },
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        receta.titulo,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Por ${receta.autorNombre ?: "Master Martini"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (onEditar != null) {
                    IconButton(onClick = onEditar) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar receta", tint = MartiniGreen)
                    }
                }
                if (onEliminar != null) {
                    IconButton(onClick = onEliminar) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar receta", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (receta.oficial) {
                    SuggestionChip(onClick = {}, label = { Text("✓ Martini", color = MartiniGreen, fontWeight = FontWeight.Bold) })
                }
                SuggestionChip(onClick = {}, label = { Text(receta.categoria) })
                receta.dificultad?.let { SuggestionChip(onClick = {}, label = { Text(it) }) }
                receta.productoMartini?.let { SuggestionChip(onClick = {}, label = { Text(it) }) }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.size(4.dp))
                Text(
                    "${receta.tiempoMinutos} min · ${receta.porciones} porciones",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (!receta.descripcion.isNullOrBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    receta.descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = if (expandida) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            AnimatedVisibility(visible = expandida) {
                Column {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                    Text("Ingredientes", fontWeight = FontWeight.Bold)
                    receta.ingredientes.lines().filter { it.isNotBlank() }.forEach { Text("• $it") }
                    Spacer(Modifier.height(8.dp))
                    Text("Preparación", fontWeight = FontWeight.Bold)
                    receta.pasos.lines().filter { it.isNotBlank() }.forEachIndexed { i, paso ->
                        Text("${i + 1}. $paso")
                    }
                }
            }
            if (!expandida) {
                Text(
                    "Toca para ver ingredientes y pasos",
                    style = MaterialTheme.typography.labelSmall,
                    color = MartiniGreen,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

@Composable
fun EstadoError(mensaje: String, onReintentar: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(32.dp)
    ) {
        Icon(
            Icons.Default.CloudOff,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = MaterialTheme.colorScheme.error
        )
        Spacer(Modifier.height(12.dp))
        Text(mensaje, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onReintentar,
            colors = ButtonDefaults.buttonColors(containerColor = MartiniGreen)
        ) { Text("Reintentar") }
    }
}
