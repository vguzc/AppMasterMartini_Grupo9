package mastermartini.recetas.exception;

/** El archivo supera el máximo de su tipo: 413. */
public class ArchivoMuyGrandeException extends RuntimeException {

    public ArchivoMuyGrandeException(String mensaje) {
        super(mensaje);
    }
}
