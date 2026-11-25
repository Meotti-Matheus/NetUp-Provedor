package br.edu.unoesc.netup.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import br.edu.unoesc.netup.dto.ChamadoPendenteResposta;
import br.edu.unoesc.netup.dto.ClientePlanoResposta;
import br.edu.unoesc.netup.dto.DesempenhoPlanoResposta;
import br.edu.unoesc.netup.dto.VencimentoProximoResposta;

/**
 * Lê as 4 views de relatório do banco.
 *
 * Diferente dos outros repositories, esse não é do Spring Data JPA, porque view
 * de relatório não é uma entidade (não tem id nem dá pra salvar). Então aqui é
 * SQL puro com o JdbcTemplate: cada método faz um SELECT na view e transforma
 * cada linha num record com o método de() dele.
 *
 * @author Grupo NetUp
 */
@Repository
public class RelatorioRepository {

    private final JdbcTemplate jdbcTemplate;

    /**
     * Recebe o JdbcTemplate pelo construtor.
     *
     * @param jdbcTemplate usado pra rodar os SELECTs
     */
    public RelatorioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Relatório 1, faturas vencendo nos próximos 10 dias.
     *
     * @return as linhas da view
     */
    public List<VencimentoProximoResposta> vencimentosProximos() {
        return jdbcTemplate.query("SELECT * FROM public.vw_vencimentos_proximos",
                (rs, linha) -> VencimentoProximoResposta.de(rs));
    }

    /**
     * Relatório 2, chamados pendentes dos últimos 30 dias.
     *
     * @return as linhas da view
     */
    public List<ChamadoPendenteResposta> chamadosPendentes() {
        return jdbcTemplate.query("SELECT * FROM public.vw_chamados_pendentes",
                (rs, linha) -> ChamadoPendenteResposta.de(rs));
    }

    /**
     * Relatório 3, clientes e seus planos.
     *
     * @return as linhas da view
     */
    public List<ClientePlanoResposta> clientesPlanos() {
        return jdbcTemplate.query("SELECT * FROM public.vw_clientes_planos",
                (rs, linha) -> ClientePlanoResposta.de(rs));
    }

    /**
     * Relatório 4, desempenho de cada plano.
     *
     * @return as linhas da view
     */
    public List<DesempenhoPlanoResposta> desempenhoPlanos() {
        return jdbcTemplate.query("SELECT * FROM public.vw_desempenho_planos",
                (rs, linha) -> DesempenhoPlanoResposta.de(rs));
    }
}
