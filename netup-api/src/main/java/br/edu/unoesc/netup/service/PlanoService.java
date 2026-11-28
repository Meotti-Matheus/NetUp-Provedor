package br.edu.unoesc.netup.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.unoesc.netup.dto.PlanoResposta;
import br.edu.unoesc.netup.model.Plano;
import br.edu.unoesc.netup.repository.PlanoRepository;
import br.edu.unoesc.netup.seguranca.ContextoBanco;

/**
 * Regras dos planos de internet.
 *
 * @author Grupo NetUp
 */
@Service
public class PlanoService {

    private final PlanoRepository planoRepository;
    private final ContextoBanco contextoBanco;

    /**
     * Recebe o que precisa pelo construtor.
     *
     * @param planoRepository acesso à tabela de planos
     * @param contextoBanco   quem aplica as regras de acesso do banco (RLS)
     */
    public PlanoService(PlanoRepository planoRepository, ContextoBanco contextoBanco) {
        this.planoRepository = planoRepository;
        this.contextoBanco = contextoBanco;
    }

    /**
     * Lista os planos pra página inicial, que é aberta pra qualquer um.
     *
     * Roda como visitante (anon), então o banco só mostra o que a policy
     * "todos veem os planos" deixa. A barra de cada plano é calculada em cima do
     * plano mais rápido.
     *
     * @return os planos do mais barato pro mais caro
     */
    @Transactional(readOnly = true)
    public List<PlanoResposta> listarPlanos() {
        contextoBanco.aplicarVisitante();

        List<Plano> planos = planoRepository.findAllByOrderByValorMensalAsc();

        // descobre qual é o download mais alto pra usar de 100% na barra
        int maisRapido = planos.stream()
                .mapToInt(Plano::getVelocidadeDownload)
                .max()
                .orElse(1);

        return planos.stream()
                .map(plano -> PlanoResposta.de(plano, maisRapido))
                .toList();
    }
}
