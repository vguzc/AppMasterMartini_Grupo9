package mastermartini.cursos.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mastermartini.cursos.dto.CertificadoResponse;
import mastermartini.cursos.dto.InscripcionResponse;
import mastermartini.cursos.dto.ResultadoQuizResponse;
import mastermartini.cursos.exception.ConflictoException;
import mastermartini.cursos.exception.RecursoNoEncontradoException;
import mastermartini.cursos.model.Curso;
import mastermartini.cursos.model.Inscripcion;
import mastermartini.cursos.model.Leccion;
import mastermartini.cursos.repository.CursoRepository;
import mastermartini.cursos.repository.InscripcionRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class InscripcionService {

    private final InscripcionRepository repo;
    private final CursoRepository cursoRepo;
    private final CertificadoService certificadoService;

    public InscripcionResponse inscribir(Long cursoId, Long usuarioId) {
        Curso curso = cursoRepo.findById(cursoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Curso con id " + cursoId + " no encontrado"));
        if (repo.existsByUsuarioIdAndCursoId(usuarioId, cursoId)) {
            throw new ConflictoException("El usuario " + usuarioId + " ya está inscrito en el curso " + cursoId);
        }
        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setUsuarioId(usuarioId);
        inscripcion.setCurso(curso);
        inscripcion.setFechaInscripcion(ahora());
        return InscripcionResponse.desde(repo.save(inscripcion));
    }

    @Transactional(readOnly = true)
    public List<InscripcionResponse> listarPorUsuario(Long usuarioId) {
        return repo.findByUsuarioIdOrderByFechaInscripcionDescIdDesc(usuarioId).stream()
                .map(InscripcionResponse::desde).toList();
    }

    /** [usuarioNombre] va al certificado si con esta lección termina un curso sin quiz (M25); null = nombre por defecto. */
    public InscripcionResponse completarLeccion(Long inscripcionId, Long leccionId, String usuarioNombre) {
        Inscripcion inscripcion = buscar(inscripcionId);
        List<Leccion> lecciones = inscripcion.getCurso().getLecciones();
        boolean perteneceAlCurso = lecciones.stream().anyMatch(l -> l.getId().equals(leccionId));
        if (!perteneceAlCurso) {
            throw new RecursoNoEncontradoException("La lección " + leccionId + " no pertenece al curso de la inscripción");
        }

        inscripcion.getLeccionesCompletadas().add(leccionId);
        actualizarTermino(inscripcion);
        Inscripcion guardada = repo.save(inscripcion);
        certificadoSiTermino(guardada, usuarioNombre);
        return InscripcionResponse.desde(guardada);
    }

    public ResultadoQuizResponse enviarQuiz(Long inscripcionId, List<Integer> respuestas, String usuarioNombre) {
        Inscripcion inscripcion = buscar(inscripcionId);
        if (!todasCompletadas(inscripcion)) {
            throw new ConflictoException("Completa todas las lecciones antes de rendir el quiz");
        }
        CorreccionQuiz.Resultado resultado = CorreccionQuiz.corregir(inscripcion.getCurso().getPreguntas(), respuestas);

        Integer mejor = inscripcion.getQuizPorcentaje();
        inscripcion.setQuizPorcentaje(mejor == null ? resultado.porcentaje() : Math.max(mejor, resultado.porcentaje()));
        if (resultado.aprobado()) {
            inscripcion.setQuizAprobado(true);
        }
        actualizarTermino(inscripcion);
        Inscripcion guardada = repo.save(inscripcion);
        CertificadoResponse certificado = certificadoSiTermino(guardada, usuarioNombre);
        return new ResultadoQuizResponse(resultado.correctas(), resultado.total(), resultado.porcentaje(),
                resultado.aprobado(), resultado.detalle(), InscripcionResponse.desde(guardada), certificado);
    }

    private CertificadoResponse certificadoSiTermino(Inscripcion inscripcion, String usuarioNombre) {
        return inscripcion.getFechaTermino() == null ? null : certificadoService.emitir(inscripcion, usuarioNombre);
    }

    private Inscripcion buscar(Long inscripcionId) {
        return repo.findById(inscripcionId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Inscripción con id " + inscripcionId + " no encontrada"));
    }

    private boolean todasCompletadas(Inscripcion inscripcion) {
        return inscripcion.getCurso().getLecciones().stream()
                .allMatch(l -> inscripcion.getLeccionesCompletadas().contains(l.getId()));
    }

    /**
     * Regla de término (M13 + M25): todas las lecciones completadas y, si el curso tiene quiz, el quiz aprobado.
     * Un curso sin preguntas termina solo con las lecciones. Una inscripción terminada no vuelve atrás
     * aunque después cambien las preguntas.
     */
    private void actualizarTermino(Inscripcion inscripcion) {
        boolean quizCumplido = inscripcion.isQuizAprobado() || inscripcion.getCurso().getPreguntas().isEmpty();
        if (inscripcion.getFechaTermino() == null && quizCumplido && todasCompletadas(inscripcion)) {
            inscripcion.setFechaTermino(ahora());
        }
    }

    private LocalDateTime ahora() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }
}
