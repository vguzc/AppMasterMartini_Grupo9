package com.example.appmastermartini_grupo9.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.appmastermartini_grupo9.data.remote.dto.CursoDto
import com.example.appmastermartini_grupo9.data.remote.dto.PreguntasRequest
import com.example.appmastermartini_grupo9.model.BorradorCurso
import com.example.appmastermartini_grupo9.model.BorradorLeccion
import com.example.appmastermartini_grupo9.model.BorradorModulo
import com.example.appmastermartini_grupo9.model.BorradorPregunta
import com.example.appmastermartini_grupo9.model.CursoGastronomico
import com.example.appmastermartini_grupo9.model.EspecialidadCurso
import com.example.appmastermartini_grupo9.model.Rol
import com.example.appmastermartini_grupo9.model.ValidadorCurso
import com.example.appmastermartini_grupo9.model.ValidadorPreguntas
import com.example.appmastermartini_grupo9.model.aBorradores
import com.example.appmastermartini_grupo9.model.aRequest
import com.example.appmastermartini_grupo9.repository.CursoRepository
import com.example.appmastermartini_grupo9.repository.CursoRepositoryRemoto
import com.example.appmastermartini_grupo9.repository.LectorArchivos
import com.example.appmastermartini_grupo9.repository.LectorArchivosAndroid
import com.example.appmastermartini_grupo9.repository.aBorrador
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditorCursoUiState(
    val borrador: BorradorCurso = BorradorCurso(),
    /** Precargando el curso a editar desde ms-cursos. */
    val cargando: Boolean = false,
    /** No se pudo abrir el curso para editarlo (no existe, sin permiso, sin conexión). */
    val errorCarga: String? = null,
    /** Paso en curso al guardar ("Subiendo portada…"); null si no se está guardando. */
    val guardando: String? = null,
    /** Error de validación o del servidor al guardar; el borrador se conserva. */
    val error: String? = null,
    /** Curso recién creado o editado (la pantalla lo consume con [EditorCursoViewModel.guardadoVisto]). */
    val cursoGuardadoId: Int? = null,
    val guardadoFueEdicion: Boolean = false,
    /** Curso que se está borrando (para deshabilitar el botón). */
    val eliminandoId: Int? = null,
    /** Mensaje corto para mostrar una vez (eliminado, 409, 403…). */
    val mensaje: String? = null,
    val usuarioId: Long? = null,
    val rol: Rol = Rol.INVITADO
) {
    /** Sin id de ms-usuarios no hay cabecera `X-Usuario-Id`: no se puede escribir. */
    val puedeCrear: Boolean get() = usuarioId != null && rol.puedeCrearCursos

    fun puedeEditar(autorId: Long?): Boolean =
        usuarioId != null && rol.puedeEditarCurso(esPropio = autorId != null && autorId == usuarioId)
}

const val MENSAJE_SIN_PERMISO_CURSO = "No tienes permiso para hacer eso con este curso"
const val MENSAJE_SOLO_CHEF_CREA_CURSOS = "Solo un chef o un administrador puede crear cursos"

/**
 * Formulario de cursos (M24): crear, editar y eliminar en ms-cursos con los permisos de M17.
 * La portada y los videos nuevos se suben primero a `POST /api/media` y el curso guarda el camino `/media/…`.
 */
class EditorCursoViewModel(
    private val repository: CursoRepository = CursoRepositoryRemoto(),
    private val lectorArchivos: LectorArchivos = LectorArchivos { null }
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditorCursoUiState())
    val uiState: StateFlow<EditorCursoUiState> = _uiState.asStateFlow()

    /** El curso como está en el servidor al editar (conserva lo que el formulario no muestra). */
    private var cursoBase: CursoDto? = null

    /** El quiz como está en el servidor al editar: si no cambió, no se vuelve a mandar. */
    private var preguntasBase: PreguntasRequest? = null

    private var ultimaClave = 0L
    private fun nuevaClave(): Long = ++ultimaClave

    /** Lo llama MainActivity con el id de ms-usuarios y el rol de la sesión. */
    fun establecerSesion(usuarioId: Long?, rol: Rol) {
        _uiState.update { it.copy(usuarioId = usuarioId, rol = rol) }
    }

    // ---- Abrir el formulario ----

    /** "Crear curso": se conserva un curso nuevo a medias, pero no una edición abandonada. */
    fun nuevoCurso() {
        val actual = _uiState.value.borrador
        if (actual.esEdicion || actual.modulos.isEmpty()) {
            cursoBase = null
            preguntasBase = null
            _uiState.update { it.copy(borrador = borradorNuevo(), error = null, errorCarga = null, cargando = false) }
        } else {
            _uiState.update { it.copy(error = null, errorCarga = null) }
        }
    }

    /** Precarga el formulario con el curso [cursoId] tal como está en ms-cursos. */
    fun editarCurso(cursoId: Int) {
        if (_uiState.value.usuarioId == null) {
            _uiState.update { it.copy(errorCarga = MENSAJE_SIN_PERMISO_CURSO) }
            return
        }
        val usuarioId = _uiState.value.usuarioId!!
        cursoBase = null
        preguntasBase = null
        _uiState.update { it.copy(cargando = true, errorCarga = null, error = null, borrador = BorradorCurso(idEdicion = cursoId)) }
        viewModelScope.launch {
            val dto = repository.obtenerCurso(cursoId)
                .getOrElse { e -> return@launch _uiState.update { it.copy(cargando = false, errorCarga = e.message) } }
            if (!_uiState.value.puedeEditar(dto.autorId)) {
                _uiState.update { it.copy(cargando = false, errorCarga = MENSAJE_SIN_PERMISO_CURSO) }
                return@launch
            }
            // El quiz con las respuestas correctas solo lo entrega el endpoint del editor (M25).
            val preguntas = repository.obtenerPreguntas(cursoId, usuarioId)
                .getOrElse { e -> return@launch _uiState.update { it.copy(cargando = false, errorCarga = e.message) } }
                .aBorradores(::nuevaClave)
            cursoBase = dto
            preguntasBase = preguntas.takeIf { it.isNotEmpty() }?.aRequest()
            val borrador = dto.aBorrador(::nuevaClave).copy(preguntas = preguntas, teniaQuiz = preguntas.isNotEmpty())
            _uiState.update { it.copy(cargando = false, borrador = borrador) }
        }
    }

    /** Cierra el formulario sin guardar; una edición se descarta, un curso nuevo queda como borrador. */
    fun cerrar() {
        if (_uiState.value.borrador.esEdicion) descartar()
        _uiState.update { it.copy(error = null, errorCarga = null) }
    }

    fun descartar() {
        cursoBase = null
        preguntasBase = null
        _uiState.update { it.copy(borrador = borradorNuevo(), error = null, errorCarga = null, cargando = false) }
    }

    private fun borradorNuevo() = BorradorCurso(
        modulos = listOf(BorradorModulo(nuevaClave(), lecciones = listOf(BorradorLeccion(nuevaClave()))))
    )

    // ---- Editar el borrador ----

    fun actualizar(transform: (BorradorCurso) -> BorradorCurso) {
        _uiState.update { it.copy(borrador = transform(it.borrador), error = null) }
    }

    fun alternarEspecialidad(especialidad: EspecialidadCurso) = actualizar { b ->
        b.copy(especialidades = if (especialidad in b.especialidades) b.especialidades - especialidad else b.especialidades + especialidad)
    }

    fun elegirPortada(uri: Uri) = actualizar { it.copy(portadaUri = uri) }

    fun agregarModulo() = actualizar { b ->
        b.copy(modulos = b.modulos + BorradorModulo(nuevaClave(), lecciones = listOf(BorradorLeccion(nuevaClave()))))
    }

    fun quitarModulo(clave: Long) = actualizar { b -> b.copy(modulos = b.modulos.filterNot { it.clave == clave }) }

    fun tituloModulo(clave: Long, titulo: String) = cambiarModulo(clave) { it.copy(titulo = titulo) }

    fun agregarLeccion(claveModulo: Long) = cambiarModulo(claveModulo) { m ->
        m.copy(lecciones = m.lecciones + BorradorLeccion(nuevaClave()))
    }

    fun quitarLeccion(clave: Long) = actualizar { b ->
        b.copy(modulos = b.modulos.map { m -> m.copy(lecciones = m.lecciones.filterNot { it.clave == clave }) })
    }

    fun actualizarLeccion(clave: Long, transform: (BorradorLeccion) -> BorradorLeccion) = actualizar { b ->
        b.copy(modulos = b.modulos.map { m ->
            m.copy(lecciones = m.lecciones.map { if (it.clave == clave) transform(it) else it })
        })
    }

    fun elegirVideoLeccion(clave: Long, uri: Uri) = actualizarLeccion(clave) { it.copy(videoUri = uri) }

    fun quitarVideoLeccion(clave: Long) = actualizarLeccion(clave) { it.copy(videoUri = null, videoActual = null) }

    // ---- Quiz (M25) ----

    fun agregarPregunta() = actualizar { b -> b.copy(preguntas = b.preguntas + BorradorPregunta(nuevaClave())) }

    fun quitarPregunta(clave: Long) = actualizar { b -> b.copy(preguntas = b.preguntas.filterNot { it.clave == clave }) }

    /** Mueve la pregunta [desplazamiento] lugares (-1 = subir, +1 = bajar); en los bordes no hace nada. */
    fun moverPregunta(clave: Long, desplazamiento: Int) = actualizar { b ->
        val desde = b.preguntas.indexOfFirst { it.clave == clave }
        val hasta = desde + desplazamiento
        if (desde < 0 || hasta !in b.preguntas.indices) return@actualizar b
        val lista = b.preguntas.toMutableList()
        lista.add(hasta, lista.removeAt(desde))
        b.copy(preguntas = lista)
    }

    fun enunciadoPregunta(clave: Long, texto: String) = cambiarPregunta(clave) { it.copy(enunciado = texto) }

    fun opcionPregunta(clave: Long, indice: Int, texto: String) = cambiarPregunta(clave) { p ->
        if (indice !in p.opciones.indices) p
        else p.copy(opciones = p.opciones.mapIndexed { i, o -> if (i == indice) texto else o })
    }

    fun marcarCorrecta(clave: Long, indice: Int) = cambiarPregunta(clave) { p ->
        if (indice in p.opciones.indices) p.copy(correcta = indice) else p
    }

    private fun cambiarPregunta(clave: Long, transform: (BorradorPregunta) -> BorradorPregunta) = actualizar { b ->
        b.copy(preguntas = b.preguntas.map { if (it.clave == clave) transform(it) else it })
    }

    private fun cambiarModulo(clave: Long, transform: (BorradorModulo) -> BorradorModulo) = actualizar { b ->
        b.copy(modulos = b.modulos.map { if (it.clave == clave) transform(it) else it })
    }

    // ---- Guardar ----

    /** Valida, sube la portada y los videos nuevos y luego crea (o edita) el curso en ms-cursos. */
    fun guardar() {
        val estado = _uiState.value
        if (estado.guardando != null || estado.cargando) return
        val borrador = estado.borrador
        val usuarioId = estado.usuarioId
        val base = cursoBase
        val permitido = when {
            !borrador.esEdicion -> estado.puedeCrear
            base == null -> false
            else -> estado.puedeEditar(base.autorId)
        }
        if (usuarioId == null || !permitido) {
            val texto = if (borrador.esEdicion) MENSAJE_SIN_PERMISO_CURSO else MENSAJE_SOLO_CHEF_CREA_CURSOS
            _uiState.update { it.copy(error = texto) }
            return
        }
        (ValidadorCurso.validar(borrador) ?: ValidadorPreguntas.validar(borrador.preguntas, borrador.teniaQuiz))?.let { error ->
            _uiState.update { it.copy(error = error) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(error = null) }
            val imagen = subirSiHayNuevo(borrador.portadaUri, "Subiendo portada…", usuarioId) { borrador.portadaActual }
                .getOrElse { return@launch fallar(it) }
            val videos = mutableMapOf<Long, String?>()
            borrador.lecciones.forEachIndexed { i, leccion ->
                videos[leccion.clave] = subirSiHayNuevo(leccion.videoUri, "Subiendo video de la lección ${i + 1}…", usuarioId) {
                    leccion.videoActual
                }.getOrElse { return@launch fallar(it) }
            }

            val request = borrador.aRequest(imagen, videos, base)
            _uiState.update { it.copy(guardando = "Guardando curso…") }
            val resultado = if (borrador.esEdicion) {
                repository.actualizarCurso(borrador.idEdicion!!, request, usuarioId)
            } else {
                repository.crearCurso(request, usuarioId)
            }
            val guardado = resultado.getOrElse { return@launch fallar(it) }

            val quiz = borrador.preguntas.takeIf { it.isNotEmpty() }?.aRequest()
            if (quiz != null && quiz != preguntasBase) {
                _uiState.update { it.copy(guardando = "Guardando quiz…") }
                repository.guardarPreguntas(guardado.id, quiz, usuarioId)
                    .onFailure { e -> return@launch quizNoGuardado(guardado.id, borrador, e) }
            }
            cursoBase = null
            preguntasBase = null
            _uiState.update {
                it.copy(
                    guardando = null,
                    borrador = borradorNuevo(),
                    cursoGuardadoId = guardado.id,
                    guardadoFueEdicion = borrador.esEdicion
                )
            }
        }
    }

    /**
     * El curso quedó guardado pero el quiz no. Se reabre el curso guardado en modo edición, con las preguntas
     * escritas, para reintentar sin duplicar el curso; si ni eso se puede, se cierra como guardado con el aviso.
     */
    private suspend fun quizNoGuardado(cursoId: Int, borrador: BorradorCurso, error: Throwable) {
        val aviso = "El curso se guardó, pero el quiz no: ${error.message ?: "error inesperado"}"
        repository.obtenerCurso(cursoId)
            .onSuccess { dto ->
                cursoBase = dto
                val reabierto = dto.aBorrador(::nuevaClave).copy(preguntas = borrador.preguntas, teniaQuiz = borrador.teniaQuiz)
                _uiState.update { it.copy(guardando = null, borrador = reabierto, error = aviso) }
            }
            .onFailure {
                cursoBase = null
                preguntasBase = null
                _uiState.update {
                    it.copy(
                        guardando = null,
                        borrador = borradorNuevo(),
                        cursoGuardadoId = cursoId,
                        guardadoFueEdicion = borrador.esEdicion,
                        mensaje = "$aviso. Edita el curso para agregarlo."
                    )
                }
            }
    }

    /** Sube [uri] si se eligió un archivo nuevo; si no, usa el valor que ya tenía el curso. */
    private suspend fun subirSiHayNuevo(uri: Uri?, paso: String, usuarioId: Long, sinNuevo: () -> String?): Result<String?> {
        if (uri == null) return Result.success(sinNuevo())
        _uiState.update { it.copy(guardando = paso) }
        val archivo = lectorArchivos.leer(uri) ?: return Result.failure(Exception(MENSAJE_ARCHIVO_ILEGIBLE))
        return repository.subirArchivo(archivo, usuarioId)
    }

    private fun fallar(error: Throwable) {
        _uiState.update { it.copy(guardando = null, error = error.message ?: "Error inesperado") }
    }

    fun guardadoVisto() {
        _uiState.update { it.copy(cursoGuardadoId = null, guardadoFueEdicion = false) }
    }

    // ---- Eliminar ----

    /**
     * Borra [curso] en ms-cursos si el rol lo permite; [alEliminar] corre solo si el servidor lo borró.
     * Si tiene inscripciones el servidor responde 409 y se muestra su mensaje.
     */
    fun eliminarCurso(curso: CursoGastronomico, alEliminar: () -> Unit = {}) {
        val estado = _uiState.value
        val usuarioId = estado.usuarioId
        if (estado.eliminandoId != null) return
        if (usuarioId == null || !estado.puedeEditar(curso.autorId)) {
            _uiState.update { it.copy(mensaje = MENSAJE_SIN_PERMISO_CURSO) }
            return
        }
        _uiState.update { it.copy(eliminandoId = curso.id) }
        viewModelScope.launch {
            repository.eliminarCurso(curso.id, usuarioId)
                .onSuccess {
                    if (_uiState.value.borrador.idEdicion == curso.id) descartar()
                    _uiState.update { it.copy(eliminandoId = null, mensaje = "Curso eliminado") }
                    alEliminar()
                }
                .onFailure { e -> _uiState.update { it.copy(eliminandoId = null, mensaje = e.message) } }
        }
    }

    fun mensajeMostrado() {
        _uiState.update { it.copy(mensaje = null) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                EditorCursoViewModel(lectorArchivos = LectorArchivosAndroid(app.contentResolver))
            }
        }
    }
}
