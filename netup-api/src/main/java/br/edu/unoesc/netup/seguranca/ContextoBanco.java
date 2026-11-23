package br.edu.unoesc.netup.seguranca;

import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Avisa o banco quem está fazendo o pedido antes de cada consulta.
 *
 * A API entra no banco com o usuário netup_api, que sozinho não lê nada. Então
 * antes de consultar a gente "veste" um dos papéis do Supabase: anon quando é um
 * visitante sem login (tipo na lista de planos) ou authenticated quando a pessoa
 * está logada, e aí passamos o id dela pro banco.
 *
 * Fazendo isso, o RLS, as funções meu_cliente() e sou_tecnico() e os triggers
 * funcionam no Java do mesmo jeito que funcionam no site. Como os comandos usam
 * LOCAL, eles só valem até o fim da transação, então um usuário nunca fica com o
 * papel de outro.
 *
 * @author Grupo NetUp
 */
@Component
public class ContextoBanco {

    private final JdbcTemplate jdbcTemplate;

    /**
     * Recebe o acesso ao banco pelo construtor.
     *
     * @param jdbcTemplate ferramenta do Spring pra rodar SQL dentro da transação atual
     */
    public ContextoBanco(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Coloca a transação atual como visitante, sem login.
     *
     * @throws IllegalStateException se for chamado fora de uma transação
     */
    public void aplicarVisitante() {
        exigirTransacao();
        jdbcTemplate.execute("SET LOCAL ROLE anon");
    }

    /**
     * Coloca a transação atual como usuário logado e passa o id dele pro banco,
     * que é de onde o auth.uid() vai ler.
     *
     * @param idUsuario id da pessoa no Supabase, tirado do token que já foi conferido
     * @throws IllegalStateException se for chamado fora de uma transação
     */
    public void aplicarUsuario(UUID idUsuario) {
        exigirTransacao();
        jdbcTemplate.execute("SET LOCAL ROLE authenticated");
        String dadosDoToken = "{\"sub\":\"" + idUsuario + "\",\"role\":\"authenticated\"}";
        jdbcTemplate.queryForObject("SELECT set_config('request.jwt.claims', ?, true)", String.class, dadosDoToken);
    }

    /**
     * Confere se tem uma transação aberta. Sem ela o SET LOCAL não teria efeito e a
     * consulta ia rodar sem as regras de acesso, então preferimos dar erro.
     */
    private void exigirTransacao() {
        if (!TransactionSynchronizationManager.isActualTransactionActive()) {
            throw new IllegalStateException("ContextoBanco precisa ser usado dentro de um método @Transactional");
        }
    }
}
