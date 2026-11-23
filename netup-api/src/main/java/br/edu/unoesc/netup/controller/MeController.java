package br.edu.unoesc.netup.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Rota que diz quem é o usuário logado.
 *
 * Por enquanto ela só devolve o que vem dentro do token, que é o id da pessoa no
 * Supabase e o e-mail. Serve pra gente testar se a parte do login está funcionando.
 *
 * @author Grupo NetUp
 */
@RestController
@RequestMapping("/api")
public class MeController {

    /**
     * Devolve o id e o e-mail de quem mandou o token.
     *
     * @param token o token que o Spring já conferiu e entrega pra gente
     * @return um JSON com o id e o e-mail
     */
    @GetMapping("/me")
    public Map<String, Object> buscarUsuarioLogado(@AuthenticationPrincipal Jwt token) {
        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("id", token.getSubject());
        resposta.put("email", token.getClaimAsString("email"));
        return resposta;
    }
}
