package mastermartini.recetas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import mastermartini.recetas.dto.MediaResponse;
import mastermartini.recetas.exception.ArchivoInvalidoException;
import mastermartini.recetas.exception.ArchivoMuyGrandeException;
import mastermartini.recetas.exception.RecursoNoEncontradoException;
import mastermartini.recetas.exception.TipoArchivoNoPermitidoException;
import mastermartini.recetas.model.TipoMedia;

class MediaServiceTest {

    @TempDir
    Path carpeta;

    private MediaService service;

    @BeforeEach
    void preparar() {
        // subcarpeta que aún no existe: el servicio la crea al guardar
        service = new MediaService(carpeta.resolve("uploads").toString());
    }

    private static MockMultipartFile archivo(String nombre, String tipo, byte[] contenido) {
        return new MockMultipartFile("archivo", nombre, tipo, contenido);
    }

    @Test
    void guardaImagenConNombreUuidYNoElOriginal() throws Exception {
        MediaResponse respuesta = service.guardar(archivo("../../foto secreta.png", "image/png", new byte[] { 1, 2, 3 }));

        assertThat(respuesta.getTipo()).isEqualTo(TipoMedia.IMAGEN);
        assertThat(respuesta.getUrl()).matches("/media/[0-9a-f-]{36}\\.png");
        Path guardado = carpeta.resolve("uploads").resolve(respuesta.getUrl().substring("/media/".length()));
        assertThat(Files.readAllBytes(guardado)).containsExactly(1, 2, 3);
    }

    @Test
    void guardaVideoMp4() {
        MediaResponse respuesta = service.guardar(archivo("clip.mp4", "video/mp4", new byte[] { 9 }));

        assertThat(respuesta.getTipo()).isEqualTo(TipoMedia.VIDEO);
        assertThat(respuesta.getUrl()).endsWith(".mp4");
    }

    @Test
    void aceptaJpegYWebpYContentTypeConParametros() {
        assertThat(service.guardar(archivo("a.jpg", "IMAGE/JPEG", new byte[] { 1 })).getUrl()).endsWith(".jpg");
        assertThat(service.guardar(archivo("a.webp", "image/webp; q=1", new byte[] { 1 })).getUrl()).endsWith(".webp");
    }

    @Test
    void rechazaTipoNoPermitido() {
        assertThatThrownBy(() -> service.guardar(archivo("virus.exe", "application/octet-stream", new byte[] { 1 })))
                .isInstanceOf(TipoArchivoNoPermitidoException.class);
        assertThatThrownBy(() -> service.guardar(archivo("sin-tipo", null, new byte[] { 1 })))
                .isInstanceOf(TipoArchivoNoPermitidoException.class);
    }

    @Test
    void rechazaArchivoVacio() {
        assertThatThrownBy(() -> service.guardar(archivo("a.png", "image/png", new byte[0])))
                .isInstanceOf(ArchivoInvalidoException.class);
    }

    @Test
    void rechazaImagenDeMasDe10Mb() {
        byte[] grande = new byte[(int) MediaService.MAX_IMAGEN + 1];

        assertThatThrownBy(() -> service.guardar(archivo("a.png", "image/png", grande)))
                .isInstanceOf(ArchivoMuyGrandeException.class)
                .hasMessageContaining("10 MB");
        assertThat(carpeta.resolve("uploads")).doesNotExist();
    }

    @Test
    void videoDe10MbSiSeAcepta() {
        byte[] grande = new byte[(int) MediaService.MAX_IMAGEN + 1];

        assertThat(service.guardar(archivo("a.mp4", "video/mp4", grande)).getTipo()).isEqualTo(TipoMedia.VIDEO);
    }

    @Test
    void cargaArchivoGuardadoConSuContentType() throws Exception {
        String url = service.guardar(archivo("a.webp", "image/webp", new byte[] { 7, 8 })).getUrl();

        MediaService.ArchivoMedia media = service.cargar(url.substring("/media/".length()));

        assertThat(media.contentType()).isEqualTo("image/webp");
        assertThat(media.recurso().getContentAsByteArray()).containsExactly(7, 8);
    }

    @Test
    void cargarInexistenteLanzaNoEncontrado() {
        assertThatThrownBy(() -> service.cargar("00000000-0000-0000-0000-000000000000.mp4"))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void cargarRechazaNombresPeligrosos() throws Exception {
        Files.writeString(carpeta.resolve("secreto.txt"), "no");
        for (String nombre : new String[] { "../secreto.txt", "..", "a/b.png", "a\\b.png", "..png", "secreto.txt", "" }) {
            assertThatThrownBy(() -> service.cargar(nombre))
                    .as(nombre)
                    .isInstanceOf(ArchivoInvalidoException.class);
        }
    }
}
