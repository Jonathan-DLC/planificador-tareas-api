package co.escampa.api.controller;

import co.escampa.api.config.ClockConfig;
import co.escampa.api.config.CorsConfig;
import co.escampa.api.config.SecurityConfig;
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
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prueba la capa web con la seguridad real: el service es un doble, así que no hace falta base de datos.
 * jwt() simula un token válido del usuario 1 sin tener que firmarlo.
 */
@WebMvcTest(TaskController.class)
@Import({SecurityConfig.class, CorsConfig.class, ClockConfig.class})
@TestPropertySource(properties = {
        "cors.origenes=http://localhost:5500",
        "app.jwt.secreto=secreto-de-prueba-con-mas-de-32-caracteres",
        "app.zona-horaria=America/Bogota"
})
class TaskControllerTest {

    private static final String TAREA_VALIDA = """
            {"name": "Repasar Flexbox", "description": "Volver al laboratorio",
             "dueDate": "2026-12-20", "status": "PORHACER",
             "priority": "MEDIA", "category": "ESTUDIO"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @Test
    void sinTokenResponde401ConErrorResponse() throws Exception {
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.mensaje").value("Inicia sesión para continuar: falta el token o ya venció"));
        verifyNoInteractions(taskService);
    }

    @Test
    void conUnTokenFalsoResponde401() throws Exception {
        mockMvc.perform(get("/api/tasks").header("Authorization", "Bearer esto-no-es-un-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void listaSoloLasTareasDelUsuarioDelToken() throws Exception {
        when(taskService.listar(1L)).thenReturn(List.of(tareaGuardada()));

        mockMvc.perform(get("/api/tasks").with(usuario(1L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(7));
    }

    @Test
    void crearDevuelve201ConLocation() throws Exception {
        when(taskService.crear(eq(1L), any(TaskRequest.class))).thenReturn(tareaGuardada());

        mockMvc.perform(post("/api/tasks").with(usuario(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TAREA_VALIDA))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/tasks/7"))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.dueDate").value("2026-12-20"));
    }

    @Test
    void datosInvalidosDevuelven400ConElMensajeDeCadaCampo() throws Exception {
        mockMvc.perform(post("/api/tasks").with(usuario(1L))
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

    // El nombre vacío incumple @NotBlank y @Size a la vez: siempre debe ganar "es obligatorio"
    @Test
    void unNombreVacioDiceQueEsObligatorioYNoQueEsCorto() throws Exception {
        mockMvc.perform(post("/api/tasks").with(usuario(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TAREA_VALIDA.replace("Repasar Flexbox", "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.name").value("El nombre es obligatorio"));
        verifyNoInteractions(taskService);
    }

    @Test
    void unEstadoQueNoExisteDevuelve400() throws Exception {
        mockMvc.perform(post("/api/tasks").with(usuario(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TAREA_VALIDA.replace("PORHACER", "TERMINADA")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El cuerpo de la petición no tiene el formato esperado"));
    }

    @Test
    void importarMarcaElCampoInvalidoDeCadaTarea() throws Exception {
        mockMvc.perform(post("/api/tasks/importar").with(usuario(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tareas\": [" + TAREA_VALIDA + ", " + TAREA_VALIDA.replace("Repasar Flexbox", "") + "]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos['tareas[1].name']").value("El nombre es obligatorio"));
        verifyNoInteractions(taskService);
    }

    @Test
    void eliminarDevuelve204() throws Exception {
        mockMvc.perform(delete("/api/tasks/7").with(usuario(1L)))
                .andExpect(status().isNoContent());
    }

    @Test
    void eliminarUnaTareaQueNoEsDelUsuarioDevuelve404() throws Exception {
        doThrow(new RecursoNoEncontradoException("No existe la tarea con id 99"))
                .when(taskService).eliminar(1L, 99L);

        mockMvc.perform(delete("/api/tasks/99").with(usuario(1L)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("No existe la tarea con id 99"));
    }

    @Test
    void laConsultaPreviaDeCorsNoPideToken() throws Exception {
        mockMvc.perform(options("/api/tasks")
                        .header("Origin", "http://localhost:5500")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "authorization,content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5500"));
    }

    private RequestPostProcessor usuario(Long id) {
        return jwt().jwt(token -> token.subject(String.valueOf(id)));
    }

    private TaskResponse tareaGuardada() {
        return new TaskResponse(7L, "Repasar Flexbox", "Volver al laboratorio",
                LocalDate.of(2026, 12, 20), TaskStatus.PORHACER, TaskPriority.MEDIA, TaskCategory.ESTUDIO,
                Instant.parse("2026-12-10T12:00:00Z"));
    }
}
