package br.edu.unoesc.netup.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Rota de verificação ("saúde") da API.
 *
 * <p>Serve para conferir, sem login, se a API está no ar e se consegue
 * conversar com o banco de dados. Também mostra com qual usuário do banco a
 * API está conectada, que deve ser {@code netup_api} e nunca {@code postgres}.</p>
 *
 * @author Grupo NetUp
 */
@RestController
@RequestMapping("/api")
public class SaudeController {

    private final JdbcTemplate jdbcTemplate;

    /**
     * Cria o controller recebendo o acesso ao banco por injeção de dependência.
     *
     * @param jdbcTemplate ferramenta do Spring para executar SQL
     */
    public SaudeController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Informa se a API e o banco estão funcionando.
     *
     * @return um JSON com o status da API e o usuário do banco em uso
     */
    @GetMapping("/saude")
    public Map<String, Object> verificarSaude() {
        String usuarioBanco = jdbcTemplate.queryForObject("SELECT current_user", String.class);

        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("status", "ok");
        resposta.put("usuarioBanco", usuarioBanco);
        return resposta;
    }
}