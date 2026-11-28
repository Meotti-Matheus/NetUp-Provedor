package br.edu.unoesc.netup.dto;

import java.math.BigDecimal;

import br.edu.unoesc.netup.model.Plano;

/**
 * O que a API devolve de cada plano, em JSON.
 *
 * A gente não devolve a entidade Plano direto, porque assim escolhemos certinho
 * o que vai pro navegador. Isso é o que chamam de DTO. Usamos record porque é uma
 * classe que não muda depois de criada e o Java já cria o construtor e os get sozinho.
 *
 * @param id                 id do plano
 * @param nome               nome do plano
 * @param velocidadeDownload download em Mbps
 * @param velocidadeUpload   upload em Mbps
 * @param valorMensal        mensalidade em reais
 * @param provedor           nome do provedor
 * @param percentualBarra    tamanho da barra de velocidade no site, de 0 a 100
 * @author Grupo NetUp
 */
public record PlanoResposta(
        Integer id,
        String nome,
        Integer velocidadeDownload,
        Integer velocidadeUpload,
        BigDecimal valorMensal,
        String provedor,
        int percentualBarra) {

    /**
     * Transforma um Plano do banco no formato que a API devolve.
     *
     * @param plano                plano que veio do banco
     * @param velocidadeMaisRapida download do plano mais rápido, em Mbps
     * @return o plano pronto pra virar JSON
     */
    public static PlanoResposta de(Plano plano, int velocidadeMaisRapida) {
        return new PlanoResposta(
                plano.getId(),
                plano.getNome(),
                plano.getVelocidadeDownload(),
                plano.getVelocidadeUpload(),
                plano.getValorMensal(),
                plano.getProvedor().getRazaoSocial(),
                plano.percentualDaVelocidade(velocidadeMaisRapida));
    }
}
