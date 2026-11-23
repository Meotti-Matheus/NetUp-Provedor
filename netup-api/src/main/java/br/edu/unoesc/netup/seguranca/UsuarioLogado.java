package br.edu.unoesc.netup.seguranca;

import java.util.UUID;

import org.springframework.security.oauth2.jwt.Jwt;

/**
 * Quem está fazendo o pedido, tirado do token já conferido pelo Spring Security.
 *
 * O id vem só de dentro do token. A gente nunca aceita o id de um usuário mandado
 * pelo site, porque aí qualquer um podia fingir ser outra pessoa.
 *
 * @param id    id da pessoa no Supabase
 * @param email e-mail da pessoa
 * @author Grupo NetUp
 */
public record UsuarioLogado(UUID id, String email) {

    /**
     * Cria o usuário a partir do token.
     *
     * @param token o token já validado
     * @return o usuário logado
     */
    public static UsuarioLogado de(Jwt token) {
        return new UsuarioLogado(UUID.fromString(token.getSubject()), token.getClaimAsString("email"));
    }
}
