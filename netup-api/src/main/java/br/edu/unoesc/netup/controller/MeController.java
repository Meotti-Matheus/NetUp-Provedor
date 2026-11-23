package br.edu.unoesc.netup.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Rota que identifica o usuário logado.
 *
 * <p>Nesta primeira versão, só devolve o que vem dentro do token já validado
 * pelo Spring Security: o id do usuário no Supabase Auth e o e-mail.
 * Serve para testar se a validação do login está funcionando.</p>
 *
 * @author Grupo NetUp
 */
@RestController
@RequestMapping("/api")
public class MeController {

    /**
     * Devolve os dados básicos do usuário dono do token.
     *
     * @param token o token JWT já validado, preenchido automaticamente pelo Spring
     * @return um JSON com o id e o e-mail do usuário
     */
    @GetMapping("/me")
    public Map<String, Object> buscarUsuarioLogado(@AuthenticationPrincipal Jwt token) {
        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("id", token.getSubject());
        resposta.put("email", token.getClaimAsString("email"));
        return resposta;
    }
}