package co.escampa.api.dto;

import co.escampa.api.model.Usuario;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Datos públicos de una cuenta: nunca incluye la contraseña.
 */
@Schema(description = "Una cuenta de Escampa")
public record UsuarioResponse(
        Long id,
        String nombre,
        String email
) {

    public static UsuarioResponse desde(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNombre(), usuario.getEmail());
    }
}
