package co.escampa.api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Arranca la aplicación completa, con la base de datos del archivo .env.
 * El secreto JWT es uno de prueba, para no depender de que .env lo tenga.
 */
@SpringBootTest(properties = "app.jwt.secreto=secreto-de-prueba-con-mas-de-32-caracteres")
class EscampaApiApplicationTests {

	@Test
	void contextLoads() {
	}

}
