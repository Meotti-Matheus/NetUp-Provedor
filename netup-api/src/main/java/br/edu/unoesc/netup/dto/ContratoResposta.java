package br.edu.unoesc.netup.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import br.edu.unoesc.netup.model.Contrato;
import br.edu.unoesc.netup.model.Plano;

/**
 * Dados do contrato que aparecem no "Seu plano" da área do cliente.
 *
 * @param status             situação do contrato, tipo "Ativo"
 * @param dataInicio         dia em que começou
 * @param fidelidade         período de fidelidade ou null
 * @param enderecoInstalacao endereço onde foi instalado
 * @param plano              nome do plano
 * @param velocidadeDownload download em Mbps
 * @param velocidadeUpload   upload em Mbps
 * @param valorMensal        mensalidade em reais
 * @author Grupo NetUp
 */
public record ContratoResposta(
        String status,
        LocalDate dataInicio,
        String fidelidade,
        String enderecoInstalacao,
        String plano,
        Integer velocidadeDownload,
        Integer velocidadeUpload,
        BigDecimal valorMensal) {

    /**
     * Monta a resposta a partir do contrato do banco.
     *
     * @param contrato o contrato
     * @return os dados prontos pra virar JSON
     */
    public static ContratoResposta de(Contrato contrato) {
        Plano plano = contrato.getPlano();
        return new ContratoResposta(
                contrato.getStatus().getRotulo(),
                contrato.getDataInicio(),
                contrato.getFidelidade(),
                contrato.getEnderecoInstalacao(),
                plano.getNome(),
                plano.getVelocidadeDownload(),
                plano.getVelocidadeUpload(),
                plano.getValorMensal());
    }
}
