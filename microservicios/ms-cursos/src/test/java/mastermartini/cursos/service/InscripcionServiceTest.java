package mastermartini.cursos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import mastermartini.cursos.DatosPrueba;
import mastermartini.cursos.dto.CertificadoResponse;
import mastermartini.cursos.dto.InscripcionResponse;
import mastermartini.cursos.dto.ResultadoQuizResponse;
import mastermartini.cursos.exception.ConflictoException;
import mastermartini.cursos.exception.RecursoNoEncontradoException;
import mastermartini.cursos.exception.ValidacionException;
import mastermartini.cursos.model.Curso;
import mastermartini.cursos.model.Inscripcion;
import mastermartini.cursos.repository.CursoRepository;
import mastermartini.cursos.repository.InscripcionRepository;

@ExtendWith(MockitoExtension.class)
class InscripcionServiceTest {

    @Mock
    private InscripcionRepository repo;

    @Mock
    private CursoRepository cursoRepo;

    @Mock
    private CertificadoService certificadoService;

    @InjectMocks
    private InscripcionService service;

    @Test
    void inscribirCreaInscripcionSinProgreso() {
        when(cursoRepo.findById(1L)).thenReturn(Optional.of(DatosPrueba.curso()));
        when(repo.existsByUsuarioIdAndCursoId(3L, 1L)).thenReturn(false);
        when(repo.save(any(Inscripcion.class))).thenAnswer(inv -> {
            Inscripcion i = inv.getArgument(0);
            i.setId(5L);
            return i;
        });

        InscripcionResponse r = service.inscribir(1L, 3L);

        assertThat(r.getId()).isEqualTo(5L);
        assertThat(r.getUsuarioId()).isEqualTo(3L);
        assertThat(r.getCursoId()).isEqualTo(1L);
        assertThat(r.getFechaInscripcion()).isNotNull();
        assertThat(r.getTotalLecciones()).isEqualTo(3);
        assertThat(r.getPorcentaje()).isZero();
        assertThat(r.isTerminada()).isFalse();
    }

    @Test
    void inscribirEnCursoInexistenteLanza404() {
        when(cursoRepo.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.inscribir(9L, 3L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("Curso con id 9 no encontrado");
        verify(repo, never()).save(any());
    }

    @Test
    void inscribirDosVecesLanza409() {
        when(cursoRepo.findById(1L)).thenReturn(Optional.of(DatosPrueba.curso()));
        when(repo.existsByUsuarioIdAndCursoId(3L, 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.inscribir(1L, 3L))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("El usuario 3 ya está inscrito en el curso 1");
        verify(repo, never()).save(any());
    }

    @Test
    void listarPorUsuario() {
        Inscripcion i = DatosPrueba.inscripcion(DatosPrueba.curso());
        i.getLeccionesCompletadas().add(102L);
        when(repo.findByUsuarioIdOrderByFechaInscripcionDescIdDesc(3L)).thenReturn(List.of(i));

        List<InscripcionResponse> resultado = service.listarPorUsuario(3L);

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getCursoTitulo()).isEqualTo("Bombonería de Autor");
        assertThat(resultado.get(0).getLeccionesCompletadas()).containsExactly(102L);
        assertThat(resultado.get(0).getPorcentaje()).isEqualTo(33);
    }

    @Test
    void completarLeccionSinTerminarCurso() {
        Inscripcion i = DatosPrueba.inscripcion(DatosPrueba.curso());
        when(repo.findById(5L)).thenReturn(Optional.of(i));
        when(repo.save(any(Inscripcion.class))).thenAnswer(inv -> inv.getArgument(0));

        InscripcionResponse r = service.completarLeccion(5L, 101L, null);

        assertThat(r.getLeccionesCompletadas()).containsExactly(101L);
        assertThat(r.isTerminada()).isFalse();
        assertThat(r.getFechaTermino()).isNull();
    }

    @Test
    void completarUltimaLeccionSinQuizNoTerminaPeroHabilitaElQuiz() {
        Inscripcion i = DatosPrueba.inscripcion(DatosPrueba.curso());
        i.getLeccionesCompletadas().addAll(Set.of(101L, 102L));
        when(repo.findById(5L)).thenReturn(Optional.of(i));
        when(repo.save(any(Inscripcion.class))).thenAnswer(inv -> inv.getArgument(0));

        InscripcionResponse r = service.completarLeccion(5L, 103L, null);

        assertThat(r.getPorcentaje()).isEqualTo(100);
        assertThat(r.isQuizDisponible()).isTrue();
        assertThat(r.isTerminada()).isFalse();
        assertThat(r.getFechaTermino()).isNull();
    }

    @Test
    void completarUltimaLeccionConQuizYaAprobadoTerminaElCurso() {
        Inscripcion i = DatosPrueba.inscripcion(DatosPrueba.curso());
        i.getLeccionesCompletadas().addAll(Set.of(101L, 102L));
        i.setQuizAprobado(true);
        when(repo.findById(5L)).thenReturn(Optional.of(i));
        when(repo.save(any(Inscripcion.class))).thenAnswer(inv -> inv.getArgument(0));

        InscripcionResponse r = service.completarLeccion(5L, 103L, null);

        assertThat(r.isTerminada()).isTrue();
        assertThat(r.getFechaTermino()).isNotNull();
        verify(certificadoService).emitir(i, null);
    }


    private Inscripcion inscripcionConTodasLasLecciones() {
        Inscripcion i = DatosPrueba.inscripcion(DatosPrueba.curso());
        i.getLeccionesCompletadas().addAll(Set.of(101L, 102L, 103L));
        when(repo.findById(5L)).thenReturn(Optional.of(i));
        return i;
    }

    @Test
    void aprobarElQuizTerminaElCurso() {
        inscripcionConTodasLasLecciones();
        when(repo.save(any(Inscripcion.class))).thenAnswer(inv -> inv.getArgument(0));

        ResultadoQuizResponse r = service.enviarQuiz(5L, DatosPrueba.RESPUESTAS_CORRECTAS, null);

        assertThat(r.isAprobado()).isTrue();
        assertThat(r.getPorcentaje()).isEqualTo(100);
        assertThat(r.getInscripcion().isQuizAprobado()).isTrue();
        assertThat(r.getInscripcion().isTerminada()).isTrue();
        assertThat(r.getInscripcion().getFechaTermino()).isNotNull();
    }

    @Test
    void aprobarElQuizEmiteElCertificadoConElNombreEnviado() {
        Inscripcion i = inscripcionConTodasLasLecciones();
        when(repo.save(any(Inscripcion.class))).thenAnswer(inv -> inv.getArgument(0));
        CertificadoResponse certificado = new CertificadoResponse("MM-ABCD-EFGH", 3L, "Valentina Soto", 1L,
                "Bombonería de Autor", "Chef Matteo Rossi", 3, LocalDateTime.of(2026, 12, 2, 19, 0));
        when(certificadoService.emitir(i, "Valentina Soto")).thenReturn(certificado);

        ResultadoQuizResponse r = service.enviarQuiz(5L, DatosPrueba.RESPUESTAS_CORRECTAS, "Valentina Soto");

        assertThat(r.getCertificado()).isEqualTo(certificado);
    }

    @Test
    void reprobarElQuizNoEmiteCertificado() {
        inscripcionConTodasLasLecciones();
        when(repo.save(any(Inscripcion.class))).thenAnswer(inv -> inv.getArgument(0));

        ResultadoQuizResponse r = service.enviarQuiz(5L, List.of(0, 0, 0, 0, 0), "Valentina Soto");

        assertThat(r.getCertificado()).isNull();
        verify(certificadoService, never()).emitir(any(), any());
    }

    @Test
    void completarLeccionSinTerminarNoEmiteCertificado() {
        Inscripcion i = DatosPrueba.inscripcion(DatosPrueba.curso());
        when(repo.findById(5L)).thenReturn(Optional.of(i));
        when(repo.save(any(Inscripcion.class))).thenAnswer(inv -> inv.getArgument(0));

        service.completarLeccion(5L, 101L, null);

        verify(certificadoService, never()).emitir(any(), isNull());
    }

    @Test
    void reprobarElQuizNoTerminaYGuardaElPorcentaje() {
        inscripcionConTodasLasLecciones();
        when(repo.save(any(Inscripcion.class))).thenAnswer(inv -> inv.getArgument(0));

        ResultadoQuizResponse r = service.enviarQuiz(5L, List.of(0, 0, 0, 0, 0), null);

        assertThat(r.isAprobado()).isFalse();
        assertThat(r.getPorcentaje()).isEqualTo(40);
        assertThat(r.getInscripcion().isTerminada()).isFalse();
        assertThat(r.getInscripcion().getQuizPorcentaje()).isEqualTo(40);
    }

    @Test
    void reintentarConPeorNotaConservaElMejorPorcentajeYLaAprobacion() {
        Inscripcion i = inscripcionConTodasLasLecciones();
        i.setQuizAprobado(true);
        i.setQuizPorcentaje(80);
        when(repo.save(any(Inscripcion.class))).thenAnswer(inv -> inv.getArgument(0));

        ResultadoQuizResponse r = service.enviarQuiz(5L, List.of(0, 0, 0, 0, 0), null);

        assertThat(r.isAprobado()).isFalse();
        assertThat(r.getInscripcion().getQuizPorcentaje()).isEqualTo(80);
        assertThat(r.getInscripcion().isQuizAprobado()).isTrue();
    }

    @Test
    void quizSinCompletarLeccionesLanza409() {
        Inscripcion i = DatosPrueba.inscripcion(DatosPrueba.curso());
        i.getLeccionesCompletadas().add(101L);
        when(repo.findById(5L)).thenReturn(Optional.of(i));

        assertThatThrownBy(() -> service.enviarQuiz(5L, DatosPrueba.RESPUESTAS_CORRECTAS, null))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("Completa todas las lecciones antes de rendir el quiz");
        verify(repo, never()).save(any());
    }

    @Test
    void quizEnInscripcionInexistenteLanza404() {
        when(repo.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.enviarQuiz(9L, DatosPrueba.RESPUESTAS_CORRECTAS, null))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void quizConRespuestasIncompletasLanza400() {
        inscripcionConTodasLasLecciones();

        assertThatThrownBy(() -> service.enviarQuiz(5L, List.of(0, 1), null))
                .isInstanceOf(ValidacionException.class);
        verify(repo, never()).save(any());
    }

    @Test
    void completarDeNuevoNoCambiaLaFechaDeTermino() {
        Inscripcion i = DatosPrueba.inscripcion(DatosPrueba.curso());
        i.getLeccionesCompletadas().addAll(Set.of(101L, 102L, 103L));
        LocalDateTime termino = LocalDateTime.of(2026, 12, 1, 18, 0);
        i.setFechaTermino(termino);
        when(repo.findById(5L)).thenReturn(Optional.of(i));
        when(repo.save(any(Inscripcion.class))).thenAnswer(inv -> inv.getArgument(0));

        InscripcionResponse r = service.completarLeccion(5L, 103L, null);

        assertThat(r.getLeccionesCompletadas()).containsExactly(101L, 102L, 103L);
        assertThat(r.getFechaTermino()).isEqualTo(termino);
    }

    @Test
    void completarEnInscripcionInexistenteLanza404() {
        when(repo.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.completarLeccion(9L, 101L, null))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("Inscripción con id 9 no encontrada");
    }

    @Test
    void completarLeccionDeOtroCursoLanza404() {
        Curso curso = DatosPrueba.curso();
        when(repo.findById(5L)).thenReturn(Optional.of(DatosPrueba.inscripcion(curso)));

        assertThatThrownBy(() -> service.completarLeccion(5L, 999L, null))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("La lección 999 no pertenece al curso de la inscripción");
        verify(repo, never()).save(any());
    }

    // ---- Curso sin quiz (M25) ----

    @Test
    void cursoSinPreguntasTerminaAlCompletarLasLeccionesConElNombre() {
        Curso curso = DatosPrueba.curso();
        curso.getPreguntas().clear();
        Inscripcion i = DatosPrueba.inscripcion(curso);
        i.getLeccionesCompletadas().addAll(Set.of(101L, 102L));
        when(repo.findById(5L)).thenReturn(Optional.of(i));
        when(repo.save(any(Inscripcion.class))).thenAnswer(inv -> inv.getArgument(0));

        InscripcionResponse r = service.completarLeccion(5L, 103L, "Valentina Soto");

        assertThat(r.isTerminada()).isTrue();
        assertThat(r.getFechaTermino()).isNotNull();
        assertThat(r.isQuizDisponible()).isFalse();
        assertThat(r.isQuizAprobado()).isFalse();
        verify(certificadoService).emitir(i, "Valentina Soto");
    }

    @Test
    void cursoSinPreguntasConLeccionesPendientesNoTermina() {
        Curso curso = DatosPrueba.curso();
        curso.getPreguntas().clear();
        Inscripcion i = DatosPrueba.inscripcion(curso);
        when(repo.findById(5L)).thenReturn(Optional.of(i));
        when(repo.save(any(Inscripcion.class))).thenAnswer(inv -> inv.getArgument(0));

        InscripcionResponse r = service.completarLeccion(5L, 101L, "Valentina Soto");

        assertThat(r.isTerminada()).isFalse();
        assertThat(r.isQuizDisponible()).isFalse();
        verify(certificadoService, never()).emitir(any(), any());
    }

    @Test
    void cursoConPreguntasSigueExigiendoElQuizAunqueVengaElNombre() {
        Inscripcion i = DatosPrueba.inscripcion(DatosPrueba.curso());
        i.getLeccionesCompletadas().addAll(Set.of(101L, 102L));
        when(repo.findById(5L)).thenReturn(Optional.of(i));
        when(repo.save(any(Inscripcion.class))).thenAnswer(inv -> inv.getArgument(0));

        InscripcionResponse r = service.completarLeccion(5L, 103L, "Valentina Soto");

        assertThat(r.isTerminada()).isFalse();
        assertThat(r.isQuizDisponible()).isTrue();
        verify(certificadoService, never()).emitir(any(), any());
    }

    @Test
    void quizEnCursoSinPreguntasLanza409() {
        Curso curso = DatosPrueba.curso();
        curso.getPreguntas().clear();
        Inscripcion i = DatosPrueba.inscripcion(curso);
        i.getLeccionesCompletadas().addAll(Set.of(101L, 102L, 103L));
        when(repo.findById(5L)).thenReturn(Optional.of(i));

        assertThatThrownBy(() -> service.enviarQuiz(5L, List.of(0, 1, 2), null))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("Este curso no tiene quiz");
    }
}
