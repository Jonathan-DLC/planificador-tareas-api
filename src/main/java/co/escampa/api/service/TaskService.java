package co.escampa.api.service;

import co.escampa.api.dto.TaskRequest;
import co.escampa.api.dto.TaskResponse;
import co.escampa.api.exception.RecursoNoEncontradoException;
import co.escampa.api.exception.ReglaDeNegocioException;
import co.escampa.api.model.Task;
import co.escampa.api.model.Usuario;
import co.escampa.api.repository.TaskRepository;
import co.escampa.api.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Cada método recibe el id del usuario que hizo la petición (viene del token)
 * y solo trabaja con sus tareas.
 */
@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UsuarioRepository usuarioRepository;
    // El reloj se inyecta para que las pruebas puedan fijar "hoy"
    private final Clock clock;

    public TaskService(TaskRepository taskRepository, UsuarioRepository usuarioRepository, Clock clock) {
        this.taskRepository = taskRepository;
        this.usuarioRepository = usuarioRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> listar(Long usuarioId) {
        return taskRepository.findAllByUsuarioIdOrderByIdAsc(usuarioId).stream()
                .map(TaskResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse buscar(Long usuarioId, Long id) {
        return TaskResponse.desde(obtener(usuarioId, id));
    }

    @Transactional
    public TaskResponse crear(Long usuarioId, TaskRequest request) {
        validarFechaDeEntrega(request.dueDate(), null);
        Task guardada = taskRepository.save(request.aEntidad(obtenerUsuario(usuarioId)));
        return TaskResponse.desde(guardada);
    }

    /**
     * Sube de una vez las tareas que el usuario tenía en el navegador.
     * No valida la fecha de entrega: en el navegador puede haber tareas vencidas,
     * y deben llegar a la cuenta tal como estaban.
     */
    @Transactional
    public List<TaskResponse> importar(Long usuarioId, List<TaskRequest> tareas) {
        Usuario usuario = obtenerUsuario(usuarioId);
        List<Task> nuevas = tareas.stream()
                .map(request -> request.aEntidad(usuario))
                .toList();
        return taskRepository.saveAll(nuevas).stream()
                .map(TaskResponse::desde)
                .toList();
    }

    @Transactional
    public TaskResponse actualizar(Long usuarioId, Long id, TaskRequest request) {
        Task task = obtener(usuarioId, id);
        validarFechaDeEntrega(request.dueDate(), task.getDueDate());
        request.aplicarA(task);
        return TaskResponse.desde(task);
    }

    @Transactional
    public void eliminar(Long usuarioId, Long id) {
        taskRepository.delete(obtener(usuarioId, id));
    }

    // Si la tarea es de otro usuario responde lo mismo que si no existiera (404),
    // para no revelar qué ids están ocupados
    private Task obtener(Long usuarioId, Long id) {
        return taskRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la tarea con id " + id));
    }

    private Usuario obtenerUsuario(Long usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("La cuenta de este token ya no existe"));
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
