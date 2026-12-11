package co.escampa.api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/**
 * El reloj como bean: TaskService lo usa para saber qué día es hoy,
 * y en las pruebas se reemplaza por uno fijo.
 * Usa la zona de la aplicación y no la del servidor: Render corre en UTC,
 * y desde las 7 p. m. de Colombia allá ya es el día siguiente.
 */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock(@Value("${app.zona-horaria}") String zonaHoraria) {
        return Clock.system(ZoneId.of(zonaHoraria));
    }
}
