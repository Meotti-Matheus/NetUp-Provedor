package br.edu.unoesc.netup;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Teste que sobe a API inteira, igual ao spring-boot:run.
 *
 * Esse precisa do banco de verdade, porque o Hibernate confere se as entidades
 * batem com as tabelas (ddl-auto=validate). Por isso ele só roda quando a variável
 * DB_URL está definida no PowerShell. Sem ela, os outros testes rodam e esse é pulado.
 *
 * @author Grupo NetUp
 */
@SpringBootTest
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
class NetupApiApplicationTests {

	@Test
	@DisplayName("A API sobe e as entidades batem com as tabelas do banco")
	void contextLoads() {
	}

}
