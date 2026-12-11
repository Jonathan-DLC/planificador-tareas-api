package co.escampa.api.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

/**
 * Datos generales que muestra Swagger UI en /swagger-ui.html.
 */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Escampa API",
        version = "v1",
        description = "API REST del planificador de tareas Escampa: crear, listar, editar y eliminar tareas."
))
public class OpenApiConfig {
}
