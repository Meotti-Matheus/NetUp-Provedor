package br.edu.unoesc.netup.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.unoesc.netup.dto.MeResposta;
import br.edu.unoesc.netup.seguranca.UsuarioLogado;
import br.edu.unoesc.netup.service.UsuarioService;

/**
 * Rota que diz quem é o usuário logado. O site usa ela pra decidir se mostra a
 * área do cliente ou a do técnico.
 *
 * @author Grupo NetUp
 */
@RestController
@RequestMapping("/api")
public class MeController {

    private final UsuarioService usuarioService;

    /**
     * Recebe o serviço de usuários pelo construtor.
     *
     * @param usuarioService onde ficam as regras de quem está logado
     */
    public MeController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    /**
     * Devolve o tipo da conta e o nome de quem mandou o token.
     *
     * @param token o token que o Spring já conferiu e entrega pra gente
     * @return tipo, nome e apresentação
     */
    @GetMapping("/me")
    public MeResposta buscarUsuarioLogado(@AuthenticationPrincipal Jwt token) {
        return usuarioService.buscarDadosDoUsuario(UsuarioLogado.de(token));
    }
}
