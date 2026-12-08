package mastermartini.cursos.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import mastermartini.cursos.dto.CertificadoResponse;
import mastermartini.cursos.dto.InscripcionResponse;
import mastermartini.cursos.dto.ResultadoQuizResponse;
import mastermartini.cursos.exception.ConflictoException;
import mastermartini.cursos.exception.RecursoNoEncontradoException;
import mastermartini.cursos.exception.ValidacionException;
import mastermartini.cursos.service.InscripcionService;

@WebMvcTest(InscripcionController.class)
class InscripcionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InscripcionService service;

    private InscripcionResponse respuesta(List<Long> completadas, LocalDateTime termino) {
        return new InscripcionResponse(5L, 3L, 1L, "Bombonería de Autor",
                LocalDateTime.of(2026, 12, 1, 10, 0), completadas, 3,
                completadas.size() * 100 / 3, termino != null, termino,
                completadas.size() == 3, termino != null, termino != null ? 100 : null);
    }

    @Test
    void inscribirDevuelve201() throws Exception {
        when(service.inscribir(1L, 3L)).thenReturn(respuesta(List.of(), null));

        mockMvc.perform(post("/api/cursos/1/inscripciones").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuarioId\":3}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.cursoId").value(1))
                .andExpect(jsonPath("$.terminada").value(false))
                .andExpect(jsonPath("$.fechaInscripcion").value("2026-12-01T10:00:00"));
    }

    @Test
    void inscribirSinUsuarioDevuelve400() throws Exception {
        mockMvc.perform(post("/api/cursos/1/inscripciones").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.usuarioId").value("El usuarioId es obligatorio"));
        verify(service, never()).inscribir(anyLong(), anyLong());
    }

    @Test
    void inscribirEnCursoInexistenteDevuelve404() throws Exception {
        when(service.inscribir(9L, 3L)).thenThrow(new RecursoNoEncontradoException("Curso con id 9 no encontrado"));

        mockMvc.perform(post("/api/cursos/9/inscripciones").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuarioId\":3}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("Curso con id 9 no encontrado"));
    }

    @Test
    void inscribirDuplicadoDevuelve409() throws Exception {
        when(service.inscribir(1L, 3L))
                .thenThrow(new ConflictoException("El usuario 3 ya está inscrito en el curso 1"));

        mockMvc.perform(post("/api/cursos/1/inscripciones").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuarioId\":3}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.mensaje").value("El usuario 3 ya está inscrito en el curso 1"));
    }

    @Test
    void listarPorUsuarioDevuelve200() throws Exception {
        when(service.listarPorUsuario(3L)).thenReturn(List.of(respuesta(List.of(101L), null)));

        mockMvc.perform(get("/api/inscripciones").param("usuarioId", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].usuarioId").value(3))
                .andExpect(jsonPath("$[0].leccionesCompletadas[0]").value(101))
                .andExpect(jsonPath("$[0].porcentaje").value(33));
    }

    @Test
    void listarSinUsuarioIdDevuelve400() throws Exception {
        mockMvc.perform(get("/api/inscripciones"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
        verify(service, never()).listarPorUsuario(any());
    }

    @Test
    void completarLeccionDevuelve200() throws Exception {
        when(service.completarLeccion(5L, 101L, null)).thenReturn(respuesta(List.of(101L), null));

        mockMvc.perform(put("/api/inscripciones/5/lecciones/101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.leccionesCompletadas[0]").value(101))
                .andExpect(jsonPath("$.terminada").value(false));
    }

    @Test
    void completarUltimaLeccionDevuelveTerminada() throws Exception {
        LocalDateTime termino = LocalDateTime.of(2026, 12, 2, 18, 30);
        when(service.completarLeccion(5L, 103L, null)).thenReturn(respuesta(List.of(101L, 102L, 103L), termino));

        mockMvc.perform(put("/api/inscripciones/5/lecciones/103"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.porcentaje").value(100))
                .andExpect(jsonPath("$.terminada").value(true))
                .andExpect(jsonPath("$.fechaTermino").value("2026-12-02T18:30:00"));
    }

    @Test
    void completarEnInscripcionInexistenteDevuelve404() throws Exception {
        when(service.completarLeccion(9L, 101L, null))
                .thenThrow(new RecursoNoEncontradoException("Inscripción con id 9 no encontrada"));

        mockMvc.perform(put("/api/inscripciones/9/lecciones/101"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("Inscripción con id 9 no encontrada"));
    }

    @Test
    void enviarQuizAprobadoDevuelve200ConResultado() throws Exception {
        LocalDateTime termino = LocalDateTime.of(2026, 12, 2, 19, 0);
        CertificadoResponse certificado = new CertificadoResponse("MM-ABCD-EFGH", 3L, "Valentina Soto", 1L,
                "Bombonería de Autor", "Chef Matteo Rossi", 3, termino);
        when(service.enviarQuiz(5L, List.of(0, 1, 2, 3, 0), "Valentina Soto")).thenReturn(new ResultadoQuizResponse(
                5, 5, 100, true, List.of(true, true, true, true, true), respuesta(List.of(101L, 102L, 103L), termino),
                certificado));

        mockMvc.perform(post("/api/inscripciones/5/quiz").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"respuestas\":[0,1,2,3,0],\"usuarioNombre\":\"Valentina Soto\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aprobado").value(true))
                .andExpect(jsonPath("$.porcentaje").value(100))
                .andExpect(jsonPath("$.detalle.length()").value(5))
                .andExpect(jsonPath("$.inscripcion.terminada").value(true))
                .andExpect(jsonPath("$.inscripcion.quizAprobado").value(true))
                .andExpect(jsonPath("$.certificado.codigo").value("MM-ABCD-EFGH"))
                .andExpect(jsonPath("$.certificado.usuarioNombre").value("Valentina Soto"));
    }

    @Test
    void enviarQuizSinNombreLoPasaComoNull() throws Exception {
        when(service.enviarQuiz(5L, List.of(0, 1, 2, 3, 0), null)).thenReturn(new ResultadoQuizResponse(
                2, 5, 40, false, List.of(true, true, false, false, false), respuesta(List.of(101L, 102L, 103L), null), null));

        mockMvc.perform(post("/api/inscripciones/5/quiz").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"respuestas\":[0,1,2,3,0]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aprobado").value(false))
                .andExpect(jsonPath("$.certificado").isEmpty());
    }

    @Test
    void enviarQuizConNombreMuyLargoDevuelve400() throws Exception {
        String nombre = "A".repeat(101);
        mockMvc.perform(post("/api/inscripciones/5/quiz").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"respuestas\":[0,1,2,3,0],\"usuarioNombre\":\"" + nombre + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.usuarioNombre").value("El nombre no puede superar los 100 caracteres"));
        verify(service, never()).enviarQuiz(anyLong(), any(), any());
    }

    @Test
    void enviarQuizSinRespuestasDevuelve400() throws Exception {
        mockMvc.perform(post("/api/inscripciones/5/quiz").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.respuestas").value("Debes enviar las respuestas del quiz"));
        verify(service, never()).enviarQuiz(anyLong(), any(), any());
    }

    @Test
    void enviarQuizConLeccionesPendientesDevuelve409() throws Exception {
        when(service.enviarQuiz(5L, List.of(0, 1, 2, 3, 0), null))
                .thenThrow(new ConflictoException("Completa todas las lecciones antes de rendir el quiz"));

        mockMvc.perform(post("/api/inscripciones/5/quiz").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"respuestas\":[0,1,2,3,0]}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("Completa todas las lecciones antes de rendir el quiz"));
    }

    @Test
    void enviarQuizIncompletoDevuelve400() throws Exception {
        when(service.enviarQuiz(5L, List.of(0, 1), null))
                .thenThrow(new ValidacionException("Debes responder las 5 preguntas del quiz"));

        mockMvc.perform(post("/api/inscripciones/5/quiz").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"respuestas\":[0,1]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Debes responder las 5 preguntas del quiz"));
    }

    @Test
    void enviarQuizEnInscripcionInexistenteDevuelve404() throws Exception {
        when(service.enviarQuiz(9L, List.of(0), null)).thenThrow(new RecursoNoEncontradoException("Inscripción con id 9 no encontrada"));

        mockMvc.perform(post("/api/inscripciones/9/quiz").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"respuestas\":[0]}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void completarConIdNoNumericoDevuelve400() throws Exception {
        mockMvc.perform(put("/api/inscripciones/5/lecciones/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void completarLeccionPasaElNombreParaElCertificado() throws Exception {
        LocalDateTime termino = LocalDateTime.of(2026, 12, 2, 18, 30);
        when(service.completarLeccion(5L, 103L, "Valentina Soto")).thenReturn(respuesta(List.of(101L, 102L, 103L), termino));

        mockMvc.perform(put("/api/inscripciones/5/lecciones/103").param("usuarioNombre", "Valentina Soto"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.terminada").value(true));
    }

    @Test
    void completarLeccionConNombreMuyLargoDevuelve400() throws Exception {
        mockMvc.perform(put("/api/inscripciones/5/lecciones/103").param("usuarioNombre", "x".repeat(101)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El nombre no puede superar los 100 caracteres"));
        verify(service, never()).completarLeccion(any(), any(), any());
    }
}
