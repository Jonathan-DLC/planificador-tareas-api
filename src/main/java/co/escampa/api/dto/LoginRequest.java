package co.escampa.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Datos para iniciar sesión")
public record LoginRequest(

        @Schema(example = "jonathan@ejemplo.com")
        @NotBlank(message = "El correo es obligatorio")
        String email,

        @Schema(example = "unaClaveSegura123")
        @NotBlank(message = "La contraseña es obligatoria")
        String clave
) {
}
