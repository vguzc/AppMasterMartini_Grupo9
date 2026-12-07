package mastermartini.recetas.exception;

/** Archivo vacío o nombre de archivo no válido (por ejemplo con ".." o "/"): 400. */
public class ArchivoInvalidoException extends RuntimeException {

    public ArchivoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
