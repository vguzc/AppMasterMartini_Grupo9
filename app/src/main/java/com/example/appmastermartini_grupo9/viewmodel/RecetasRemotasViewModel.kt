package com.example.appmastermartini_grupo9.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmastermartini_grupo9.data.remote.dto.RecetaDto
import com.example.appmastermartini_grupo9.model.RecetaFormulario
import com.example.appmastermartini_grupo9.model.Rol
import com.example.appmastermartini_grupo9.model.ValidadorReceta
import com.example.appmastermartini_grupo9.repository.RecetaRepository
import com.example.appmastermartini_grupo9.repository.RecetaRepositoryRemoto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecetasUiState(
    val cargando: Boolean = false,
    val recetas: List<RecetaDto> = emptyList(),
    val categoriaFiltro: String? = null,
    val error: String? = null,
    val mensaje: String? = null,
    val guardando: Boolean = false,
    val guardadoExitoso: Boolean = false,
    val formulario: RecetaFormulario = RecetaFormulario(),
    val usuarioId: Long? = null,
    val rol: Rol = Rol.INVITADO
) {
    /** Sin id remoto no hay cabecera `X-Usuario-Id` que mandar: no se puede escribir. */
    val puedeCrear: Boolean get() = usuarioId != null && rol.puedePublicar

    fun esPropia(receta: RecetaDto): Boolean = usuarioId != null && receta.autorId == usuarioId

    fun puedeEditar(receta: RecetaDto): Boolean = usuarioId != null && rol.puedeEditarReceta(esPropia(receta))

    fun puedeEliminar(receta: RecetaDto): Boolean = usuarioId != null && rol.puedeEliminarReceta(esPropia(receta))
}

const val MENSAJE_SIN_PERMISO_RECETA = "No tienes permiso para hacer eso con esta receta"

class RecetasRemotasViewModel(
    private val repository: RecetaRepository = RecetaRepositoryRemoto()
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecetasUiState())
    val uiState: StateFlow<RecetasUiState> = _uiState.asStateFlow()

    /** Lo llama MainActivity con el id de ms-usuarios y el rol de la sesión (null/INVITADO al cerrarla). */
    fun establecerSesion(usuarioId: Long?, rol: Rol) {
        _uiState.update { it.copy(usuarioId = usuarioId, rol = rol) }
    }

    fun cargarRecetas() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            repository.obtenerRecetas(_uiState.value.categoriaFiltro)
                .onSuccess { lista -> _uiState.update { it.copy(cargando = false, recetas = lista) } }
                .onFailure { e -> _uiState.update { it.copy(cargando = false, error = e.message) } }
        }
    }

    fun filtrarPorCategoria(categoria: String?) {
        _uiState.update { it.copy(categoriaFiltro = categoria) }
        cargarRecetas()
    }

    fun nuevoFormulario() {
        _uiState.update { it.copy(formulario = RecetaFormulario(), guardadoExitoso = false) }
    }

    fun editarReceta(receta: RecetaDto) {
        _uiState.update { it.copy(formulario = RecetaFormulario.desde(receta), guardadoExitoso = false) }
    }

    fun onFormularioChange(cambio: (RecetaFormulario) -> RecetaFormulario) {
        _uiState.update { it.copy(formulario = cambio(it.formulario).copy(errores = emptyMap())) }
    }

    fun validarFormulario(): Boolean {
        val errores = ValidadorReceta.validar(_uiState.value.formulario)
        _uiState.update { it.copy(formulario = it.formulario.copy(errores = errores)) }
        return errores.isEmpty()
    }

    fun guardarReceta() {
        val estado = _uiState.value
        val form = estado.formulario
        val usuarioId = estado.usuarioId
        val permitido = if (form.id == null) {
            estado.puedeCrear
        } else {
            estado.recetas.find { it.id == form.id }?.let { estado.puedeEditar(it) }
                ?: (usuarioId != null && estado.rol.puedeEditarReceta(esPropia = false))
        }
        if (usuarioId == null || !permitido) {
            _uiState.update { it.copy(mensaje = MENSAJE_SIN_PERMISO_RECETA) }
            return
        }
        if (!validarFormulario()) return
        val request = form.aRequest()

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true) }
            val resultado = if (form.id == null) {
                repository.crearReceta(request, usuarioId)
            } else {
                repository.actualizarReceta(form.id, request, usuarioId)
            }
            resultado
                .onSuccess {
                    val texto = if (form.esEdicion) "Receta actualizada" else "Receta publicada en el servidor"
                    _uiState.update { it.copy(guardando = false, guardadoExitoso = true, mensaje = texto) }
                    cargarRecetas()
                }
                .onFailure { e ->
                    _uiState.update { it.copy(guardando = false, mensaje = e.message) }
                }
        }
    }

    fun eliminarReceta(id: Long) {
        val estado = _uiState.value
        val usuarioId = estado.usuarioId
        val receta = estado.recetas.find { it.id == id }
        if (usuarioId == null || receta == null || !estado.puedeEliminar(receta)) {
            _uiState.update { it.copy(mensaje = MENSAJE_SIN_PERMISO_RECETA) }
            return
        }
        viewModelScope.launch {
            repository.eliminarReceta(id, usuarioId)
                .onSuccess {
                    _uiState.update { estado ->
                        estado.copy(
                            recetas = estado.recetas.filterNot { it.id == id },
                            mensaje = "Receta eliminada"
                        )
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(mensaje = e.message) } }
        }
    }

    fun mensajeMostrado() {
        _uiState.update { it.copy(mensaje = null) }
    }

    fun cierreFormularioProcesado() {
        _uiState.update { it.copy(guardadoExitoso = false) }
    }
}
