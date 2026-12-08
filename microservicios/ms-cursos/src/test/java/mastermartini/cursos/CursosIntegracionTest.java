package mastermartini.cursos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import mastermartini.cursos.cliente.UsuariosCliente;
import mastermartini.cursos.dto.CertificadoResponse;
import mastermartini.cursos.dto.CursoResponse;
import mastermartini.cursos.dto.InscripcionResponse;
import mastermartini.cursos.dto.LeccionResponse;
import mastermartini.cursos.dto.PreguntaEditorResponse;
import mastermartini.cursos.dto.PreguntaRequest;
import mastermartini.cursos.dto.PreguntasRequest;
import mastermartini.cursos.dto.ResultadoQuizResponse;
import mastermartini.cursos.dto.UsuarioRemoto;
import mastermartini.cursos.exception.AccesoDenegadoException;
import mastermartini.cursos.exception.ConflictoException;
import mastermartini.cursos.exception.RecursoNoEncontradoException;
import mastermartini.cursos.model.Pregunta;
import mastermartini.cursos.model.Rol;
import mastermartini.cursos.repository.CursoRepository;
import mastermartini.cursos.service.CertificadoService;
import mastermartini.cursos.service.CursoService;
import mastermartini.cursos.service.InscripcionService;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:cursos_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.show-sql=false"
})
class CursosIntegracionTest {

    @Autowired
    private CursoService cursoService;

    @Autowired
    private InscripcionService inscripcionService;

    @Autowired
    private CertificadoService certificadoService;

    @Autowired
    private CursoRepository cursoRepository;

    @Autowired
    private TransactionTemplate transaccion;

    /** ms-usuarios no está levantado en las pruebas: se simula. */
    @MockitoBean
    private UsuariosCliente usuarios;

    @Test
    void datosSemillaCompletos() {
        List<CursoResponse> cursos = cursoService.listar();
        assertThat(cursos).hasSize(7);
        assertThat(cursos.stream().mapToInt(CursoResponse::getLeccionesCount).sum()).isEqualTo(38);
        assertThat(cursos.get(0).getLecciones()).extracting(LeccionResponse::getId)
                .containsExactly(101L, 102L, 103L, 104L, 105L, 106L);
        assertThat(cursos.get(2).getEspecialidades())
                .containsExactly("BOLLERIA", "MASAS_DE_HOJA", "PRODUCTOS_DE_HORNEO");
        assertThat(cursos.get(2).getPrecio()).isEqualTo(7990);

        assertThat(cursos).extracting(CursoResponse::getRating).doesNotHaveDuplicates();
        assertThat(cursos).extracting(CursoResponse::getAutorId).containsOnlyNulls();
        assertThat(cursos.get(3).getImagen()).isEqualTo("curso_gelato_orasi");
        assertThat(cursos.get(6).getImagen()).isEqualTo("curso_mousse_bravocrem");
        assertThat(cursos.get(4).getPrecioOriginal()).isEqualTo(14290);

        for (CursoResponse c : cursos) {
            assertThat(c.getModulos()).hasSizeBetween(2, 3);
            assertThat(c.getPreguntas()).hasSize(5).allSatisfy(p -> assertThat(p.getOpciones()).hasSize(4));
            List<Integer> numerosModulo = c.getModulos().stream().map(m -> m.getNumero()).toList();
            assertThat(c.getLecciones()).allSatisfy(l -> {
                assertThat(l.getContenido()).isNotBlank().doesNotContain("en preparación").contains("# Objetivo");
                assertThat(numerosModulo).contains(l.getModulo());
            });
            assertThat(c.getLecciones()).extracting(LeccionResponse::getModulo).containsAll(numerosModulo);
        }
    }

    @Test
    void flujoCompletoLeccionesQuizReprobadoYAprobado() {
        InscripcionResponse inscripcion = inscripcionService.inscribir(4L, 77L);

        Long id = inscripcion.getId();
        assertThatThrownBy(() -> inscripcionService.enviarQuiz(id, List.of(0, 0, 0, 0, 0), null))
                .isInstanceOf(ConflictoException.class);

        for (long leccionId = 401; leccionId <= 404; leccionId++) {
            inscripcion = inscripcionService.completarLeccion(id, leccionId, null);
        }
        assertThat(inscripcion.getPorcentaje()).isEqualTo(100);
        assertThat(inscripcion.isQuizDisponible()).isTrue();
        assertThat(inscripcion.isTerminada()).isFalse();

        List<Integer> correctas = respuestasCorrectas(4L);
        List<Integer> incorrectas = correctas.stream().map(r -> (r + 1) % 4).toList();

        ResultadoQuizResponse reprobado = inscripcionService.enviarQuiz(id, incorrectas, "Ana Pérez");
        assertThat(reprobado.isAprobado()).isFalse();
        assertThat(reprobado.getPorcentaje()).isZero();
        assertThat(reprobado.getInscripcion().isTerminada()).isFalse();
        assertThat(reprobado.getCertificado()).isNull();
        assertThat(certificadoService.listarPorUsuario(77L)).isEmpty();

        ResultadoQuizResponse aprobado = inscripcionService.enviarQuiz(id, correctas, "Ana Pérez");
        assertThat(aprobado.isAprobado()).isTrue();
        assertThat(aprobado.getPorcentaje()).isEqualTo(100);
        assertThat(aprobado.getInscripcion().isTerminada()).isTrue();

        InscripcionResponse guardada = inscripcionService.listarPorUsuario(77L).get(0);
        assertThat(guardada.isTerminada()).isTrue();
        assertThat(guardada.isQuizAprobado()).isTrue();
        assertThat(guardada.getQuizPorcentaje()).isEqualTo(100);

        CertificadoResponse certificado = aprobado.getCertificado();
        assertThat(certificado).isNotNull();
        assertThat(certificado.getCodigo()).matches("MM-[2-9A-HJKMNP-Z]{4}-[2-9A-HJKMNP-Z]{4}");
        assertThat(certificado.getUsuarioNombre()).isEqualTo("Ana Pérez");
        assertThat(certificado.getCursoId()).isEqualTo(4L);
        assertThat(certificado.getChef()).isNotBlank();
        assertThat(certificado.getHoras()).isPositive();

        ResultadoQuizResponse otraVez = inscripcionService.enviarQuiz(id, correctas, "Otro Nombre");
        inscripcionService.completarLeccion(id, 401L, null);
        assertThat(otraVez.getCertificado().getCodigo()).isEqualTo(certificado.getCodigo());
        assertThat(certificadoService.listarPorUsuario(77L)).extracting(CertificadoResponse::getCodigo)
                .containsExactly(certificado.getCodigo());

        assertThat(certificadoService.verificar(certificado.getCodigo().toLowerCase()).getUsuarioNombre())
                .isEqualTo("Ana Pérez");
        assertThatThrownBy(() -> certificadoService.verificar("MM-0000-0000"))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    @Transactional
    void crearCursoDespuesDeLaSemillaNoChocaConLosIds() {
        when(usuarios.obtener(2L)).thenReturn(new UsuarioRemoto(2L, "Ana Pérez", Rol.CHEF));

        CursoResponse nuevo = cursoService.crear(DatosPrueba.cursoRequest(), 2L);

        assertThat(nuevo.getId()).isGreaterThan(7L);
        assertThat(nuevo.getAutorId()).isEqualTo(2L);
        assertThat(nuevo.getLecciones()).allSatisfy(l -> assertThat(l.getId()).isGreaterThan(705L));
        assertThat(cursoRepository.findById(nuevo.getId()).orElseThrow().getAutorId()).isEqualTo(2L);
    }

    @Test
    @Transactional
    void cursoConPortadaYVideoSubidosSeGuardaYSeEdita() {
        when(usuarios.obtener(2L)).thenReturn(new UsuarioRemoto(2L, "Ana Pérez", Rol.CHEF));
        var req = DatosPrueba.cursoRequest();
        req.setImagen("/media/3f2a9c1e-0b7d-4e55-9a10-2b6c8d9e0f12.jpg");
        req.getLecciones().get(0).setVideo("/media/77aa9c1e-0b7d-4e55-9a10-2b6c8d9e0f12.mp4");
        req.getLecciones().get(0).setContenido("# Objetivo\nTemplar\n\n# Paso a paso\n1. Fundir");

        CursoResponse nuevo = cursoService.crear(req, 2L);
        assertThat(nuevo.getImagen()).isEqualTo("/media/3f2a9c1e-0b7d-4e55-9a10-2b6c8d9e0f12.jpg");
        assertThat(nuevo.getLecciones().get(0).getVideo()).isEqualTo("/media/77aa9c1e-0b7d-4e55-9a10-2b6c8d9e0f12.mp4");
        assertThat(nuevo.getLecciones().get(0).getContenido()).startsWith("# Objetivo");

        req.getLecciones().get(0).setContenido("# Objetivo\nTemplar mejor");
        req.getLecciones().get(0).setVideo(null);
        CursoResponse editado = cursoService.actualizar(nuevo.getId(), req, 2L);
        assertThat(editado.getLecciones().get(0).getContenido()).isEqualTo("# Objetivo\nTemplar mejor");
        assertThat(editado.getLecciones().get(0).getVideo()).isNull();
        assertThat(editado.getLecciones().get(0).getId()).isEqualTo(nuevo.getLecciones().get(0).getId());
    }

    @Test
    @Transactional
    void cursoSemillaSoloLoEditaUnAdmin() {
        when(usuarios.obtener(2L)).thenReturn(new UsuarioRemoto(2L, "Ana Pérez", Rol.CHEF));
        when(usuarios.obtener(4L)).thenReturn(new UsuarioRemoto(4L, "Admin Martini", Rol.ADMIN));

        assertThatThrownBy(() -> cursoService.actualizar(1L, DatosPrueba.cursoRequest(), 2L))
                .isInstanceOf(AccesoDenegadoException.class);

        CursoResponse editado = cursoService.actualizar(1L, DatosPrueba.cursoRequest(), 4L);
        assertThat(editado.getTitulo()).isEqualTo("Entremets con Decor Up");
        assertThat(editado.getAutorId()).isNull();
    }

    // ---- M25: editor del quiz y curso sin quiz ----

    private PreguntasRequest tresPreguntas(int correcta) {
        return new PreguntasRequest(List.of(
                new PreguntaRequest("¿Uno?", List.of("a", "b", "c", "d"), correcta),
                new PreguntaRequest("¿Dos?", List.of("a", "b", "c", "d"), correcta),
                new PreguntaRequest("¿Tres?", List.of("a", "b", "c", "d"), correcta)));
    }

    @Test
    @Transactional
    void cursoSinQuizTerminaConLasLeccionesYLuegoSeLeAgreganPreguntas() {
        when(usuarios.obtener(2L)).thenReturn(new UsuarioRemoto(2L, "Ana Pérez", Rol.CHEF));
        CursoResponse curso = cursoService.crear(DatosPrueba.cursoRequest(), 2L);
        assertThat(curso.getPreguntas()).isEmpty();

        Long id = inscripcionService.inscribir(curso.getId(), 78L).getId();
        InscripcionResponse r = inscripcionService.completarLeccion(id, curso.getLecciones().get(0).getId(), "Vale Soto");
        assertThat(r.isTerminada()).isFalse();
        r = inscripcionService.completarLeccion(id, curso.getLecciones().get(1).getId(), "Vale Soto");
        assertThat(r.isTerminada()).isTrue();
        assertThat(r.isQuizDisponible()).isFalse();
        assertThat(certificadoService.listarPorUsuario(78L)).singleElement()
                .satisfies(c -> assertThat(c.getUsuarioNombre()).isEqualTo("Vale Soto"));

        // Otro alumno a medio camino cuando el chef agrega el quiz: ahora debe rendirlo.
        Long otro = inscripcionService.inscribir(curso.getId(), 79L).getId();
        inscripcionService.completarLeccion(otro, curso.getLecciones().get(0).getId(), null);

        List<PreguntaEditorResponse> guardadas = cursoService.reemplazarPreguntas(curso.getId(), tresPreguntas(2), 2L);
        assertThat(guardadas).extracting(PreguntaEditorResponse::getNumero).containsExactly(1, 2, 3);
        assertThat(cursoService.obtener(curso.getId()).getPreguntas()).hasSize(3);
        assertThat(cursoService.preguntasParaEditar(curso.getId(), 2L))
                .extracting(PreguntaEditorResponse::getRespuestaCorrecta).containsExactly(2, 2, 2);

        assertThat(inscripcionService.listarPorUsuario(78L).get(0).isTerminada()).isTrue();
        assertThat(certificadoService.listarPorUsuario(78L)).hasSize(1);

        r = inscripcionService.completarLeccion(otro, curso.getLecciones().get(1).getId(), null);
        assertThat(r.isTerminada()).isFalse();
        assertThat(r.isQuizDisponible()).isTrue();
        assertThat(inscripcionService.enviarQuiz(otro, List.of(2, 2, 2), "Pedro").getInscripcion().isTerminada()).isTrue();
    }

    @Test
    @Transactional
    void reemplazarElQuizDeLaSemillaConservaLaAprobacion() {
        when(usuarios.obtener(4L)).thenReturn(new UsuarioRemoto(4L, "Admin Martini", Rol.ADMIN));
        Long id = inscripcionService.inscribir(4L, 80L).getId();
        for (long leccionId = 401; leccionId <= 404; leccionId++) {
            inscripcionService.completarLeccion(id, leccionId, null);
        }
        assertThat(inscripcionService.enviarQuiz(id, respuestasCorrectas(4L), "Ana").isAprobado()).isTrue();

        // Dos veces seguidas: la clave única (curso_id, numero) no debe chocar al reemplazar.
        cursoService.reemplazarPreguntas(4L, tresPreguntas(1), 4L);
        cursoService.reemplazarPreguntas(4L, tresPreguntas(3), 4L);
        cursoRepository.flush();

        assertThat(cursoService.preguntasParaEditar(4L, 4L))
                .extracting(PreguntaEditorResponse::getRespuestaCorrecta).containsExactly(3, 3, 3);
        InscripcionResponse guardada = inscripcionService.listarPorUsuario(80L).get(0);
        assertThat(guardada.isTerminada()).isTrue();
        assertThat(guardada.isQuizAprobado()).isTrue();
        assertThat(certificadoService.listarPorUsuario(80L)).hasSize(1);
    }

    @Autowired
    private JdbcTemplate jdbc;

    /** V7 termina las inscripciones que ya tenían todo completo en un curso sin quiz, y solo esas. */
    @Test
    @Transactional
    void migracionV7TerminaSoloCursosSinQuizCompletos() throws Exception {
        when(usuarios.obtener(2L)).thenReturn(new UsuarioRemoto(2L, "Ana Pérez", Rol.CHEF));
        CursoResponse sinQuiz = cursoService.crear(DatosPrueba.cursoRequest(), 2L);
        Long completa = inscripcionService.inscribir(sinQuiz.getId(), 81L).getId();
        Long aMedias = inscripcionService.inscribir(sinQuiz.getId(), 82L).getId();
        for (LeccionResponse l : sinQuiz.getLecciones()) {
            inscripcionService.completarLeccion(completa, l.getId(), null);
        }
        inscripcionService.completarLeccion(aMedias, sinQuiz.getLecciones().get(0).getId(), null);
        Long conQuiz = inscripcionService.inscribir(4L, 83L).getId();
        for (long leccionId = 401; leccionId <= 404; leccionId++) {
            inscripcionService.completarLeccion(conQuiz, leccionId, null);
        }
        cursoRepository.flush();
        // Estado anterior a M25: nadie terminado.
        jdbc.update("UPDATE inscripciones SET fecha_termino = NULL WHERE id IN (?, ?, ?)", completa, aMedias, conQuiz);

        String v7 = new String(getClass().getResourceAsStream("/db/migration/V7__curso_sin_quiz_termina.sql").readAllBytes(),
                java.nio.charset.StandardCharsets.UTF_8);
        jdbc.execute(v7.lines().filter(l -> !l.startsWith("--")).collect(java.util.stream.Collectors.joining("\n")).replace(";", ""));

        String sql = "SELECT fecha_termino IS NOT NULL FROM inscripciones WHERE id = ?";
        assertThat(jdbc.queryForObject(sql, Boolean.class, completa)).isTrue();
        assertThat(jdbc.queryForObject(sql, Boolean.class, aMedias)).isFalse();
        assertThat(jdbc.queryForObject(sql, Boolean.class, conQuiz)).isFalse();
    }

    private List<Integer> respuestasCorrectas(Long cursoId) {
        return transaccion.execute(estado -> cursoRepository.findById(cursoId).orElseThrow()
                .getPreguntas().stream().map(Pregunta::getRespuestaCorrecta).toList());
    }
}
