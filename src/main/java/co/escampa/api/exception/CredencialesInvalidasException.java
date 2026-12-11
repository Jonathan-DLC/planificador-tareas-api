package co.escampa.api.exception;

/**
 * Correo o contraseña incorrectos. ManejadorDeErrores la responde con 401.
 * El mensaje no dice cuál de los dos falló, para no revelar qué correos tienen cuenta.
 */
public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException() {
        super("Correo o contraseña incorrectos");
    }
}
