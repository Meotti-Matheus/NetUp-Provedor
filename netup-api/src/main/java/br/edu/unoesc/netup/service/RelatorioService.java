package br.edu.unoesc.netup.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.unoesc.netup.dto.ChamadoPendenteResposta;
import br.edu.unoesc.netup.dto.ClientePlanoResposta;
import br.edu.unoesc.netup.dto.DesempenhoPlanoResposta;
import br.edu.unoesc.netup.dto.VencimentoProximoResposta;
import br.edu.unoesc.netup.repository.RelatorioRepository;
import br.edu.unoesc.netup.seguranca.ContextoBanco;
import br.edu.unoesc.netup.seguranca.UsuarioLogado;

/**
 * Relatórios da área do técnico.
 *
 * Cada método aplica o usuário no banco e confere se é técnico antes de ler a
 * view. As views têm security_invoker, então o RLS também vale nelas.
 *
 * @author Grupo NetUp
 */
@Service
public class RelatorioService {

    private final ContextoBanco contextoBanco;
    private final PerfilService perfilService;
    private final RelatorioRepository relatorioRepository;

    /**
     * Recebe o que precisa pelo construtor.
     *
     * @param contextoBanco       aplica as regras de acesso do banco
     * @param perfilService       confere se a conta é de técnico
     * @param relatorioRepository lê as views
     */
    public RelatorioService(ContextoBanco contextoBanco, PerfilService perfilService,
            RelatorioRepository relatorioRepository) {
        this.contextoBanco = contextoBanco;
        this.perfilService = perfilService;
        this.relatorioRepository = relatorioRepository;
    }

    /**
     * Relatório 1.
     *
     * @param usuario quem está logado
     * @return faturas vencendo nos próximos 10 dias
     */
    @Transactional(readOnly = true)
    public List<VencimentoProximoResposta> vencimentosProximos(UsuarioLogado usuario) {
        prepararTecnico(usuario);
        return relatorioRepository.vencimentosProximos();
    }

    /**
     * Relatório 2.
     *
     * @param usuario quem está logado
     * @return chamados pendentes dos últimos 30 dias
     */
    @Transactional(readOnly = true)
    public List<ChamadoPendenteResposta> chamadosPendentes(UsuarioLogado usuario) {
        prepararTecnico(usuario);
        return relatorioRepository.chamadosPendentes();
    }

    /**
     * Relatório 3.
     *
     * @param usuario quem está logado
     * @return clientes e seus planos
     */
    @Transactional(readOnly = true)
    public List<ClientePlanoResposta> clientesPlanos(UsuarioLogado usuario) {
        prepararTecnico(usuario);
        return relatorioRepository.clientesPlanos();
    }

    /**
     * Relatório 4.
     *
     * @param usuario quem está logado
     * @return desempenho de cada plano
     */
    @Transactional(readOnly = true)
    public List<DesempenhoPlanoResposta> desempenhoPlanos(UsuarioLogado usuario) {
        prepararTecnico(usuario);
        return relatorioRepository.desempenhoPlanos();
    }

    /**
     * Avisa o banco quem é o usuário e confere se ele é técnico.
     *
     * @param usuario quem está logado
     */
    private void prepararTecnico(UsuarioLogado usuario) {
        contextoBanco.aplicarUsuario(usuario.id());
        perfilService.exigirTecnico(usuario);
    }
}
