package mastermartini.cursos.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import mastermartini.cursos.DatosPrueba;
import mastermartini.cursos.dto.CursoRequest;
import mastermartini.cursos.dto.CursoResponse;
import mastermartini.cursos.dto.PreguntaEditorResponse;
import mastermartini.cursos.dto.PreguntasRequest;
import mastermartini.cursos.exception.AccesoDenegadoException;
import mastermartini.cursos.exception.ConflictoException;
import mastermartini.cursos.exception.RecursoNoEncontradoException;
import mastermartini.cursos.exception.ServicioNoDisponibleException;
import mastermartini.cursos.exception.ValidacionException;
import mastermartini.cursos.service.CursoService;

@WebMvcTest(CursoController.class)
class CursoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CursoService service;

    private static final String USUARIO = "X-Usuario-Id";

    private static final String JSON_VALIDO = """
            {"moduloNumero":8,"titulo":"Entremets con Decor Up","especialidades":["PASTELERIA_VITRINA"],
             "nivel":"Básico","chef":"Chef Sofía Lombardi","resumen":"Montado estable","precio":4990,
             "rating":4.5,"colorBadge":"#00695C",
             "lecciones":[{"numero":1,"titulo":"Temperatura óptima","duracionTexto":"12 mins"}]}
            """;

    private CursoResponse respuestaEjemplo() {
        return CursoResponse.desde(DatosPrueba.curso());
    }

    @Test
    void listarDevuelve200ConLecciones() throws Exception {
        when(service.listar()).thenReturn(List.of(respuestaEjemplo()));

        mockMvc.perform(get("/api/cursos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Bombonería de Autor"))
                .andExpect(jsonPath("$[0].especialidades[0]").value("CHOCOLATERIA"))
                .andExpect(jsonPath("$[0].esGratuito").value(true))
                .andExpect(jsonPath("$[0].leccionesCount").value(3))
                .andExpect(jsonPath("$[0].lecciones[0].id").value(101));
    }

    @Test
    void obtenerDevuelve200() throws Exception {
        when(service.obtener(1L)).thenReturn(respuestaEjemplo());

        mockMvc.perform(get("/api/cursos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.lecciones.length()").value(3));
    }

    @Test
    void obtenerIncluyeModulosYPreguntasSinRespuestaCorrecta() throws Exception {
        when(service.obtener(1L)).thenReturn(respuestaEjemplo());

        mockMvc.perform(get("/api/cursos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modulos[1].titulo").value("Práctica"))
                .andExpect(jsonPath("$.lecciones[2].modulo").value(2))
                .andExpect(jsonPath("$.preguntas.length()").value(5))
                .andExpect(jsonPath("$.preguntas[0].opciones.length()").value(4))
                .andExpect(jsonPath("$.preguntas[0].respuestaCorrecta").doesNotExist());
    }

    @Test
    void crearConModuloInvalidoDevuelve400() throws Exception {
        String malo = JSON_VALIDO.replace("\"lecciones\"", "\"modulos\":[{\"numero\":0,\"titulo\":\"\"}],\"lecciones\"");

        mockMvc.perform(post("/api/cursos").header(USUARIO, "2").contentType(MediaType.APPLICATION_JSON).content(malo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores['modulos[0].numero']").exists())
                .andExpect(jsonPath("$.errores['modulos[0].titulo']").exists());
    }

    @Test
    void obtenerInexistenteDevuelve404() throws Exception {
        when(service.obtener(9L)).thenThrow(new RecursoNoEncontradoException("Curso con id 9 no encontrado"));

        mockMvc.perform(get("/api/cursos/9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensaje").value("Curso con id 9 no encontrado"));
    }

    @Test
    void obtenerConIdNoNumericoDevuelve400() throws Exception {
        mockMvc.perform(get("/api/cursos/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void crearDevuelve201() throws Exception {
        when(service.crear(any(CursoRequest.class), eq(2L))).thenReturn(respuestaEjemplo());

        mockMvc.perform(post("/api/cursos").header(USUARIO, "2").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void crearInvalidoDevuelve400ConErrores() throws Exception {
        String invalido = """
                {"moduloNumero":0,"titulo":"ab","especialidades":[],"nivel":"","chef":"","resumen":"",
                 "precio":-1,"rating":7,"colorBadge":"rojo",
                 "lecciones":[{"numero":0,"titulo":""}]}
                """;

        mockMvc.perform(post("/api/cursos").header(USUARIO, "2").contentType(MediaType.APPLICATION_JSON).content(invalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errores.moduloNumero").exists())
                .andExpect(jsonPath("$.errores.titulo").exists())
                .andExpect(jsonPath("$.errores.especialidades").exists())
                .andExpect(jsonPath("$.errores.precio").exists())
                .andExpect(jsonPath("$.errores.rating").exists())
                .andExpect(jsonPath("$.errores.colorBadge").exists())
                .andExpect(jsonPath("$.errores['lecciones[0].numero']").exists())
                .andExpect(jsonPath("$.errores['lecciones[0].titulo']").exists());

        verify(service, never()).crear(any(), any());
    }

    @Test
    void crearAceptaPortadaYVideoComoRecursoOComoMedia() throws Exception {
        when(service.crear(any(CursoRequest.class), eq(2L))).thenReturn(respuestaEjemplo());
        String[][] validos = {
                { "curso_gelato_orasi", "video_don_saco_roto_1" },
                { "/media/3f2a9c1e-0b7d-4e55-9a10-2b6c8d9e0f12.jpg", "/media/3f2a9c1e-0b7d-4e55-9a10-2b6c8d9e0f12.mp4" },
                { "/media/abc.webp", "/media/abc.mp4" } };

        for (String[] par : validos) {
            String json = conMedia(par[0], par[1]);
            mockMvc.perform(post("/api/cursos").header(USUARIO, "2").contentType(MediaType.APPLICATION_JSON).content(json))
                    .andExpect(status().isCreated());
        }
        mockMvc.perform(post("/api/cursos").header(USUARIO, "2").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated());
    }

    @Test
    void crearConPortadaOVideoInvalidoDevuelve400() throws Exception {
        String[][] invalidos = {
                { "http://10.0.2.2:8083/media/abc.jpg", "http://10.0.2.2:8083/media/abc.mp4" },
                { "/media/abc.mp4", "/media/abc.jpg" },
                { "/media/../secreto.jpg", "/media/../secreto.mp4" },
                { "", "" },
                { "Curso Nuevo", "/media/abc.mov" } };

        for (String[] par : invalidos) {
            mockMvc.perform(post("/api/cursos").header(USUARIO, "2").contentType(MediaType.APPLICATION_JSON)
                            .content(conMedia(par[0], par[1])))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errores.imagen").exists())
                    .andExpect(jsonPath("$.errores['lecciones[0].video']").exists());
        }
        verify(service, never()).crear(any(), any());
    }

    @Test
    void actualizarConVideoInvalidoDevuelve400() throws Exception {
        mockMvc.perform(put("/api/cursos/1").header(USUARIO, "2").contentType(MediaType.APPLICATION_JSON)
                        .content(conMedia("/media/abc.png", "https://youtube.com/x")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores['lecciones[0].video']").exists());
        verify(service, never()).actualizar(any(), any(), any());
    }

    private static String conMedia(String imagen, String video) {
        return JSON_VALIDO
                .replace("\"precio\":4990", "\"precio\":4990,\"imagen\":\"" + imagen + "\"")
                .replace("\"duracionTexto\":\"12 mins\"", "\"duracionTexto\":\"12 mins\",\"video\":\"" + video + "\"");
    }

    @Test
    void crearSinLeccionesDevuelve400() throws Exception {
        String sinLecciones = JSON_VALIDO.replaceAll("\"lecciones\":\\[.*\\]", "\"lecciones\":[]");

        mockMvc.perform(post("/api/cursos").header(USUARIO, "2").contentType(MediaType.APPLICATION_JSON).content(sinLecciones))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.lecciones").exists());
    }

    @Test
    void crearConEspecialidadDesconocidaDevuelve400() throws Exception {
        String malo = JSON_VALIDO.replace("PASTELERIA_VITRINA", "SUSHI");

        mockMvc.perform(post("/api/cursos").header(USUARIO, "2").contentType(MediaType.APPLICATION_JSON).content(malo))
                .andExpect(status().isBadRequest());
        verify(service, never()).crear(any(), any());
    }

    @Test
    void crearConLeccionesRepetidasDevuelve400() throws Exception {
        when(service.crear(any(CursoRequest.class), eq(2L)))
                .thenThrow(new ValidacionException("Hay dos lecciones con el número 1"));

        mockMvc.perform(post("/api/cursos").header(USUARIO, "2").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Hay dos lecciones con el número 1"));
    }

    @Test
    void jsonMalFormadoDevuelve400() throws Exception {
        mockMvc.perform(post("/api/cursos").header(USUARIO, "2").contentType(MediaType.APPLICATION_JSON).content("{malo"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void actualizarDevuelve200() throws Exception {
        when(service.actualizar(eq(1L), any(CursoRequest.class), eq(2L))).thenReturn(respuestaEjemplo());

        mockMvc.perform(put("/api/cursos/1").header(USUARIO, "2").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Bombonería de Autor"));
    }

    @Test
    void actualizarInexistenteDevuelve404() throws Exception {
        when(service.actualizar(eq(9L), any(CursoRequest.class), eq(2L)))
                .thenThrow(new RecursoNoEncontradoException("Curso con id 9 no encontrado"));

        mockMvc.perform(put("/api/cursos/9").header(USUARIO, "2").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isNotFound());
    }

    @Test
    void actualizarInvalidoDevuelve400() throws Exception {
        mockMvc.perform(put("/api/cursos/1").header(USUARIO, "2").contentType(MediaType.APPLICATION_JSON).content("{\"titulo\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.titulo").exists());
        verify(service, never()).actualizar(any(), any(), any());
    }

    @Test
    void eliminarDevuelve204() throws Exception {
        mockMvc.perform(delete("/api/cursos/1").header(USUARIO, "2"))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L, 2L);
    }

    @Test
    void eliminarInexistenteDevuelve404() throws Exception {
        doThrow(new RecursoNoEncontradoException("Curso con id 9 no encontrado")).when(service).eliminar(9L, 2L);

        mockMvc.perform(delete("/api/cursos/9").header(USUARIO, "2"))
                .andExpect(status().isNotFound());
    }

    @Test
    void eliminarConInscripcionesDevuelve409() throws Exception {
        doThrow(new ConflictoException("El curso con id 1 tiene inscripciones y no se puede eliminar"))
                .when(service).eliminar(1L, 2L);

        mockMvc.perform(delete("/api/cursos/1").header(USUARIO, "2"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.mensaje").value("El curso con id 1 tiene inscripciones y no se puede eliminar"));
    }

    // ---- Permisos (M17) ----

    @Test
    void crearSinCabeceraDevuelve401() throws Exception {
        mockMvc.perform(post("/api/cursos").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.mensaje").value("Falta la cabecera X-Usuario-Id"));
        verifyNoInteractions(service);
    }

    @Test
    void actualizarSinCabeceraDevuelve401() throws Exception {
        mockMvc.perform(put("/api/cursos/1").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(service);
    }

    @Test
    void eliminarSinCabeceraDevuelve401() throws Exception {
        mockMvc.perform(delete("/api/cursos/1"))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(service);
    }

    @Test
    void cabeceraNoNumericaDevuelve400() throws Exception {
        mockMvc.perform(delete("/api/cursos/1").header(USUARIO, "abc"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void crearComoClienteDevuelve403() throws Exception {
        when(service.crear(any(CursoRequest.class), eq(3L)))
                .thenThrow(new AccesoDenegadoException("Solo un chef o un administrador puede crear cursos"));

        mockMvc.perform(post("/api/cursos").header(USUARIO, "3")
                        .contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.mensaje").value("Solo un chef o un administrador puede crear cursos"));
    }

    @Test
    void crearSinChefEsValido() throws Exception {
        when(service.crear(any(CursoRequest.class), eq(2L))).thenReturn(respuestaEjemplo());
        String sinChef = JSON_VALIDO.replace("\"chef\":\"Chef Sofía Lombardi\",", "");

        mockMvc.perform(post("/api/cursos").header(USUARIO, "2")
                        .contentType(MediaType.APPLICATION_JSON).content(sinChef))
                .andExpect(status().isCreated());
    }

    @Test
    void respuestaIncluyeAutorId() throws Exception {
        CursoResponse r = respuestaEjemplo();
        r.setAutorId(2L);
        when(service.obtener(1L)).thenReturn(r);

        mockMvc.perform(get("/api/cursos/1"))
                .andExpect(jsonPath("$.autorId").value(2));
    }

    @Test
    void editarAjenoDevuelve403() throws Exception {
        when(service.actualizar(eq(1L), any(CursoRequest.class), eq(5L)))
                .thenThrow(new AccesoDenegadoException("Solo el autor o un administrador puede editar este curso"));

        mockMvc.perform(put("/api/cursos/1").header(USUARIO, "5")
                        .contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isForbidden());
    }

    @Test
    void eliminarAjenoDevuelve403() throws Exception {
        doThrow(new AccesoDenegadoException("Solo el autor o un administrador puede eliminar este curso"))
                .when(service).eliminar(1L, 5L);

        mockMvc.perform(delete("/api/cursos/1").header(USUARIO, "5"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.mensaje").value("Solo el autor o un administrador puede eliminar este curso"));
    }

    @Test
    void eliminarComoAdminDevuelve204() throws Exception {
        mockMvc.perform(delete("/api/cursos/1").header(USUARIO, "4"))
                .andExpect(status().isNoContent());
        verify(service).eliminar(1L, 4L);
    }

    @Test
    void msUsuariosCaidoDevuelve503() throws Exception {
        when(service.crear(any(CursoRequest.class), eq(2L)))
                .thenThrow(new ServicioNoDisponibleException("No se pudo verificar el usuario: ms-usuarios no está disponible. Intenta más tarde.", null));

        mockMvc.perform(post("/api/cursos").header(USUARIO, "2")
                        .contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.mensaje").value(
                        "No se pudo verificar el usuario: ms-usuarios no está disponible. Intenta más tarde."));
    }

    // ---- Quiz (M25) ----

    private static final String PREGUNTAS_VALIDAS = """
            {"preguntas":[
              {"enunciado":"¿Temperatura de templado?","opciones":["31 °C","45 °C","20 °C","60 °C"],"respuestaCorrecta":0},
              {"enunciado":"¿Qué es Decor Up?","opciones":["Glaseado","Crema","Colorante","Harina"],"respuestaCorrecta":1},
              {"enunciado":"¿Reposo de la ganache?","opciones":["1 h","12 h","5 min","Nada"],"respuestaCorrecta":3}]}
            """;

    private List<PreguntaEditorResponse> preguntasGuardadas() {
        return List.of(
                new PreguntaEditorResponse(20L, 1, "¿Temperatura de templado?", List.of("31 °C", "45 °C", "20 °C", "60 °C"), 0),
                new PreguntaEditorResponse(21L, 2, "¿Qué es Decor Up?", List.of("Glaseado", "Crema", "Colorante", "Harina"), 1),
                new PreguntaEditorResponse(22L, 3, "¿Reposo de la ganache?", List.of("1 h", "12 h", "5 min", "Nada"), 3));
    }

    @Test
    void verPreguntasComoAutorDevuelve200ConLaCorrecta() throws Exception {
        when(service.preguntasParaEditar(1L, 2L)).thenReturn(preguntasGuardadas());

        mockMvc.perform(get("/api/cursos/1/preguntas").header(USUARIO, "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[2].respuestaCorrecta").value(3))
                .andExpect(jsonPath("$[0].opciones[0]").value("31 °C"));
    }

    @Test
    void verPreguntasSinCabeceraDevuelve401() throws Exception {
        mockMvc.perform(get("/api/cursos/1/preguntas"))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(service);
    }

    @Test
    void verPreguntasAjenasDevuelve403() throws Exception {
        when(service.preguntasParaEditar(1L, 3L))
                .thenThrow(new AccesoDenegadoException("Solo el autor o un administrador puede editar este curso"));

        mockMvc.perform(get("/api/cursos/1/preguntas").header(USUARIO, "3"))
                .andExpect(status().isForbidden());
    }

    @Test
    void guardarPreguntasDevuelve200() throws Exception {
        when(service.reemplazarPreguntas(eq(1L), any(PreguntasRequest.class), eq(2L))).thenReturn(preguntasGuardadas());

        mockMvc.perform(put("/api/cursos/1/preguntas").header(USUARIO, "2")
                        .contentType(MediaType.APPLICATION_JSON).content(PREGUNTAS_VALIDAS))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].numero").value(1))
                .andExpect(jsonPath("$[1].respuestaCorrecta").value(1));
    }

    @Test
    void guardarPreguntasNoAutorDevuelve403() throws Exception {
        when(service.reemplazarPreguntas(eq(1L), any(PreguntasRequest.class), eq(5L)))
                .thenThrow(new AccesoDenegadoException("Solo el autor o un administrador puede editar este curso"));

        mockMvc.perform(put("/api/cursos/1/preguntas").header(USUARIO, "5")
                        .contentType(MediaType.APPLICATION_JSON).content(PREGUNTAS_VALIDAS))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.mensaje").value("Solo el autor o un administrador puede editar este curso"));
    }

    @Test
    void guardarPreguntasSinCabeceraDevuelve401() throws Exception {
        mockMvc.perform(put("/api/cursos/1/preguntas")
                        .contentType(MediaType.APPLICATION_JSON).content(PREGUNTAS_VALIDAS))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(service);
    }

    @Test
    void guardarMenosDeTresPreguntasDevuelve400() throws Exception {
        String dos = """
                {"preguntas":[
                  {"enunciado":"¿Uno?","opciones":["a","b","c","d"],"respuestaCorrecta":0},
                  {"enunciado":"¿Dos?","opciones":["a","b","c","d"],"respuestaCorrecta":0}]}
                """;
        mockMvc.perform(put("/api/cursos/1/preguntas").header(USUARIO, "2")
                        .contentType(MediaType.APPLICATION_JSON).content(dos))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.preguntas").value("El quiz debe tener entre 3 y 20 preguntas"));
        verifyNoInteractions(service);
    }

    @Test
    void guardarPreguntasInvalidasDevuelve400ConCadaError() throws Exception {
        String invalidas = """
                {"preguntas":[
                  {"enunciado":"  ","opciones":["a","b","c","d"],"respuestaCorrecta":0},
                  {"enunciado":"¿Tres opciones?","opciones":["a","b","c"],"respuestaCorrecta":0},
                  {"enunciado":"¿Vacía?","opciones":["a","","c","d"],"respuestaCorrecta":0},
                  {"enunciado":"¿Sin correcta?","opciones":["a","b","c","d"]},
                  {"enunciado":"¿Fuera de rango?","opciones":["a","b","c","d"],"respuestaCorrecta":4},
                  {"enunciado":"¿Salto?","opciones":["a\\nb","b","c","d"],"respuestaCorrecta":1}]}
                """;
        mockMvc.perform(put("/api/cursos/1/preguntas").header(USUARIO, "2")
                        .contentType(MediaType.APPLICATION_JSON).content(invalidas))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores['preguntas[0].enunciado']").value("Escribe el enunciado de la pregunta"))
                .andExpect(jsonPath("$.errores['preguntas[1].opciones']").value("La pregunta debe tener 4 opciones"))
                .andExpect(jsonPath("$.errores['preguntas[2].opciones[1]']").value("Ninguna opción puede quedar vacía"))
                .andExpect(jsonPath("$.errores['preguntas[3].respuestaCorrecta']").value("Marca la respuesta correcta"))
                .andExpect(jsonPath("$.errores['preguntas[4].respuestaCorrecta']").value("La respuesta correcta debe ser una de las 4 opciones"))
                .andExpect(jsonPath("$.errores['preguntas[5].opciones[0]']").value("Una opción no puede tener saltos de línea"));
        verifyNoInteractions(service);
    }

    @Test
    void guardarPreguntasConOpcionesRepetidasDevuelve400() throws Exception {
        when(service.reemplazarPreguntas(eq(1L), any(PreguntasRequest.class), eq(2L)))
                .thenThrow(new ValidacionException("La pregunta 2 tiene opciones repetidas"));

        mockMvc.perform(put("/api/cursos/1/preguntas").header(USUARIO, "2")
                        .contentType(MediaType.APPLICATION_JSON).content(PREGUNTAS_VALIDAS))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("La pregunta 2 tiene opciones repetidas"));
    }
}
