package mastermartini.cursos.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import mastermartini.cursos.dto.ErrorResponse;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> manejarValidacion(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> errores.putIfAbsent(e.getField(), e.getDefaultMessage()));
        return responder(HttpStatus.BAD_REQUEST, "Error de validación", errores);
    }

    @ExceptionHandler({ HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class })
    public ResponseEntity<ErrorResponse> manejarPeticionInvalida(Exception ex) {
        return responder(HttpStatus.BAD_REQUEST, "Petición inválida: revise el JSON o los parámetros", null);
    }

    @ExceptionHandler({ MissingServletRequestPartException.class, ArchivoInvalidoException.class })
    public ResponseEntity<ErrorResponse> manejarArchivoInvalido(Exception ex) {
        String mensaje = ex instanceof ArchivoInvalidoException ? ex.getMessage() : "Falta el archivo (campo 'archivo')";
        return responder(HttpStatus.BAD_REQUEST, mensaje, null);
    }

    @ExceptionHandler(TipoArchivoNoPermitidoException.class)
    public ResponseEntity<ErrorResponse> manejarTipoNoPermitido(TipoArchivoNoPermitidoException ex) {
        return responder(HttpStatus.UNSUPPORTED_MEDIA_TYPE, ex.getMessage(), null);
    }

    @ExceptionHandler(ArchivoMuyGrandeException.class)
    public ResponseEntity<ErrorResponse> manejarArchivoMuyGrande(ArchivoMuyGrandeException ex) {
        return responder(HttpStatus.CONTENT_TOO_LARGE, ex.getMessage(), null);
    }

    /** Lo lanza Spring antes del controlador cuando se pasa de spring.servlet.multipart.max-file-size. */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> manejarSubidaMuyGrande(MaxUploadSizeExceededException ex) {
        return responder(HttpStatus.CONTENT_TOO_LARGE, "El archivo supera el máximo permitido (imágenes 10 MB, videos 100 MB)", null);
    }

    /** Petición que no es multipart en POST /api/media. */
    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<ErrorResponse> manejarMultipart(MultipartException ex) {
        return responder(HttpStatus.BAD_REQUEST, "La petición debe ser multipart/form-data con el campo 'archivo'", null);
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ErrorResponse> manejarCabeceraFaltante(MissingRequestHeaderException ex) {
        return responder(HttpStatus.UNAUTHORIZED, "Falta la cabecera " + ex.getHeaderName(), null);
    }

    @ExceptionHandler(AccesoDenegadoException.class)
    public ResponseEntity<ErrorResponse> manejarAccesoDenegado(AccesoDenegadoException ex) {
        return responder(HttpStatus.FORBIDDEN, ex.getMessage(), null);
    }

    @ExceptionHandler(ServicioNoDisponibleException.class)
    public ResponseEntity<ErrorResponse> manejarServicioNoDisponible(ServicioNoDisponibleException ex) {
        log.warn("ms-usuarios no disponible: {}", ex.getCause() != null ? ex.getCause().getMessage() : "sin respuesta");
        return responder(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), null);
    }

    @ExceptionHandler(ValidacionException.class)
    public ResponseEntity<ErrorResponse> manejarValidacionNegocio(ValidacionException ex) {
        return responder(HttpStatus.BAD_REQUEST, ex.getMessage(), null);
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> manejarNoEncontrado(RecursoNoEncontradoException ex) {
        return responder(HttpStatus.NOT_FOUND, ex.getMessage(), null);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> manejarRutaInexistente(NoResourceFoundException ex) {
        return responder(HttpStatus.NOT_FOUND, "Ruta no encontrada", null);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> manejarMetodo(HttpRequestMethodNotSupportedException ex) {
        return responder(HttpStatus.METHOD_NOT_ALLOWED, "Método HTTP no permitido", null);
    }

    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<ErrorResponse> manejarConflicto(ConflictoException ex) {
        return responder(HttpStatus.CONFLICT, ex.getMessage(), null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> manejarIntegridad(DataIntegrityViolationException ex) {
        return responder(HttpStatus.CONFLICT, "La operación choca con datos existentes", null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> manejarGeneral(Exception ex) {
        log.error("Error inesperado", ex);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor", null);
    }

    private ResponseEntity<ErrorResponse> responder(HttpStatus status, String mensaje, Map<String, String> errores) {
        return ResponseEntity.status(status).body(new ErrorResponse(status.value(), mensaje, errores));
    }
}
