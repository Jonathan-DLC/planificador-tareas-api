package co.escampa.api.service;

import co.escampa.api.dto.TaskRequest;
import co.escampa.api.dto.TaskResponse;
import co.escampa.api.exception.RecursoNoEncontradoException;
import co.escampa.api.exception.ReglaDeNegocioException;
import co.escampa.api.model.Task;
import co.escampa.api.repository.TaskRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    // El reloj se inyecta para que las pruebas puedan fijar "hoy"
    private final Clock clock;

    public TaskService(TaskRepository taskRepository, Clock clock) {
        this.taskRepository = taskRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> listar() {
        return taskRepository.findAll(Sort.by("id")).stream()
                .map(TaskResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse buscar(Long id) {
        return TaskResponse.desde(obtener(id));
    }

    @Transactional
    public TaskResponse crear(TaskRequest request) {
        validarFechaDeEntrega(request.dueDate(), null);
        Task guardada = taskRepository.save(request.aEntidad());
        return TaskResponse.desde(guardada);
    }

    @Transactional
    public TaskResponse actualizar(Long id, TaskRequest request) {
        Task task = obtener(id);
        validarFechaDeEntrega(request.dueDate(), task.getDueDate());
        request.aplicarA(task);
        return TaskResponse.desde(task);
    }

    @Transactional
    public void eliminar(Long id) {
        taskRepository.delete(obtener(id));
    }

    private Task obtener(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la tarea con id " + id));
    }

    // Igual que en el frontend: no se aceptan fechas pasadas, salvo que al editar
    // la tarea conserve la fecha que ya tenía (una tarea vencida se puede editar sin cambiarla)
    private void validarFechaDeEntrega(LocalDate dueDate, LocalDate fechaOriginal) {
        boolean esPasada = dueDate.isBefore(LocalDate.now(clock));
        if (esPasada && !dueDate.equals(fechaOriginal)) {
            throw new ReglaDeNegocioException("dueDate", "La fecha de entrega no puede ser anterior a hoy");
        }
    }
}
