package br.edu.unoesc.netup.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.unoesc.netup.dto.ChamadoPendenteResposta;
import br.edu.unoesc.netup.dto.ClientePlanoResposta;
import br.edu.unoesc.netup.dto.DesempenhoPlanoResposta;
import br.edu.unoesc.netup.dto.VencimentoProximoResposta;
import br.edu.unoesc.netup.seguranca.UsuarioLogado;
import br.edu.unoesc.netup.service.RelatorioService;

/**
 * Rotas dos relatórios. Só pra conta de técnico.
 *
 * @author Grupo NetUp
 */
@RestController
@RequestMapping("/api/tecnico/relatorios")
public class RelatorioController {

    private final RelatorioService relatorioService;

    /**
     * Recebe o serviço de relatórios pelo construtor.
     *
     * @param relatorioService onde ficam as regras dos relatórios
     */
    public RelatorioController(RelatorioService relatorioService) {
        this.relatorioService = relatorioService;
    }

    /**
     * Relatório 1, faturas vencendo nos próximos 10 dias.
     *
     * @param token token de quem está logado
     * @return as linhas do relatório
     */
    @GetMapping("/vencimentos")
    public List<VencimentoProximoResposta> vencimentos(@AuthenticationPrincipal Jwt token) {
        return relatorioService.vencimentosProximos(UsuarioLogado.de(token));
    }

    /**
     * Relatório 2, chamados pendentes dos últimos 30 dias.
     *
     * @param token token de quem está logado
     * @return as linhas do relatório
     */
    @GetMapping("/chamados-pendentes")
    public List<ChamadoPendenteResposta> chamadosPendentes(@AuthenticationPrincipal Jwt token) {
        return relatorioService.chamadosPendentes(UsuarioLogado.de(token));
    }

    /**
     * Relatório 3, clientes e seus planos.
     *
     * @param token token de quem está logado
     * @return as linhas do relatório
     */
    @GetMapping("/clientes-planos")
    public List<ClientePlanoResposta> clientesPlanos(@AuthenticationPrincipal Jwt token) {
        return relatorioService.clientesPlanos(UsuarioLogado.de(token));
    }

    /**
     * Relatório 4, desempenho de cada plano.
     *
     * @param token token de quem está logado
     * @return as linhas do relatório
     */
    @GetMapping("/desempenho-planos")
    public List<DesempenhoPlanoResposta> desempenhoPlanos(@AuthenticationPrincipal Jwt token) {
        return relatorioService.desempenhoPlanos(UsuarioLogado.de(token));
    }
}
