package mastermartini.recetas.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.argThat;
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

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import mastermartini.recetas.dto.RecetaRequest;
import mastermartini.recetas.dto.RecetaResponse;
import mastermartini.recetas.exception.AccesoDenegadoException;
import mastermartini.recetas.exception.RecursoNoEncontradoException;
import mastermartini.recetas.exception.ServicioNoDisponibleException;
import mastermartini.recetas.service.RecetaService;

@WebMvcTest(RecetaController.class)
class RecetaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RecetaService service;

    private static final String CABECERA = "X-Usuario-Id";

    /** Trae autorNombre, autorId y oficial a propósito: el servidor los ignora. */
    private static final String JSON_VALIDO = """
            {"titulo":"Gelato de pistacho","descripcion":"Cremoso","categoria":"Gelato",
             "porciones":10,"tiempoMinutos":60,"dificultad":"Media",
             "ingredientes":"Leche\\nPistacho","pasos":"Mezclar\\nMantecar",
             "productos":["orasi-barista"],"imagen":"/media/1b2c3d.jpg","video":"video_don_saco_roto_1",
             "autorNombre":"Otro","autorId":99,"oficial":true,"recetaDelDia":true}
            """;

    private RecetaResponse respuestaEjemplo() {
        LocalDateTime fecha = LocalDateTime.of(2026, 11, 30, 12, 0);
        return new RecetaResponse(1L, "Gelato de pistacho", "Cremoso", "Gelato", 10, 60, "Media",
                "Leche\nPistacho", "Mezclar\nMantecar", List.of("orasi-barista"), "/media/1b2c3d.jpg",
                "video_don_saco_roto_1", "Ana", 1L, true, false, fecha, fecha);
    }

    @Test
    void listarDevuelve200() throws Exception {
        when(service.listar(null)).thenReturn(List.of(respuestaEjemplo()));

        mockMvc.perform(get("/api/recetas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Gelato de pistacho"))
                .andExpect(jsonPath("$[0].tiempoMinutos").value(60))
                .andExpect(jsonPath("$[0].fechaCreacion").value("2026-11-30T12:00:00"))
                .andExpect(jsonPath("$[0].oficial").value(true))
                .andExpect(jsonPath("$[0].autorId").value(1));
    }

    @Test
    void listarPorCategoria() throws Exception {
        when(service.listar("Gelato")).thenReturn(List.of(respuestaEjemplo()));

        mockMvc.perform(get("/api/recetas").param("categoria", "Gelato"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].categoria").value("Gelato"));
    }

    @Test
    void obtenerInexistenteDevuelve404() throws Exception {
        when(service.obtener(9L)).thenThrow(new RecursoNoEncontradoException("Receta con id 9 no encontrada"));

        mockMvc.perform(get("/api/recetas/9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensaje").value("Receta con id 9 no encontrada"));
    }

    @Test
    void crearDevuelve201ConElUsuarioDeLaCabecera() throws Exception {
        when(service.crear(any(RecetaRequest.class), eq(1L))).thenReturn(respuestaEjemplo());

        mockMvc.perform(post("/api/recetas").header(CABECERA, "1")
                        .contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.productos[0]").value("orasi-barista"))
                .andExpect(jsonPath("$.imagen").value("/media/1b2c3d.jpg"))
                .andExpect(jsonPath("$.video").value("video_don_saco_roto_1"))
                .andExpect(jsonPath("$.recetaDelDia").value(false))
                .andExpect(jsonPath("$.oficial").value(true))
                .andExpect(jsonPath("$.autorId").value(1));

        verify(service).crear(argThat(req -> req.getTitulo().equals("Gelato de pistacho")
                && req.getProductos().equals(List.of("orasi-barista"))
                && req.getImagen().equals("/media/1b2c3d.jpg")
                && req.getVideo().equals("video_don_saco_roto_1")), eq(1L));
    }

    @Test
    void crearSinCabeceraDevuelve401() throws Exception {
        mockMvc.perform(post("/api/recetas").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.mensaje").value("Falta la cabecera X-Usuario-Id"));

        verifyNoInteractions(service);
    }

    @Test
    void crearConUsuarioInexistenteDevuelve403() throws Exception {
        when(service.crear(any(RecetaRequest.class), eq(99L)))
                .thenThrow(new AccesoDenegadoException("El usuario 99 no existe"));

        mockMvc.perform(post("/api/recetas").header(CABECERA, "99")
                        .contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.mensaje").value("El usuario 99 no existe"));
    }

    @Test
    void crearConMsUsuariosCaidoDevuelve503() throws Exception {
        when(service.crear(any(RecetaRequest.class), eq(1L)))
                .thenThrow(new ServicioNoDisponibleException("No se pudo verificar el usuario: ms-usuarios no está disponible. Intenta más tarde.", null));

        mockMvc.perform(post("/api/recetas").header(CABECERA, "1")
                        .contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.mensaje").value(
                        "No se pudo verificar el usuario: ms-usuarios no está disponible. Intenta más tarde."));
    }

    @Test
    void cabeceraNoNumericaDevuelve400() throws Exception {
        mockMvc.perform(delete("/api/recetas/1").header(CABECERA, "abc"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void crearInvalidoDevuelve400ConErrores() throws Exception {
        String invalido = """
                {"titulo":"ab","categoria":"","porciones":0,"tiempoMinutos":0,"ingredientes":"","pasos":""}
                """;

        mockMvc.perform(post("/api/recetas").header(CABECERA, "1")
                        .contentType(MediaType.APPLICATION_JSON).content(invalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errores.titulo").exists())
                .andExpect(jsonPath("$.errores.categoria").exists())
                .andExpect(jsonPath("$.errores.porciones").exists())
                .andExpect(jsonPath("$.errores.tiempoMinutos").exists())
                .andExpect(jsonPath("$.errores.ingredientes").exists())
                .andExpect(jsonPath("$.errores.pasos").exists());

        verify(service, never()).crear(any(), anyLong());
    }

    /** Receta válida con una imagen, un video y productos dados (texto JSON ya entre comillas o null). */
    private String jsonConMedia(String imagen, String video, String productos) {
        return """
                {"titulo":"Gelato de pistacho","categoria":"Gelato","ingredientes":"Leche","pasos":"Mezclar",
                 "imagen":%s,"video":%s,"productos":%s}
                """.formatted(imagen, video, productos);
    }

    @Test
    void imagenYVideoAceptanRecursoUrlDeMediaONulo() throws Exception {
        when(service.crear(any(RecetaRequest.class), eq(1L))).thenReturn(respuestaEjemplo());

        for (String json : List.of(
                jsonConMedia("\"receta_cioccolato\"", "\"video_don_saco_roto_1\"", "[\"ariba-choc\",\"decor-up\"]"),
                jsonConMedia("\"/media/0f3a-9b2c.png\"", "\"/media/0f3a-9b2c.mp4\"", "[]"),
                jsonConMedia("\"/media/abc.webp\"", "null", "null"),
                jsonConMedia("null", "null", "null"))) {
            mockMvc.perform(post("/api/recetas").header(CABECERA, "1")
                            .contentType(MediaType.APPLICATION_JSON).content(json))
                    .andExpect(status().isCreated());
        }
    }

    @Test
    void imagenInvalidaDevuelve400() throws Exception {
        for (String imagen : List.of("\"https://otro.sitio/foto.jpg\"", "\"/media/foto.mp4\"",
                "\"/media/../secreto.jpg\"", "\"Receta Cioccolato\"", "\"\"", "\"/uploads/foto.jpg\"")) {
            mockMvc.perform(post("/api/recetas").header(CABECERA, "1")
                            .contentType(MediaType.APPLICATION_JSON).content(jsonConMedia(imagen, "null", "null")))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errores.imagen").exists());
        }
        verify(service, never()).crear(any(), anyLong());
    }

    @Test
    void videoInvalidoDevuelve400() throws Exception {
        for (String video : List.of("\"/media/clip.jpg\"", "\"http://10.0.2.2:8082/media/clip.mp4\"",
                "\"video-don-saco\"", "\"/media/clip.mov\"")) {
            mockMvc.perform(post("/api/recetas").header(CABECERA, "1")
                            .contentType(MediaType.APPLICATION_JSON).content(jsonConMedia("null", video, "null")))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errores.video").exists());
        }
        verify(service, never()).crear(any(), anyLong());
    }

    @Test
    void productoInvalidoDevuelve400() throws Exception {
        mockMvc.perform(post("/api/recetas").header(CABECERA, "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonConMedia("null", "null", "[\"Ariba Chocolate\"]")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores['productos[0]']").exists());

        mockMvc.perform(put("/api/recetas/1").header(CABECERA, "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonConMedia("null", "null",
                                "[\"a\",\"b\",\"c\",\"d\",\"e\",\"f\",\"g\",\"h\",\"i\"]")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.productos").exists());

        verify(service, never()).crear(any(), anyLong());
        verify(service, never()).actualizar(anyLong(), any(), anyLong());
    }

    @Test
    void actualizarPropiaDevuelve200() throws Exception {
        when(service.actualizar(eq(1L), any(RecetaRequest.class), eq(1L))).thenReturn(respuestaEjemplo());

        mockMvc.perform(put("/api/recetas/1").header(CABECERA, "1")
                        .contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Gelato de pistacho"));
    }

    @Test
    void actualizarAjenaDevuelve403() throws Exception {
        when(service.actualizar(eq(1L), any(RecetaRequest.class), eq(3L)))
                .thenThrow(new AccesoDenegadoException("Solo el autor o un administrador puede editar esta receta"));

        mockMvc.perform(put("/api/recetas/1").header(CABECERA, "3")
                        .contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.mensaje").value("Solo el autor o un administrador puede editar esta receta"));
    }

    @Test
    void actualizarSinCabeceraDevuelve401() throws Exception {
        mockMvc.perform(put("/api/recetas/1").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(service);
    }

    @Test
    void actualizarInexistenteDevuelve404() throws Exception {
        when(service.actualizar(eq(9L), any(RecetaRequest.class), eq(1L)))
                .thenThrow(new RecursoNoEncontradoException("Receta con id 9 no encontrada"));

        mockMvc.perform(put("/api/recetas/9").header(CABECERA, "1")
                        .contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isNotFound());
    }

    @Test
    void eliminarPropiaDevuelve204() throws Exception {
        mockMvc.perform(delete("/api/recetas/1").header(CABECERA, "1"))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L, 1L);
    }

    @Test
    void eliminarAjenaComoAdminDevuelve204() throws Exception {
        mockMvc.perform(delete("/api/recetas/1").header(CABECERA, "4"))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L, 4L);
    }

    @Test
    void eliminarAjenaSinSerAdminDevuelve403() throws Exception {
        doThrow(new AccesoDenegadoException("Solo el autor o un administrador puede eliminar esta receta"))
                .when(service).eliminar(1L, 3L);

        mockMvc.perform(delete("/api/recetas/1").header(CABECERA, "3"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.mensaje").value("Solo el autor o un administrador puede eliminar esta receta"));
    }

    @Test
    void eliminarSinCabeceraDevuelve401() throws Exception {
        mockMvc.perform(delete("/api/recetas/1"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Falta la cabecera X-Usuario-Id"));

        verifyNoInteractions(service);
    }

    @Test
    void eliminarConMsUsuariosCaidoDevuelve503() throws Exception {
        doThrow(new ServicioNoDisponibleException("ms-usuarios no disponible", null)).when(service).eliminar(1L, 4L);

        mockMvc.perform(delete("/api/recetas/1").header(CABECERA, "4"))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void eliminarInexistenteDevuelve404() throws Exception {
        doThrow(new RecursoNoEncontradoException("Receta con id 9 no encontrada")).when(service).eliminar(9L, 4L);

        mockMvc.perform(delete("/api/recetas/9").header(CABECERA, "4"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("Receta con id 9 no encontrada"));
    }

    @Test
    void jsonMalFormadoDevuelve400() throws Exception {
        mockMvc.perform(post("/api/recetas").header(CABECERA, "1")
                        .contentType(MediaType.APPLICATION_JSON).content("{malo"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
