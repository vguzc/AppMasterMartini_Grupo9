package com.example.appmastermartini_grupo9.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.appmastermartini_grupo9.model.ValidadorAuth
import com.example.appmastermartini_grupo9.repository.RegionesRepository
import com.example.appmastermartini_grupo9.repository.RegionesRepositoryLocal
import com.example.appmastermartini_grupo9.repository.UsuarioRepository
import com.example.appmastermartini_grupo9.repository.UsuarioRepositoryRemoto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DireccionUiState(
    val regiones: List<String> = emptyList(),
    val region: String = "",
    val comuna: String = "",
    val direccion: String = "",
    val comunasDisponibles: List<String> = emptyList(),
    val errores: Map<String, String> = emptyMap()
) {
    val estaVacia: Boolean get() = region.isBlank() && comuna.isBlank() && direccion.isBlank()
}

/** Región, comuna (de la lista de la región) y calle con número, en el registro y en el perfil. */
class DireccionViewModel(
    private val regionesRepository: RegionesRepository,
    private val usuarioRepository: UsuarioRepository = UsuarioRepositoryRemoto()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        DireccionUiState(regiones = regionesRepository.regiones().map { it.nombre })
    )
    val uiState: StateFlow<DireccionUiState> = _uiState.asStateFlow()

    /** Cambiar de región vacía la comuna. */
    fun onRegionChange(region: String) {
        if (region == _uiState.value.region) return
        _uiState.update {
            it.copy(
                region = region,
                comuna = "",
                comunasDisponibles = regionesRepository.comunasDe(region),
                errores = it.errores - ValidadorAuth.REGION - ValidadorAuth.COMUNA
            )
        }
    }

    fun onComunaChange(comuna: String) {
        _uiState.update { it.copy(comuna = comuna, errores = it.errores - ValidadorAuth.COMUNA) }
    }

    fun onDireccionChange(direccion: String) {
        _uiState.update { it.copy(direccion = direccion, errores = it.errores - ValidadorAuth.DIRECCION) }
    }

    /**
     * Valida la dirección y deja los errores en el estado. En el perfil ([obligatoria] = false)
     * una dirección completamente vacía es válida: los usuarios antiguos no tienen.
     */
    fun validar(obligatoria: Boolean = true): Boolean {
        val estado = _uiState.value
        if (!obligatoria && estado.estaVacia) {
            _uiState.update { it.copy(errores = emptyMap()) }
            return true
        }
        val errores = ValidadorAuth.validarDireccion(
            estado.region, estado.comuna, estado.direccion, estado.comunasDisponibles
        )
        _uiState.update { it.copy(errores = errores) }
        return errores.isEmpty()
    }

    /** Muestra los errores de dirección que vienen de una validación más grande (el registro). */
    fun mostrarErrores(errores: Map<String, String>) {
        _uiState.update {
            it.copy(errores = errores.filterKeys { clave -> clave in CAMPOS })
        }
    }

    /** Llena los campos con la dirección guardada en ms-usuarios. */
    fun cargarDeUsuario(usuarioId: Long) {
        viewModelScope.launch {
            usuarioRepository.obtenerUsuario(usuarioId).onSuccess { usuario ->
                establecer(usuario.region.orEmpty(), usuario.comuna.orEmpty(), usuario.direccion.orEmpty())
            }
        }
    }

    fun establecer(region: String, comuna: String, direccion: String) {
        _uiState.update {
            it.copy(
                region = region,
                comuna = comuna,
                direccion = direccion,
                comunasDisponibles = regionesRepository.comunasDe(region),
                errores = emptyMap()
            )
        }
    }

    companion object {
        private val CAMPOS = setOf(ValidadorAuth.REGION, ValidadorAuth.COMUNA, ValidadorAuth.DIRECCION)

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                DireccionViewModel(RegionesRepositoryLocal.desdeAssets(checkNotNull(this[APPLICATION_KEY])))
            }
        }
    }
}
