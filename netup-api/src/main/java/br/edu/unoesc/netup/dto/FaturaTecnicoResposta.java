package br.edu.unoesc.netup.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import br.edu.unoesc.netup.model.Fatura;

/**
 * Uma fatura do jeito que aparece na tela do técnico, com o nome do cliente e
 * do plano junto, pra ele saber de quem é.
 *
 * @param id             número da fatura
 * @param cliente        nome do cliente
 * @param plano          nome do plano
 * @param valor          valor da fatura
 * @param dataVencimento dia do vencimento
 * @param dataPagamento  dia em que foi paga ou null
 * @param situacao       "Pendente", "Atrasada" ou "Paga"
 * @author Grupo NetUp
 */
public record FaturaTecnicoResposta(
        Integer id,
        String cliente,
        String plano,
        BigDecimal valor,
        LocalDate dataVencimento,
        LocalDate dataPagamento,
        String situacao) {

    /**
     * Monta a resposta a partir da fatura do banco.
     *
     * @param fatura a fatura
     * @param hoje   a data de hoje, pra saber se está atrasada
     * @return os dados prontos pra virar JSON
     */
    public static FaturaTecnicoResposta de(Fatura fatura, LocalDate hoje) {
        return new FaturaTecnicoResposta(
                fatura.getId(),
                fatura.getContrato().getCliente().getNome(),
                fatura.getContrato().getPlano().getNome(),
                fatura.getValor(),
                fatura.getDataVencimento(),
                fatura.getDataPagamento(),
                fatura.situacaoEm(hoje).getRotulo());
    }
}
