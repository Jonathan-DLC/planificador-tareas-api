package co.escampa.api.controller;

import co.escampa.api.dto.TaskRequest;
import co.escampa.api.dto.TaskResponse;
import co.escampa.api.exception.RecursoNoEncontradoException;
import co.escampa.api.model.TaskCategory;
import co.escampa.api.model.TaskPriority;
import co.escampa.api.model.TaskStatus;
import co.escampa.api.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prueba solo la capa web: el service es un doble, así que no hace falta base de datos.
 */
@WebMvcTest(TaskController.class)
@TestPropertySource(properties = "cors.origenes=http://localhost:5500")
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @Test
    void crearDevuelve201ConLocation() throws Exception {
        TaskResponse creada = new TaskResponse(7L, "Repasar Flexbox", "Volver al laboratorio",
                LocalDate.of(2026, 12, 20), TaskStatus.PORHACER, TaskPriority.MEDIA, TaskCategory.ESTUDIO,
                Instant.parse("2026-12-10T12:00:00Z"));
        when(taskService.crear(any(TaskRequest.class))).thenReturn(creada);

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Repasar Flexbox", "description": "Volver al laboratorio",
                                 "dueDate": "2026-12-20", "status": "PORHACER",
                                 "priority": "MEDIA", "category": "ESTUDIO"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/tasks/7"))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.dueDate").value("2026-12-20"));
    }

    @Test
    void datosInvalidosDevuelven400ConElMensajeDeCadaCampo() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "ab", "description": "", "status": "PORHACER",
                                 "priority": "MEDIA", "category": "ESTUDIO"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.campos.name").value("El nombre debe tener entre 3 y 60 caracteres"))
                .andExpect(jsonPath("$.campos.description").value("La descripción es obligatoria"))
                .andExpect(jsonPath("$.campos.dueDate").value("La fecha de entrega es obligatoria"));
    }

    @Test
    void unEstadoQueNoExisteDevuelve400() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Repasar Flexbox", "description": "Volver al laboratorio",
                                 "dueDate": "2026-12-20", "status": "TERMINADA",
                                 "priority": "MEDIA", "category": "ESTUDIO"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El cuerpo de la petición no tiene el formato esperado"));
    }

    @Test
    void eliminarDevuelve204() throws Exception {
        mockMvc.perform(delete("/api/tasks/7"))
                .andExpect(status().isNoContent());
    }

    @Test
    void eliminarUnaTareaQueNoExisteDevuelve404() throws Exception {
        doThrow(new RecursoNoEncontradoException("No existe la tarea con id 99"))
                .when(taskService).eliminar(99L);

        mockMvc.perform(delete("/api/tasks/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("No existe la tarea con id 99"));
    }
}
