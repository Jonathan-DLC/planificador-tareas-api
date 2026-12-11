package co.escampa.api.dto;

import co.escampa.api.model.Task;
import co.escampa.api.model.TaskCategory;
import co.escampa.api.model.TaskPriority;
import co.escampa.api.model.TaskStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Lo que la API devuelve de una tarea. La entidad nunca sale del backend.
 */
@Schema(description = "Una tarea guardada")
public record TaskResponse(
        Long id,
        String name,
        String description,
        LocalDate dueDate,
        TaskStatus status,
        TaskPriority priority,
        TaskCategory category,
        Instant createdAt
) {

    public static TaskResponse desde(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getName(),
                task.getDescription(),
                task.getDueDate(),
                task.getStatus(),
                task.getPriority(),
                task.getCategory(),
                task.getCreatedAt()
        );
    }
}
