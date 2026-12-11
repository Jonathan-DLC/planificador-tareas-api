package co.escampa.api.controller;

import co.escampa.api.dto.ErrorResponse;
import co.escampa.api.dto.ImportarTareasRequest;
import co.escampa.api.dto.TaskRequest;
import co.escampa.api.dto.TaskResponse;
import co.escampa.api.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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

/**
 * Tareas del usuario que inició sesión. El id del usuario sale del token (su "subject"),
 * nunca de la URL ni del cuerpo, así nadie puede pedir las tareas de otro.
 */
@RestController
@RequestMapping("/api/tasks")
@Tag(name = "Tareas", description = "Las tareas de la cuenta que inició sesión")
@SecurityRequirement(name = "bearer")
@ApiResponse(responseCode = "401", description = "Falta el token o ya expiró",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    @Operation(summary = "Listar mis tareas", description = "De la más antigua a la más reciente.")
    @ApiResponse(responseCode = "200", description = "Lista de tareas")
    public List<TaskResponse> listar(@AuthenticationPrincipal Jwt token) {
        return taskService.listar(usuarioId(token));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar una de mis tareas por su id")
    @ApiResponse(responseCode = "200", description = "La tarea existe")
    @ApiResponse(responseCode = "404", description = "No tienes una tarea con ese id",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public TaskResponse buscar(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        return taskService.buscar(usuarioId(token), id);
    }

    @PostMapping
    @Operation(summary = "Crear una tarea")
    @ApiResponse(responseCode = "201", description = "Tarea creada; el encabezado Location trae su dirección")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o fecha de entrega pasada",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<TaskResponse> crear(@AuthenticationPrincipal Jwt token,
                                              @Valid @RequestBody TaskRequest request) {
        TaskResponse creada = taskService.crear(usuarioId(token), request);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creada.id())
                .toUri();
        return ResponseEntity.created(ubicacion).body(creada);
    }

    @PostMapping("/importar")
    @Operation(summary = "Importar tareas del navegador",
            description = "Sube de una vez las tareas guardadas en localStorage. Acepta fechas pasadas, "
                    + "porque en el navegador puede haber tareas vencidas.")
    @ApiResponse(responseCode = "201", description = "Tareas importadas")
    @ApiResponse(responseCode = "400", description = "Alguna tarea tiene datos inválidos; no se importa ninguna",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<List<TaskResponse>> importar(@AuthenticationPrincipal Jwt token,
                                                       @Valid @RequestBody ImportarTareasRequest request) {
        List<TaskResponse> importadas = taskService.importar(usuarioId(token), request.tareas());
        return ResponseEntity.status(HttpStatus.CREATED).body(importadas);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar una tarea",
            description = "Reemplaza los datos de la tarea, incluido su estado (PORHACER o DONE).")
    @ApiResponse(responseCode = "200", description = "Tarea actualizada")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o fecha de entrega pasada",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "No tienes una tarea con ese id",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public TaskResponse actualizar(@AuthenticationPrincipal Jwt token, @PathVariable Long id,
                                   @Valid @RequestBody TaskRequest request) {
        return taskService.actualizar(usuarioId(token), id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una tarea")
    @ApiResponse(responseCode = "204", description = "Tarea eliminada")
    @ApiResponse(responseCode = "404", description = "No tienes una tarea con ese id",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<Void> eliminar(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        taskService.eliminar(usuarioId(token), id);
        return ResponseEntity.noContent().build();
    }

    private Long usuarioId(Jwt token) {
        return Long.valueOf(token.getSubject());
    }
}
