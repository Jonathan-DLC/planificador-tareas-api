package co.escampa.api.service;

import co.escampa.api.dto.TaskRequest;
import co.escampa.api.dto.TaskResponse;
import co.escampa.api.exception.RecursoNoEncontradoException;
import co.escampa.api.exception.ReglaDeNegocioException;
import co.escampa.api.model.Task;
import co.escampa.api.model.TaskCategory;
import co.escampa.api.model.TaskPriority;
import co.escampa.api.model.TaskStatus;
import co.escampa.api.model.Usuario;
import co.escampa.api.repository.TaskRepository;
import co.escampa.api.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TaskServiceTest {

    // "Hoy" queda fijo en el 10 de diciembre de 2026 para que las pruebas no dependan del día
    private static final LocalDate HOY = LocalDate.of(2026, 12, 10);
    private static final Long USUARIO_ID = 1L;

    private TaskRepository taskRepository;
    private UsuarioRepository usuarioRepository;
    private TaskService taskService;
    private final Usuario usuario = new Usuario("Jonathan", "jonathan@ejemplo.com", "hash");

    @BeforeEach
    void preparar() {
        taskRepository = mock(TaskRepository.class);
        usuarioRepository = mock(UsuarioRepository.class);
        when(usuarioRepository.findById(USUARIO_ID)).thenReturn(Optional.of(usuario));
        Clock reloj = Clock.fixed(Instant.parse("2026-12-10T12:00:00Z"), ZoneOffset.UTC);
        taskService = new TaskService(taskRepository, usuarioRepository, reloj);
    }

    @Test
    void creaUnaTareaConFechaDeHoy() {
        when(taskRepository.save(any(Task.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        TaskResponse creada = taskService.crear(USUARIO_ID, solicitud("  Repasar Flexbox  ", HOY));

        assertThat(creada.name()).isEqualTo("Repasar Flexbox");
        assertThat(creada.dueDate()).isEqualTo(HOY);
        assertThat(creada.status()).isEqualTo(TaskStatus.PORHACER);
    }

    @Test
    void noCreaUnaTareaConFechaPasada() {
        assertThatThrownBy(() -> taskService.crear(USUARIO_ID, solicitud("Repasar Flexbox", HOY.minusDays(1))))
                .isInstanceOf(ReglaDeNegocioException.class)
                .hasMessage("La fecha de entrega no puede ser anterior a hoy");

        verify(taskRepository, never()).save(any());
    }

    @Test
    void importarAceptaTareasVencidas() {
        when(taskRepository.saveAll(anyList())).thenAnswer(invocacion -> invocacion.getArgument(0));

        List<TaskResponse> importadas = taskService.importar(USUARIO_ID, List.of(
                solicitud("Tarea vencida", HOY.minusDays(5)),
                solicitud("Tarea de mañana", HOY.plusDays(1))));

        assertThat(importadas).extracting(TaskResponse::name)
                .containsExactly("Tarea vencida", "Tarea de mañana");
    }

    @Test
    void unaTareaVencidaSePuedeEditarSinCambiarSuFecha() {
        LocalDate ayer = HOY.minusDays(1);
        when(taskRepository.findByIdAndUsuarioId(5L, USUARIO_ID)).thenReturn(Optional.of(tarea(ayer)));

        TaskResponse editada = taskService.actualizar(USUARIO_ID, 5L, solicitud("Repasar Grid y Flexbox", ayer));

        assertThat(editada.name()).isEqualTo("Repasar Grid y Flexbox");
        assertThat(editada.dueDate()).isEqualTo(ayer);
    }

    @Test
    void alEditarNoAceptaOtraFechaPasada() {
        when(taskRepository.findByIdAndUsuarioId(5L, USUARIO_ID)).thenReturn(Optional.of(tarea(HOY)));

        assertThatThrownBy(() -> taskService.actualizar(USUARIO_ID, 5L, solicitud("Repasar Flexbox", HOY.minusDays(3))))
                .isInstanceOf(ReglaDeNegocioException.class);
    }

    @Test
    void laTareaDeOtroUsuarioDa404ComoSiNoExistiera() {
        // El repositorio solo encuentra la tarea 5 si es del usuario 1; para el usuario 2 no existe
        when(taskRepository.findByIdAndUsuarioId(5L, 2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.actualizar(2L, 5L, solicitud("Repasar Flexbox", HOY)))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("No existe la tarea con id 5");
    }

    @Test
    void eliminarUnaTareaQueNoExisteDa404() {
        when(taskRepository.findByIdAndUsuarioId(99L, USUARIO_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.eliminar(USUARIO_ID, 99L))
                .isInstanceOf(RecursoNoEncontradoException.class);
        verify(taskRepository, never()).delete(any());
    }

    private Task tarea(LocalDate fecha) {
        return new Task(usuario, "Repasar Flexbox", "Volver al laboratorio", fecha,
                TaskStatus.PORHACER, TaskPriority.BAJA, TaskCategory.ESTUDIO);
    }

    private TaskRequest solicitud(String nombre, LocalDate fecha) {
        return new TaskRequest(nombre, "Volver al laboratorio", fecha,
                TaskStatus.PORHACER, TaskPriority.MEDIA, TaskCategory.ESTUDIO);
    }
}
