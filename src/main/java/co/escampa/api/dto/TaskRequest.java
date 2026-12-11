package co.escampa.api.dto;

import co.escampa.api.model.Task;
import co.escampa.api.model.TaskCategory;
import co.escampa.api.model.TaskPriority;
import co.escampa.api.model.TaskStatus;
import co.escampa.api.model.Usuario;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Datos que envía el cliente para crear o editar una tarea.
 * Son las mismas reglas que valida el formulario del frontend.
 */
@Schema(description = "Datos para crear o editar una tarea")
public record TaskRequest(

        @Schema(example = "Maquetar el encabezado")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 60, message = "El nombre debe tener entre 3 y 60 caracteres")
        String name,

        @Schema(example = "Logo, fecha y botón de tema, en una sola fila")
        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 200, message = "La descripción no puede pasar de 200 caracteres")
        String description,

        @Schema(example = "2026-12-20")
        @NotNull(message = "La fecha de entrega es obligatoria")
        LocalDate dueDate,

        @NotNull(message = "El estado es obligatorio")
        TaskStatus status,

        @NotNull(message = "La prioridad es obligatoria")
        TaskPriority priority,

        @NotNull(message = "La categoría es obligatoria")
        TaskCategory category
) {

    public Task aEntidad(Usuario usuario) {
        return new Task(usuario, name.strip(), description.strip(), dueDate, status, priority, category);
    }

    public void aplicarA(Task task) {
        task.actualizar(name.strip(), description.strip(), dueDate, status, priority, category);
    }
}
