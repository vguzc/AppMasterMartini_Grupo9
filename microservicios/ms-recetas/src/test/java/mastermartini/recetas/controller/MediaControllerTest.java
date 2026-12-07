package mastermartini.recetas.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

import mastermartini.recetas.service.MediaService;

/** Subida y descarga de archivos con el servicio real sobre una carpeta temporal (M20). */
@WebMvcTest(MediaController.class)
@Import(MediaService.class)
class MediaControllerTest {

    @TempDir
    static Path carpeta;

    @DynamicPropertySource
    static void carpetaDeMedia(DynamicPropertyRegistry registro) {
        registro.add("app.media.dir", () -> carpeta.toString());
    }

    @Autowired
    private MockMvc mockMvc;

    private static final String CABECERA = "X-Usuario-Id";
    private static final byte[] VIDEO = "0123456789ABCDEFGHIJ".getBytes();

    private String subir(MockMultipartFile archivo) throws Exception {
        String json = mockMvc.perform(multipart("/api/media").file(archivo).header(CABECERA, 3))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(json, "$.url");
    }

    @Test
    void subirImagenDevuelve201YQuedaEnDisco() throws Exception {
        MockMultipartFile foto = new MockMultipartFile("archivo", "foto.png", "image/png", new byte[] { 1, 2, 3 });

        mockMvc.perform(multipart("/api/media").file(foto).header(CABECERA, 3))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("IMAGEN"))
                .andExpect(jsonPath("$.url").value(org.hamcrest.Matchers.matchesPattern("/media/[0-9a-f-]{36}\\.png")));
    }

    @Test
    void subirVideoDevuelve201YQuedaEnDisco() throws Exception {
        String url = subir(new MockMultipartFile("archivo", "clip.mp4", "video/mp4", VIDEO));

        assertThat(url).endsWith(".mp4");
        assertThat(Files.readAllBytes(carpeta.resolve(url.substring("/media/".length())))).isEqualTo(VIDEO);
    }

    @Test
    void subirTipoNoPermitidoDevuelve415() throws Exception {
        MockMultipartFile texto = new MockMultipartFile("archivo", "notas.txt", "text/plain", "hola".getBytes());

        mockMvc.perform(multipart("/api/media").file(texto).header(CABECERA, 3))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415))
                .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    void subirSinCabeceraDevuelve401() throws Exception {
        MockMultipartFile foto = new MockMultipartFile("archivo", "foto.png", "image/png", new byte[] { 1 });

        mockMvc.perform(multipart("/api/media").file(foto))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Falta la cabecera X-Usuario-Id"));
    }

    @Test
    void subirImagenMuyGrandeDevuelve413() throws Exception {
        MockMultipartFile foto = new MockMultipartFile("archivo", "foto.png", "image/png",
                new byte[10 * 1024 * 1024 + 1]);

        mockMvc.perform(multipart("/api/media").file(foto).header(CABECERA, 3))
                .andExpect(status().is(413))
                .andExpect(jsonPath("$.mensaje").value("La imagen supera el máximo de 10 MB"));
    }

    @Test
    void subirSinArchivoDevuelve400() throws Exception {
        mockMvc.perform(multipart("/api/media").header(CABECERA, 3))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/media").header(CABECERA, 3))
                .andExpect(status().isBadRequest());
    }

    @Test
    void descargarDevuelve200ConSuContentType() throws Exception {
        String url = subir(new MockMultipartFile("archivo", "clip.mp4", "video/mp4", VIDEO));

        mockMvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(content().contentType("video/mp4"))
                .andExpect(content().bytes(VIDEO));
    }

    @Test
    void descargarConRangeDevuelve206ConElTrozoPedido() throws Exception {
        String url = subir(new MockMultipartFile("archivo", "clip.mp4", "video/mp4", VIDEO));

        mockMvc.perform(get(url).header(HttpHeaders.RANGE, "bytes=5-9"))
                .andExpect(status().isPartialContent())
                .andExpect(header().string(HttpHeaders.CONTENT_RANGE, "bytes 5-9/20"))
                .andExpect(content().contentType("video/mp4"))
                .andExpect(content().bytes("56789".getBytes()));
    }

    @Test
    void descargarInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get("/media/00000000-0000-0000-0000-000000000000.mp4"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void descargarConPuntosNoSaleDeLaCarpeta() throws Exception {
        // "..%2Fapplication.properties": la "/" no calza con /media/{archivo}, Spring responde 404
        mockMvc.perform(get("/media/{archivo}", "../application.properties"))
                .andExpect(status().isNotFound());
        // un nombre con ".." que sí llega al controlador: 400
        mockMvc.perform(get("/media/..secreto.mp4"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/media/..").header(CABECERA, 3))
                .andExpect(status().is4xxClientError());
    }
}
