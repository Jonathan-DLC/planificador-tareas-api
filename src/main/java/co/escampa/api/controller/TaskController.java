package co.escampa.api.controller;

import co.escampa.api.dto.ErrorResponse;
import co.escampa.api.dto.TaskRequest;
import co.escampa.api.dto.TaskResponse;
import co.escampa.api.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@Tag(name = "Tareas", description = "Crear, listar, editar y eliminar tareas")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    @Operation(summary = "Listar las tareas", description = "Devuelve todas las tareas, de la más antigua a la más reciente.")
    public List<TaskResponse> listar() {
        return taskService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar una tarea por su id")
    @ApiResponse(responseCode = "200", description = "La tarea existe")
    @ApiResponse(responseCode = "404", description = "No existe una tarea con ese id",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public TaskResponse buscar(@PathVariable Long id) {
        return taskService.buscar(id);
    }

    @PostMapping
    @Operation(summary = "Crear una tarea")
    @ApiResponse(responseCode = "201", description = "Tarea creada; el encabezado Location trae su dirección")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o fecha de entrega pasada",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<TaskResponse> crear(@Valid @RequestBody TaskRequest request) {
        TaskResponse creada = taskService.crear(request);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creada.id())
                .toUri();
        return ResponseEntity.created(ubicacion).body(creada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar una tarea",
            description = "Reemplaza los datos de la tarea, incluido su estado (PORHACER o DONE).")
    @ApiResponse(responseCode = "200", description = "Tarea actualizada")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o fecha de entrega pasada",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "No existe una tarea con ese id",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public TaskResponse actualizar(@PathVariable Long id, @Valid @RequestBody TaskRequest request) {
        return taskService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una tarea")
    @ApiResponse(responseCode = "204", description = "Tarea eliminada")
    @ApiResponse(responseCode = "404", description = "No existe una tarea con ese id",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        taskService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
