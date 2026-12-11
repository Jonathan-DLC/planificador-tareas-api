package co.escampa.api.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Datos generales que muestra Swagger UI en /swagger-ui.html.
 * El esquema "bearer" agrega el botón Authorize, donde se pega el token del login.
 */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Escampa API",
        version = "v1",
        description = """
                API REST del planificador de tareas Escampa.
                Para probar las tareas: crea una cuenta en /api/auth/registro o inicia sesión en /api/auth/login,
                copia el token y pégalo en el botón Authorize."""
))
@SecurityScheme(
        name = "bearer",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class OpenApiConfig {
}
