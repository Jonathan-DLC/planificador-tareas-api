package co.escampa.api.repository;

import co.escampa.api.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Todas las consultas filtran por el dueño: un usuario nunca ve ni toca las tareas de otro.
 */
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findAllByUsuarioIdOrderByIdAsc(Long usuarioId);

    Optional<Task> findByIdAndUsuarioId(Long id, Long usuarioId);
}
