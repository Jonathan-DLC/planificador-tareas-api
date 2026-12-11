package co.escampa.api.service;

import co.escampa.api.dto.TaskRequest;
import co.escampa.api.dto.TaskResponse;
import co.escampa.api.exception.RecursoNoEncontradoException;
import co.escampa.api.exception.ReglaDeNegocioException;
import co.escampa.api.model.Task;
import co.escampa.api.model.TaskCategory;
import co.escampa.api.model.TaskPriority;
import co.escampa.api.model.TaskStatus;
import co.escampa.api.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TaskServiceTest {

    // "Hoy" queda fijo en el 10 de diciembre de 2026 para que las pruebas no dependan del día
    private static final LocalDate HOY = LocalDate.of(2026, 12, 10);

    private TaskRepository taskRepository;
    private TaskService taskService;

    @BeforeEach
    void preparar() {
        taskRepository = mock(TaskRepository.class);
        Clock reloj = Clock.fixed(Instant.parse("2026-12-10T12:00:00Z"), ZoneOffset.UTC);
        taskService = new TaskService(taskRepository, reloj);
    }

    @Test
    void creaUnaTareaConFechaDeHoy() {
        when(taskRepository.save(any(Task.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        TaskResponse creada = taskService.crear(solicitud("  Repasar Flexbox  ", HOY));

        assertThat(creada.name()).isEqualTo("Repasar Flexbox");
        assertThat(creada.dueDate()).isEqualTo(HOY);
        assertThat(creada.status()).isEqualTo(TaskStatus.PORHACER);
    }

    @Test
    void noCreaUnaTareaConFechaPasada() {
        assertThatThrownBy(() -> taskService.crear(solicitud("Repasar Flexbox", HOY.minusDays(1))))
                .isInstanceOf(ReglaDeNegocioException.class)
                .hasMessage("La fecha de entrega no puede ser anterior a hoy");

        verify(taskRepository, never()).save(any());
    }

    @Test
    void unaTareaVencidaSePuedeEditarSinCambiarSuFecha() {
        LocalDate ayer = HOY.minusDays(1);
        Task vencida = new Task("Repasar Flexbox", "Volver al laboratorio", ayer,
                TaskStatus.PORHACER, TaskPriority.BAJA, TaskCategory.ESTUDIO);
        when(taskRepository.findById(5L)).thenReturn(Optional.of(vencida));

        TaskResponse editada = taskService.actualizar(5L, solicitud("Repasar Grid y Flexbox", ayer));

        assertThat(editada.name()).isEqualTo("Repasar Grid y Flexbox");
        assertThat(editada.dueDate()).isEqualTo(ayer);
    }

    @Test
    void alEditarNoAceptaOtraFechaPasada() {
        Task tarea = new Task("Repasar Flexbox", "Volver al laboratorio", HOY,
                TaskStatus.PORHACER, TaskPriority.BAJA, TaskCategory.ESTUDIO);
        when(taskRepository.findById(5L)).thenReturn(Optional.of(tarea));

        assertThatThrownBy(() -> taskService.actualizar(5L, solicitud("Repasar Flexbox", HOY.minusDays(3))))
                .isInstanceOf(ReglaDeNegocioException.class);
    }

    @Test
    void editarUnaTareaQueNoExisteDa404() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.actualizar(99L, solicitud("Repasar Flexbox", HOY)))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("No existe la tarea con id 99");
    }

    @Test
    void eliminarUnaTareaQueNoExisteDa404() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.eliminar(99L))
                .isInstanceOf(RecursoNoEncontradoException.class);
        verify(taskRepository, never()).delete(any());
    }

    private TaskRequest solicitud(String nombre, LocalDate fecha) {
        return new TaskRequest(nombre, "Volver al laboratorio", fecha,
                TaskStatus.PORHACER, TaskPriority.MEDIA, TaskCategory.ESTUDIO);
    }
}
