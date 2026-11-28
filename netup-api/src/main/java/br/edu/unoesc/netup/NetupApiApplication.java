package br.edu.unoesc.netup;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe que liga a API do NetUp.
 *
 * O SpringBootApplication faz o Spring procurar sozinho todas as classes do pacote
 * br.edu.unoesc.netup (controllers, services, repositories e configs) e montar
 * tudo, por isso essa classe é tão pequena.
 *
 * @author Grupo NetUp
 */
@SpringBootApplication
public class NetupApiApplication {

	/**
	 * Ponto de partida da API, é o que roda quando a gente dá o spring-boot:run.
	 *
	 * @param args argumentos da linha de comando (não usamos nenhum)
	 */
	public static void main(String[] args) {
		SpringApplication.run(NetupApiApplication.class, args);
	}

}
