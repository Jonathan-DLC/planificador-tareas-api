package co.escampa.api.exception;

/**
 * Se lanza cuando los datos tienen el formato correcto pero rompen una regla de la aplicación,
 * como una fecha de entrega pasada. ManejadorDeErrores la responde con 400.
 * campo es opcional: si la regla es sobre un campo, el frontend puede marcarlo.
 */
public class ReglaDeNegocioException extends RuntimeException {

    private final String campo;

    public ReglaDeNegocioException(String mensaje) {
        this(null, mensaje);
    }

    public ReglaDeNegocioException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
