package br.edu.unoesc.netup.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import br.edu.unoesc.netup.model.Fatura;

/**
 * Uma linha da tabela de faturas do cliente.
 *
 * @param id             número da fatura
 * @param dataVencimento dia do vencimento
 * @param dataPagamento  dia do pagamento ou null
 * @param valor          valor em reais
 * @param situacao       "Paga", "Pendente" ou "Atrasada", já calculada pelo Java
 * @author Grupo NetUp
 */
public record FaturaResposta(
        Integer id,
        LocalDate dataVencimento,
        LocalDate dataPagamento,
        BigDecimal valor,
        String situacao) {

    /**
     * Monta a resposta já com a situação calculada pra data de hoje.
     *
     * @param fatura a fatura do banco
     * @param hoje   a data de hoje
     * @return os dados prontos pra virar JSON
     */
    public static FaturaResposta de(Fatura fatura, LocalDate hoje) {
        return new FaturaResposta(
                fatura.getId(),
                fatura.getDataVencimento(),
                fatura.getDataPagamento(),
                fatura.getValor(),
                fatura.situacaoEm(hoje).getRotulo());
    }
}
