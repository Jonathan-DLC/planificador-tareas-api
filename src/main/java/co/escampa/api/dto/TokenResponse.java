package co.escampa.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

/**
 * Respuesta del login y del registro: el token para el encabezado
 * Authorization: Bearer y los datos de la cuenta para mostrarlos en el frontend.
 */
@Schema(description = "Token de acceso y datos de la cuenta")
public record TokenResponse(
        String token,
        Instant expiraEn,
        UsuarioResponse usuario
) {
}
