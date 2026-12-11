package co.escampa.api.exception;

import co.escampa.api.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Map;
import java.util.TreeMap;

/**
 * Convierte las excepciones en respuestas con el mismo cuerpo (ErrorResponse).
 */
@RestControllerAdvice
public class ManejadorDeErrores {

    // @Valid falló: se devuelve un mensaje por cada campo, ordenados por nombre
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> datosInvalidos(MethodArgumentNotValidException ex) {
        Map<String, String> campos = new TreeMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> campos.putIfAbsent(error.getField(), error.getDefaultMessage()));

        return responder(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Revisa los datos enviados", campos));
    }

    // JSON mal formado, una fecha que no es AAAA-MM-DD o un valor que no existe en un enum
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> cuerpoIlegible(HttpMessageNotReadableException ex) {
        return responder(ErrorResponse.sinCampos(HttpStatus.BAD_REQUEST.value(),
                "El cuerpo de la petición no tiene el formato esperado"));
    }

    // Por ejemplo /api/tasks/abc, cuando el id debe ser un número
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> parametroInvalido(MethodArgumentTypeMismatchException ex) {
        return responder(ErrorResponse.sinCampos(HttpStatus.BAD_REQUEST.value(),
                "El valor '" + ex.getValue() + "' no es válido para " + ex.getName()));
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> noEncontrado(RecursoNoEncontradoException ex) {
        return responder(ErrorResponse.sinCampos(HttpStatus.NOT_FOUND.value(), ex.getMessage()));
    }

    @ExceptionHandler(ReglaDeNegocioException.class)
    public ResponseEntity<ErrorResponse> reglaDeNegocio(ReglaDeNegocioException ex) {
        Map<String, String> campos = ex.getCampo() == null ? Map.of() : Map.of(ex.getCampo(), ex.getMessage());
        return responder(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), ex.getMessage(), campos));
    }

    @ExceptionHandler(CredencialesInvalidasException.class)
    public ResponseEntity<ErrorResponse> credencialesInvalidas(CredencialesInvalidasException ex) {
        return responder(ErrorResponse.sinCampos(HttpStatus.UNAUTHORIZED.value(), ex.getMessage()));
    }

    // Llega desde Spring Security (SecurityConfig): falta el token, está mal firmado o ya venció
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> sinAutenticar(AuthenticationException ex) {
        return responder(ErrorResponse.sinCampos(HttpStatus.UNAUTHORIZED.value(),
                "Inicia sesión para continuar: falta el token o ya venció"));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> accesoDenegado(AccessDeniedException ex) {
        return responder(ErrorResponse.sinCampos(HttpStatus.FORBIDDEN.value(),
                "No tienes permiso para hacer esto"));
    }

    private ResponseEntity<ErrorResponse> responder(ErrorResponse error) {
        return ResponseEntity.status(error.status()).body(error);
    }
}
