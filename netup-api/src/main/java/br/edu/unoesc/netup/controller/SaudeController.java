package br.edu.unoesc.netup.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Rota pra ver se a API está viva.
 *
 * Usamos pra testar sem precisar de login se a API está no ar e se ela consegue
 * falar com o banco. Ela também mostra com qual usuário do banco estamos
 * conectados, que tem que ser o netup_api e nunca o postgres.
 *
 * @author Grupo NetUp
 */
@RestController
@RequestMapping("/api")
public class SaudeController {

    private final JdbcTemplate jdbcTemplate;

    /**
     * O Spring entrega o acesso ao banco pra gente pelo construtor.
     *
     * @param jdbcTemplate ferramenta do Spring pra rodar SQL
     */
    public SaudeController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Responde se está tudo ok e qual usuário do banco está em uso.
     *
     * @return um JSON com o status e o usuário do banco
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
