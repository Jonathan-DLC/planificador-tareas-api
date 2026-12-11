package co.escampa.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Map;

/**
 * Cuerpo de todas las respuestas de error, para que el frontend las lea siempre igual.
 * campos relaciona cada campo inválido con su mensaje; va vacío si el error no es de un campo.
 */
@Schema(description = "Respuesta de error")
public record ErrorResponse(
        @Schema(example = "404") int status,
        @Schema(example = "No existe la tarea con id 99") String mensaje,
        Map<String, String> campos
) {

    public static ErrorResponse sinCampos(int status, String mensaje) {
        return new ErrorResponse(status, mensaje, Map.of());
    }
}
