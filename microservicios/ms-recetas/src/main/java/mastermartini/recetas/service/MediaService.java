package mastermartini.recetas.service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import mastermartini.recetas.dto.MediaResponse;
import mastermartini.recetas.exception.ArchivoInvalidoException;
import mastermartini.recetas.exception.ArchivoMuyGrandeException;
import mastermartini.recetas.exception.RecursoNoEncontradoException;
import mastermartini.recetas.exception.TipoArchivoNoPermitidoException;
import mastermartini.recetas.model.TipoMedia;

/**
 * Guarda y entrega fotos y videos (M20). Los archivos quedan en {@code app.media.dir} con un nombre
 * UUID (nunca el nombre original) y se sirven en {@code /media/<uuid>.<ext>}.
 */
@Service
public class MediaService {

    static final long MAX_IMAGEN = 10L * 1024 * 1024;
    static final long MAX_VIDEO = 100L * 1024 * 1024;
    static final String PREFIJO_URL = "/media/";

    /** Formato aceptado: extensión con que se guarda, tipo y tamaño máximo. */
    private record Formato(String extension, String contentType, TipoMedia tipo, long maximo) {
    }

    private static final Map<String, Formato> FORMATOS_POR_CONTENT_TYPE = Map.of(
            "image/jpeg", new Formato("jpg", "image/jpeg", TipoMedia.IMAGEN, MAX_IMAGEN),
            "image/png", new Formato("png", "image/png", TipoMedia.IMAGEN, MAX_IMAGEN),
            "image/webp", new Formato("webp", "image/webp", TipoMedia.IMAGEN, MAX_IMAGEN),
            "video/mp4", new Formato("mp4", "video/mp4", TipoMedia.VIDEO, MAX_VIDEO));

    private static final Map<String, Formato> FORMATOS_POR_EXTENSION = Map.of(
            "jpg", FORMATOS_POR_CONTENT_TYPE.get("image/jpeg"),
            "png", FORMATOS_POR_CONTENT_TYPE.get("image/png"),
            "webp", FORMATOS_POR_CONTENT_TYPE.get("image/webp"),
            "mp4", FORMATOS_POR_CONTENT_TYPE.get("video/mp4"));

    /** Solo letras, números y guiones, más una extensión conocida: sin "..", "/" ni "\". */
    private static final Pattern NOMBRE_VALIDO = Pattern.compile("[A-Za-z0-9-]+\\.(jpg|png|webp|mp4)");

    /** Archivo listo para entregar: el recurso y su Content-Type. */
    public record ArchivoMedia(Resource recurso, String contentType) {
    }

    private final Path carpeta;

    public MediaService(@Value("${app.media.dir:./uploads}") String carpeta) {
        this.carpeta = Paths.get(carpeta).toAbsolutePath().normalize();
    }

    public MediaResponse guardar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ArchivoInvalidoException("El archivo está vacío");
        }
        Formato formato = FORMATOS_POR_CONTENT_TYPE.get(contentTypeBase(archivo.getContentType()));
        if (formato == null) {
            throw new TipoArchivoNoPermitidoException(
                    "Tipo de archivo no permitido: use JPEG, PNG o WebP (imágenes) o MP4 (videos)");
        }
        if (archivo.getSize() > formato.maximo()) {
            throw new ArchivoMuyGrandeException(formato.tipo() == TipoMedia.IMAGEN
                    ? "La imagen supera el máximo de 10 MB"
                    : "El video supera el máximo de 100 MB");
        }
        String nombre = UUID.randomUUID() + "." + formato.extension();
        try {
            Files.createDirectories(carpeta);
            archivo.transferTo(carpeta.resolve(nombre));
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar el archivo", e);
        }
        return new MediaResponse(PREFIJO_URL + nombre, formato.tipo());
    }

    public ArchivoMedia cargar(String nombre) {
        if (nombre == null || !NOMBRE_VALIDO.matcher(nombre).matches()) {
            throw new ArchivoInvalidoException("Nombre de archivo inválido");
        }
        Path ruta = carpeta.resolve(nombre).normalize();
        if (!ruta.startsWith(carpeta)) {
            throw new ArchivoInvalidoException("Nombre de archivo inválido");
        }
        if (!Files.isRegularFile(ruta)) {
            throw new RecursoNoEncontradoException("Archivo no encontrado: " + nombre);
        }
        String extension = nombre.substring(nombre.lastIndexOf('.') + 1);
        return new ArchivoMedia(new FileSystemResource(ruta), FORMATOS_POR_EXTENSION.get(extension).contentType());
    }

    /** "image/jpeg; charset=x" → "image/jpeg". */
    private static String contentTypeBase(String contentType) {
        if (contentType == null) {
            return "";
        }
        int puntoYComa = contentType.indexOf(';');
        String base = puntoYComa >= 0 ? contentType.substring(0, puntoYComa) : contentType;
        return base.trim().toLowerCase(Locale.ROOT);
    }
}
