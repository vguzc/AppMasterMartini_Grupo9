package mastermartini.recetas.exception;

/** El archivo no es JPEG, PNG, WebP ni MP4: 415. */
public class TipoArchivoNoPermitidoException extends RuntimeException {

    public TipoArchivoNoPermitidoException(String mensaje) {
        super(mensaje);
    }
}
