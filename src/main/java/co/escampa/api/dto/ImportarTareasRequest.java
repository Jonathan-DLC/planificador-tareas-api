package co.escampa.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Tareas que el usuario tenía en el navegador (localStorage) y quiere pasar a su cuenta.
 */
@Schema(description = "Tareas para subir a la cuenta de una vez")
public record ImportarTareasRequest(

        @NotEmpty(message = "Envía al menos una tarea")
        @Size(max = 200, message = "Se pueden importar hasta 200 tareas a la vez")
        List<@Valid TaskRequest> tareas
) {
}
