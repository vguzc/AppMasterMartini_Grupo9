package com.example.appmastermartini_grupo9.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmastermartini_grupo9.model.Certificado
import com.example.appmastermartini_grupo9.model.CursoGastronomico
import com.example.appmastermartini_grupo9.model.InscripcionCurso
import com.example.appmastermartini_grupo9.model.QuizEnCurso
import com.example.appmastermartini_grupo9.model.Rol
import com.example.appmastermartini_grupo9.model.ValidadorQuiz
import com.example.appmastermartini_grupo9.repository.CursoRepository
import com.example.appmastermartini_grupo9.repository.CursoRepositoryRemoto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class CursosUiState(
    val cargando: Boolean = false,
    val error: String? = null,
    val mensaje: String? = null,
    val cursos: List<CursoGastronomico> = emptyList(),
    val inscripciones: Map<Int, InscripcionCurso> = emptyMap(),
    val suscritoPro: Boolean = false,
    val usuarioId: Long? = null,
    val pedirLogin: Boolean = false,
    val quiz: QuizEnCurso? = null,
    val nombreUsuario: String? = null,
    val certificados: List<Certificado> = emptyList(),
    val cargandoCertificados: Boolean = false,
    val errorCertificados: String? = null,
    val certificadoNuevo: Certificado? = null,
    val rol: Rol = Rol.INVITADO
) {
    val inscritos: Set<Int> get() = inscripciones.keys

    /** Botón "Crear curso" (M24): CHEF o ADMIN con id de ms-usuarios. */
    val puedeCrearCursos: Boolean get() = usuarioId != null && rol.puedeCrearCursos

    /** "Mis cursos": los que creó el chef; el ADMIN ve todos (puede editarlos todos). */
    val misCursos: List<CursoGastronomico>
        get() = when {
            usuarioId == null || !rol.puedeCrearCursos -> emptyList()
            rol == Rol.ADMIN -> cursos
            else -> cursos.filter { it.autorId == usuarioId }
        }

    fun puedeEditar(curso: CursoGastronomico): Boolean =
        usuarioId != null && rol.puedeEditarCurso(esPropio = curso.autorId != null && curso.autorId == usuarioId)
}

class CursosViewModel(
    private val repository: CursoRepository = CursoRepositoryRemoto()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CursosUiState())
    val uiState: StateFlow<CursosUiState> = _uiState.asStateFlow()

    private var catalogo: List<CursoGastronomico> = emptyList()

    private val escritura = Mutex()

    init {
        cargarCursos()
    }

    fun cargarCursos() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            repository.obtenerCursos()
                .onSuccess { lista ->
                    catalogo = lista
                    _uiState.update { it.copy(cargando = false, cursos = fusionar(lista, it.inscripciones)) }
                }
                .onFailure { e -> _uiState.update { it.copy(cargando = false, error = e.message) } }
        }
    }

    fun establecerUsuario(usuarioId: Long?) {
        if (usuarioId == _uiState.value.usuarioId) return
        _uiState.update {
            it.copy(
                usuarioId = usuarioId, inscripciones = emptyMap(), cursos = catalogo, quiz = null,
                certificados = emptyList(), errorCertificados = null, certificadoNuevo = null
            )
        }
        if (usuarioId != null) {
            cargarInscripciones(usuarioId)
            cargarCertificados()
        }
    }

    fun establecerRol(rol: Rol) {
        _uiState.update { it.copy(rol = rol) }
    }

    fun establecerNombre(nombre: String?) {
        _uiState.update { it.copy(nombreUsuario = nombre?.trim()?.takeIf { n -> n.isNotEmpty() }) }
    }

    fun cargarCertificados() {
        val usuarioId = _uiState.value.usuarioId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(cargandoCertificados = true, errorCertificados = null) }
            repository.obtenerCertificados(usuarioId)
                .onSuccess { lista ->
                    if (_uiState.value.usuarioId == usuarioId) {
                        _uiState.update { it.copy(cargandoCertificados = false, certificados = lista) }
                    }
                }
                .onFailure { e ->
                    if (_uiState.value.usuarioId == usuarioId) {
                        _uiState.update { it.copy(cargandoCertificados = false, errorCertificados = e.message) }
                    }
                }
        }
    }

    /**
     * Un curso sin quiz termina al completar la última lección (M25): la respuesta no trae el certificado,
     * así que se recargan y se muestra la felicitación con el de ese curso.
     */
    private fun mostrarCertificadoNuevo(cursoId: Int) {
        val usuarioId = _uiState.value.usuarioId ?: return
        viewModelScope.launch {
            repository.obtenerCertificados(usuarioId).onSuccess { lista ->
                if (_uiState.value.usuarioId != usuarioId) return@onSuccess
                _uiState.update {
                    it.copy(certificados = lista, certificadoNuevo = lista.firstOrNull { c -> c.cursoId == cursoId } ?: it.certificadoNuevo)
                }
            }
        }
    }

    private fun cargarInscripciones(usuarioId: Long) {
        viewModelScope.launch {
            repository.obtenerInscripciones(usuarioId)
                .onSuccess { lista ->
                    if (_uiState.value.usuarioId == usuarioId) actualizarInscripciones(lista.associateBy { it.cursoId })
                }
                .onFailure { e -> _uiState.update { it.copy(mensaje = "No se pudo cargar tu progreso: ${e.message}") } }
        }
    }

    fun inscribirCurso(cursoId: Int) {
        val usuarioId = usuarioOPedirLogin() ?: return
        viewModelScope.launch {
            escritura.withLock { asegurarInscripcion(cursoId, usuarioId) }
        }
    }

    fun comprarCurso(cursoId: Int, activarPro: Boolean = false) {
        if (usuarioOPedirLogin() == null) return
        if (activarPro) _uiState.update { it.copy(suscritoPro = true) }
        inscribirCurso(cursoId)
    }

    fun completarLeccion(cursoId: Int, leccionId: Int) {
        val usuarioId = usuarioOPedirLogin() ?: return
        viewModelScope.launch {
            escritura.withLock {
                val inscripcion = asegurarInscripcion(cursoId, usuarioId) ?: return@withLock
                if (leccionId in inscripcion.leccionesCompletadas) return@withLock
                // El nombre va al certificado si con esta lección termina un curso sin quiz (M25).
                repository.completarLeccion(inscripcion.id, leccionId, _uiState.value.nombreUsuario)
                    .onSuccess { actualizada ->
                        actualizarInscripciones(_uiState.value.inscripciones + (cursoId to actualizada))
                        if (actualizada.terminada && !inscripcion.terminada) mostrarCertificadoNuevo(cursoId)
                        val aviso = when {
                            actualizada.terminada && !inscripcion.terminada -> MENSAJE_CURSO_TERMINADO
                            actualizada.quizDisponible && !inscripcion.quizDisponible -> MENSAJE_QUIZ_DISPONIBLE
                            else -> null
                        }
                        if (aviso != null) _uiState.update { it.copy(mensaje = aviso) }
                    }
                    .onFailure { e -> _uiState.update { it.copy(mensaje = e.message) } }
            }
        }
    }

    private suspend fun asegurarInscripcion(cursoId: Int, usuarioId: Long): InscripcionCurso? {
        _uiState.value.inscripciones[cursoId]?.let { return it }
        return repository.inscribir(cursoId, usuarioId)
            .onSuccess { nueva -> actualizarInscripciones(_uiState.value.inscripciones + (cursoId to nueva)) }
            .onFailure { e ->
                _uiState.update { it.copy(mensaje = e.message) }
                cargarInscripciones(usuarioId)
            }
            .getOrNull()
    }

    fun abrirQuiz(cursoId: Int) {
        usuarioOPedirLogin() ?: return
        val inscripcion = _uiState.value.inscripciones[cursoId]
        val curso = catalogo.firstOrNull { it.id == cursoId }
        when {
            curso == null || curso.preguntas.isEmpty() -> _uiState.update { it.copy(mensaje = "Este curso no tiene quiz") }
            inscripcion == null || !inscripcion.quizDisponible ->
                _uiState.update { it.copy(mensaje = "Completa todas las lecciones para rendir el quiz") }
            else -> _uiState.update { it.copy(quiz = QuizEnCurso(cursoId)) }
        }
    }

    fun elegirRespuesta(numeroPregunta: Int, opcion: Int) {
        val quiz = _uiState.value.quiz ?: return
        if (quiz.resultado != null || quiz.enviando) return
        _uiState.update {
            it.copy(quiz = quiz.copy(
                respuestas = quiz.respuestas + (numeroPregunta to opcion),
                errores = quiz.errores - ValidadorQuiz.campo(numeroPregunta)
            ))
        }
    }

    fun enviarQuiz() {
        val quiz = _uiState.value.quiz ?: return
        if (quiz.enviando || quiz.resultado != null) return
        val preguntas = catalogo.firstOrNull { it.id == quiz.cursoId }?.preguntas.orEmpty()
        val errores = ValidadorQuiz.validar(preguntas, quiz.respuestas)
        if (errores.isNotEmpty()) {
            _uiState.update { it.copy(quiz = quiz.copy(errores = errores), mensaje = "Responde todas las preguntas") }
            return
        }
        val inscripcion = _uiState.value.inscripciones[quiz.cursoId] ?: return
        _uiState.update { it.copy(quiz = quiz.copy(enviando = true, errores = emptyMap())) }
        viewModelScope.launch {
            escritura.withLock {
                val nombre = _uiState.value.nombreUsuario
                repository.enviarQuiz(inscripcion.id, ValidadorQuiz.enOrden(preguntas, quiz.respuestas), nombre)
                    .onSuccess { resultado ->
                        actualizarInscripciones(_uiState.value.inscripciones + (quiz.cursoId to resultado.inscripcion))
                        val recienTerminado = resultado.inscripcion.terminada && !inscripcion.terminada
                        val certificado = resultado.certificado
                        _uiState.update {
                            it.copy(
                                quiz = it.quiz?.takeIf { q -> q.cursoId == quiz.cursoId }
                                    ?.copy(enviando = false, resultado = resultado),
                                mensaje = if (recienTerminado) MENSAJE_CURSO_TERMINADO else it.mensaje,
                                certificados = if (certificado == null) it.certificados
                                    else listOf(certificado) + it.certificados.filter { c -> c.codigo != certificado.codigo },
                                certificadoNuevo = if (recienTerminado && certificado != null) certificado else it.certificadoNuevo
                            )
                        }
                    }
                    .onFailure { e ->
                        _uiState.update { it.copy(quiz = it.quiz?.copy(enviando = false), mensaje = e.message) }
                    }
            }
        }
    }

    fun reintentarQuiz() {
        val quiz = _uiState.value.quiz ?: return
        _uiState.update { it.copy(quiz = QuizEnCurso(quiz.cursoId)) }
    }

    fun cerrarQuiz() {
        _uiState.update { it.copy(quiz = null) }
    }

    fun cerrarFelicitacion() {
        _uiState.update { it.copy(certificadoNuevo = null, quiz = null) }
    }

    fun toggleSuscripcionPro() {
        _uiState.update { it.copy(suscritoPro = !it.suscritoPro) }
    }

    fun cancelarSuscripcionPro() {
        _uiState.update { it.copy(suscritoPro = false) }
    }

    fun mensajeMostrado() {
        _uiState.update { it.copy(mensaje = null) }
    }

    fun loginSolicitudAtendida() {
        _uiState.update { it.copy(pedirLogin = false) }
    }

    private fun usuarioOPedirLogin(): Long? {
        val id = _uiState.value.usuarioId
        if (id == null) _uiState.update { it.copy(pedirLogin = true) }
        return id
    }

    private fun actualizarInscripciones(inscripciones: Map<Int, InscripcionCurso>) {
        _uiState.update { it.copy(inscripciones = inscripciones, cursos = fusionar(catalogo, inscripciones)) }
    }

    companion object {
        const val MENSAJE_CURSO_TERMINADO = "¡Felicitaciones! Terminaste el curso."
        const val MENSAJE_QUIZ_DISPONIBLE = "Completaste todas las lecciones. Rinde el quiz final para terminar el curso."
    }

    private fun fusionar(
        cursos: List<CursoGastronomico>,
        inscripciones: Map<Int, InscripcionCurso>
    ): List<CursoGastronomico> = cursos.map { curso ->
        val completadas = inscripciones[curso.id]?.leccionesCompletadas.orEmpty()
        curso.copy(lecciones = curso.lecciones.map { it.copy(completada = it.id in completadas) })
    }
}
