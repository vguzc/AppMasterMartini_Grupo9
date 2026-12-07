package mastermartini.recetas.controller;

import java.time.Duration;

import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import mastermartini.recetas.dto.MediaResponse;
import mastermartini.recetas.service.MediaService;

/**
 * Subida y descarga de fotos y videos (M20). Al devolver un {@link Resource}, Spring responde
 * las peticiones con cabecera {@code Range} con 206 y solo el trozo pedido (ExoPlayer las usa).
 */
@RestController
@RequiredArgsConstructor
public class MediaController {

    static final String CABECERA_USUARIO = "X-Usuario-Id";

    private final MediaService service;

    @PostMapping("/api/media")
    public ResponseEntity<MediaResponse> subir(@RequestHeader(CABECERA_USUARIO) Long usuarioId,
            @RequestParam("archivo") MultipartFile archivo) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.guardar(archivo));
    }

    @GetMapping("/media/{archivo}")
    public ResponseEntity<Resource> descargar(@PathVariable String archivo) {
        MediaService.ArchivoMedia media = service.cargar(archivo);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(media.contentType()))
                .cacheControl(CacheControl.maxAge(Duration.ofDays(30))) // el nombre es un UUID: no cambia
                .body(media.recurso());
    }
}
