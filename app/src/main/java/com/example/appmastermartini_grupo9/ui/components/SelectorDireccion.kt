package com.example.appmastermartini_grupo9.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appmastermartini_grupo9.model.BuscadorOpciones
import com.example.appmastermartini_grupo9.model.ValidadorAuth
import com.example.appmastermartini_grupo9.viewmodel.DireccionUiState

/**
 * Región (lista), comuna (lista de la región, se filtra al escribir) y calle con número.
 * Se usa en el registro y en "Gestión de la cuenta" del perfil.
 */
@Composable
fun SelectorDireccion(
    estado: DireccionUiState,
    onRegionChange: (String) -> Unit,
    onComunaChange: (String) -> Unit,
    onDireccionChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ListaRegion(
            regiones = estado.regiones,
            seleccionada = estado.region,
            error = estado.errores[ValidadorAuth.REGION],
            onSeleccionar = onRegionChange
        )
        ListaComuna(
            comunas = estado.comunasDisponibles,
            seleccionada = estado.comuna,
            habilitada = estado.region.isNotBlank(),
            error = estado.errores[ValidadorAuth.COMUNA],
            onSeleccionar = onComunaChange
        )
        val errorDireccion = estado.errores[ValidadorAuth.DIRECCION]
        OutlinedTextField(
            value = estado.direccion,
            onValueChange = onDireccionChange,
            label = { Text("Calle y número") },
            placeholder = { Text("ej. Av. Providencia 1234, depto 56") },
            singleLine = true,
            isError = errorDireccion != null,
            supportingText = errorDireccion?.let { { Text(it) } },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListaRegion(
    regiones: List<String>,
    seleccionada: String,
    error: String?,
    onSeleccionar: (String) -> Unit
) {
    var abierta by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = abierta, onExpandedChange = { abierta = it }) {
        OutlinedTextField(
            value = seleccionada,
            onValueChange = {},
            readOnly = true,
            label = { Text("Región") },
            placeholder = { Text("Elige tu región") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = abierta) },
            isError = error != null,
            supportingText = error?.let { { Text(it) } },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = abierta, onDismissRequest = { abierta = false }) {
            regiones.forEach { region ->
                DropdownMenuItem(
                    text = { Text(region) },
                    onClick = {
                        onSeleccionar(region)
                        abierta = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListaComuna(
    comunas: List<String>,
    seleccionada: String,
    habilitada: Boolean,
    error: String?,
    onSeleccionar: (String) -> Unit
) {
    var abierta by remember { mutableStateOf(false) }
    // Lo escrito solo sirve para buscar: la comuna cambia al elegirla de la lista y, si se cierra
    // la lista sin elegir, el campo vuelve a mostrar la comuna elegida.
    var texto by remember(seleccionada, comunas) { mutableStateOf(seleccionada) }
    val busqueda = if (texto == seleccionada) "" else texto
    val opciones = BuscadorOpciones.filtrar(comunas, busqueda)
    fun cerrar() {
        abierta = false
        texto = seleccionada
    }

    ExposedDropdownMenuBox(
        expanded = abierta && habilitada,
        onExpandedChange = { if (it && habilitada) abierta = true else cerrar() }
    ) {
        OutlinedTextField(
            value = texto,
            onValueChange = {
                texto = it
                abierta = true
            },
            enabled = habilitada,
            label = { Text("Comuna") },
            placeholder = { Text(if (habilitada) "Escribe para buscar" else "Primero elige la región") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = abierta && habilitada) },
            isError = error != null,
            supportingText = error?.let { { Text(it) } },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, habilitada)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = abierta && habilitada,
            onDismissRequest = { cerrar() },
            modifier = Modifier.heightIn(max = 280.dp)
        ) {
            if (opciones.isEmpty()) {
                Text(
                    text = "No hay comunas con \"$busqueda\"",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
            opciones.forEach { comuna ->
                DropdownMenuItem(
                    text = { Text(comuna) },
                    onClick = {
                        texto = comuna
                        onSeleccionar(comuna)
                        abierta = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}
