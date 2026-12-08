package com.example.appmastermartini_grupo9.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.appmastermartini_grupo9.R
import com.example.appmastermartini_grupo9.data.remote.dto.RecetaDto
import com.example.appmastermartini_grupo9.model.BorradorReceta
import com.example.appmastermartini_grupo9.model.ProductItem
import com.example.appmastermartini_grupo9.model.RecetaOficial
import com.example.appmastermartini_grupo9.model.Rol
import com.example.appmastermartini_grupo9.model.ValidadorReceta
import com.example.appmastermartini_grupo9.model.aRequest
import com.example.appmastermartini_grupo9.repository.LectorArchivos
import com.example.appmastermartini_grupo9.repository.LectorArchivosAndroid
import com.example.appmastermartini_grupo9.repository.MediaReceta
import com.example.appmastermartini_grupo9.repository.ProductRepository
import com.example.appmastermartini_grupo9.repository.ProductRepositoryLocal
import com.example.appmastermartini_grupo9.repository.RecetaRepository
import com.example.appmastermartini_grupo9.repository.RecetaRepositoryRemoto
import com.example.appmastermartini_grupo9.repository.aRecetaOficial
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecetasDescubreUiState(
    val recetas: List<RecetaOficial> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null,
    val borrador: BorradorReceta = borradorVacio(),
    /** Texto del paso en curso al publicar ("Subiendo foto…"); null si no se está publicando. */
    val publicando: String? = null,
    val errorPublicacion: String? = null,
    /** Id de la receta recién creada o editada (la pantalla lo consume con [RecetasDescubreViewModel.publicacionVista]). */
    val recetaPublicadaId: Int? = null,
    val publicadaFueEdicion: Boolean = false,
    /** Mensaje corto para mostrar una vez (borrado, sin permiso, error del servidor al borrar). */
    val mensaje: String? = null,
    val usuarioId: Long? = null,
    val rol: Rol = Rol.INVITADO
) {
    /** Sin id de ms-usuarios no hay cabecera `X-Usuario-Id`: no se puede escribir (M18). */
    val puedePublicar: Boolean get() = usuarioId != null && rol.puedePublicar

    fun puedeEditar(receta: RecetaOficial): Boolean =
        usuarioId != null && rol.puedeEditarReceta(receta.esPropiaUsuario)

    fun puedeEliminar(receta: RecetaOficial): Boolean =
        usuarioId != null && rol.puedeEliminarReceta(receta.esPropiaUsuario)
}

private fun borradorVacio() = BorradorReceta(imagenRes = R.drawable.receta_cioccolato)

const val MENSAJE_SIN_PERMISO_RECETA = "No tienes permiso para hacer eso con esta receta"
const val MENSAJE_INICIA_SESION_RECETA = "Inicia sesión para publicar recetas"
const val MENSAJE_ARCHIVO_ILEGIBLE = "No se pudo leer el archivo elegido. Elige otro."

/**
 * Única sección de recetas (M23): lee y escribe en ms-recetas. Las fotos y videos nuevos
 * se suben primero a `POST /api/media` y la receta guarda el camino `/media/…`.
 */
class RecetasDescubreViewModel(
    private val repository: RecetaRepository = RecetaRepositoryRemoto(),
    productRepository: ProductRepository = ProductRepositoryLocal(),
    private val lectorArchivos: LectorArchivos = LectorArchivos { null }
) : ViewModel() {

    private val catalogoProductos: List<ProductItem> = productRepository.getFeaturedProducts()

    /** Última respuesta del servidor; se vuelve a mapear si cambia la sesión. */
    private var dtos: List<RecetaDto> = emptyList()

    private val _uiState = MutableStateFlow(RecetasDescubreUiState())
    val uiState: StateFlow<RecetasDescubreUiState> = _uiState.asStateFlow()

    init {
        cargarRecetas()
    }

    /** Lo llama MainActivity con el id de ms-usuarios y el rol de la sesión (null/INVITADO al cerrarla). */
    fun establecerSesion(usuarioId: Long?, rol: Rol) {
        _uiState.update {
            it.copy(usuarioId = usuarioId, rol = rol, recetas = dtos.map { d -> d.aRecetaOficial(usuarioId) })
        }
    }

    fun cargarRecetas() {
        _uiState.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            repository.obtenerRecetas()
                .onSuccess { lista ->
                    dtos = lista
                    _uiState.update { estado ->
                        estado.copy(cargando = false, recetas = lista.map { it.aRecetaOficial(estado.usuarioId) })
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(cargando = false, error = e.message) } }
        }
    }

    fun obtenerRecetaPorId(recetaId: Int): RecetaOficial? =
        _uiState.value.recetas.find { it.id == recetaId }

    fun recetasAsociadasAProducto(productId: String): List<RecetaOficial> =
        _uiState.value.recetas.filter { it.productosAsociadosIds.contains(productId) }

    // ---- Borrador (Subir receta / Editar receta) ----

    fun actualizarBorrador(transform: (BorradorReceta) -> BorradorReceta) {
        _uiState.update { it.copy(borrador = transform(it.borrador), errorPublicacion = null) }
    }

    fun limpiarBorrador() {
        _uiState.update { it.copy(borrador = borradorVacio(), errorPublicacion = null) }
    }

    /** Al abrir "Añadir receta": se conserva un borrador nuevo a medias, pero no una edición abandonada. */
    fun limpiarSiEsEdicion() {
        if (_uiState.value.borrador.esEdicion) limpiarBorrador()
    }

    /** Foto de la galería o cámara ([uri]) o una portada del APK ([fallbackRes], con [uri] null). */
    fun actualizarFotoBorrador(uri: Uri?, fallbackRes: Int) {
        actualizarBorrador { it.copy(imagenUri = uri, imagenRes = fallbackRes, imagenActual = null) }
    }

    fun actualizarVideoBorrador(uri: Uri?) {
        actualizarBorrador { it.copy(videoUri = uri, videoRes = 0, videoActual = null) }
    }

    fun limpiarVideoBorrador() {
        actualizarBorrador { it.copy(videoUri = null, videoRes = 0, videoActual = null) }
    }

    /** Precarga el formulario con la receta [recetaId]; false si no existe o no se puede editar. */
    fun editarReceta(recetaId: Int): Boolean {
        val estado = _uiState.value
        val receta = obtenerRecetaPorId(recetaId)
        val dto = dtos.find { it.id.toInt() == recetaId }
        if (receta == null || dto == null || !estado.puedeEditar(receta)) {
            _uiState.update { it.copy(mensaje = MENSAJE_SIN_PERMISO_RECETA) }
            return false
        }
        val nombresProductos = dto.productos.orEmpty().mapNotNull { id ->
            catalogoProductos.find { it.id == id }?.name
        }.toSet()
        _uiState.update {
            it.copy(
                errorPublicacion = null,
                borrador = BorradorReceta(
                    nombre = dto.titulo,
                    descripcion = dto.descripcion.orEmpty(),
                    categoria = dto.categoria,
                    tiempo = dto.tiempoMinutos?.let { m -> "$m'" }.orEmpty(),
                    porciones = dto.porciones?.toString().orEmpty(),
                    dificultad = dto.dificultad,
                    ingredientes = dto.ingredientes,
                    pasos = dto.pasos,
                    productosSeleccionados = nombresProductos,
                    imagenRes = receta.imagenRes,
                    videoRes = receta.videoRes,
                    idEdicion = recetaId,
                    imagenActual = dto.imagen,
                    videoActual = dto.video
                )
            )
        }
        return true
    }

    /**
     * Valida, sube la foto y el video nuevos y luego crea (o edita) la receta en ms-recetas.
     * CLIENTE publica como comunidad y CHEF/ADMIN como oficial: lo decide el servidor.
     */
    fun publicarBorrador() {
        val estado = _uiState.value
        if (estado.publicando != null) return
        val borrador = estado.borrador
        val usuarioId = estado.usuarioId
        val permitido = if (borrador.esEdicion) {
            obtenerRecetaPorId(borrador.idEdicion!!)?.let { estado.puedeEditar(it) } ?: false
        } else {
            estado.puedePublicar
        }
        if (usuarioId == null || !permitido) {
            val texto = if (borrador.esEdicion) MENSAJE_SIN_PERMISO_RECETA else MENSAJE_INICIA_SESION_RECETA
            _uiState.update { it.copy(errorPublicacion = texto) }
            return
        }
        ValidadorReceta.validar(borrador)?.let { error ->
            _uiState.update { it.copy(errorPublicacion = error) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(errorPublicacion = null) }
            val imagen = valorMedia(borrador.imagenUri, "Subiendo foto…", usuarioId) {
                borrador.imagenActual ?: MediaReceta.nombreImagen(borrador.imagenRes)
            }.getOrElse { return@launch fallarPublicacion(it) }
            val video = valorMedia(borrador.videoUri, "Subiendo video…", usuarioId) {
                borrador.videoActual
            }.getOrElse { return@launch fallarPublicacion(it) }

            val productos = borrador.productosSeleccionados.mapNotNull { nombre ->
                catalogoProductos.find { it.name.equals(nombre, ignoreCase = true) }?.id
            }
            val request = borrador.aRequest(productos, imagen, video)
            _uiState.update { it.copy(publicando = "Guardando receta…") }
            val resultado = if (borrador.esEdicion) {
                repository.actualizarReceta(borrador.idEdicion!!.toLong(), request, usuarioId)
            } else {
                repository.crearReceta(request, usuarioId)
            }
            resultado
                .onSuccess { guardada ->
                    dtos = listOf(guardada) + dtos.filterNot { it.id == guardada.id }
                    _uiState.update { e ->
                        e.copy(
                            publicando = null,
                            recetas = dtos.map { it.aRecetaOficial(e.usuarioId) },
                            borrador = borradorVacio(),
                            recetaPublicadaId = guardada.id.toInt(),
                            publicadaFueEdicion = borrador.esEdicion
                        )
                    }
                    cargarRecetas()
                }
                .onFailure { fallarPublicacion(it) }
        }
    }

    /** Sube [uri] si hay uno nuevo; si no, usa el valor que ya tenía la receta. */
    private suspend fun valorMedia(
        uri: Uri?,
        paso: String,
        usuarioId: Long,
        sinArchivoNuevo: () -> String?
    ): Result<String?> {
        if (uri == null) return Result.success(sinArchivoNuevo())
        _uiState.update { it.copy(publicando = paso) }
        val archivo = lectorArchivos.leer(uri) ?: return Result.failure(Exception(MENSAJE_ARCHIVO_ILEGIBLE))
        return repository.subirArchivo(archivo, usuarioId)
    }

    private fun fallarPublicacion(error: Throwable) {
        _uiState.update { it.copy(publicando = null, errorPublicacion = error.message ?: "Error inesperado") }
    }

    fun publicacionVista() {
        _uiState.update { it.copy(recetaPublicadaId = null, publicadaFueEdicion = false) }
    }

    // ---- Eliminar ----

    /** Borra en ms-recetas si el rol lo permite; [alEliminar] corre solo si el servidor la borró. */
    fun eliminarReceta(recetaId: Int, alEliminar: () -> Unit = {}) {
        val estado = _uiState.value
        val usuarioId = estado.usuarioId
        val receta = obtenerRecetaPorId(recetaId)
        if (usuarioId == null || receta == null || !estado.puedeEliminar(receta)) {
            _uiState.update { it.copy(mensaje = MENSAJE_SIN_PERMISO_RECETA) }
            return
        }
        viewModelScope.launch {
            repository.eliminarReceta(recetaId.toLong(), usuarioId)
                .onSuccess {
                    dtos = dtos.filterNot { it.id.toInt() == recetaId }
                    _uiState.update { e ->
                        e.copy(recetas = e.recetas.filterNot { it.id == recetaId }, mensaje = "Receta eliminada")
                    }
                    alEliminar()
                }
                .onFailure { e -> _uiState.update { it.copy(mensaje = e.message) } }
        }
    }

    fun mensajeMostrado() {
        _uiState.update { it.copy(mensaje = null) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                RecetasDescubreViewModel(lectorArchivos = LectorArchivosAndroid(app.contentResolver))
            }
        }
    }
}
