package co.escampa.api.exception;

/**
 * Se lanza cuando se pide algo que no existe. ManejadorDeErrores la responde con 404.
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
