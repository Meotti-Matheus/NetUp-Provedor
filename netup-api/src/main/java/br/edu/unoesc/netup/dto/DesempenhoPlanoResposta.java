package br.edu.unoesc.netup.dto;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Uma linha do relatório 4 (view vw_desempenho_planos): quantos clientes ativos
 * e quanto cada plano fatura por mês.
 *
 * @param plano                   nome do plano
 * @param totalClientesAtivos     quantidade de contratos ativos
 * @param faturamentoMensalTotal  soma das mensalidades
 * @param velocidadeMediaDownload média do download em Mbps
 * @author Grupo NetUp
 */
public record DesempenhoPlanoResposta(
        String plano,
        Long totalClientesAtivos,
        BigDecimal faturamentoMensalTotal,
        BigDecimal velocidadeMediaDownload) {

    /**
     * Monta a linha a partir do resultado da consulta.
     *
     * @param rs a linha atual do resultado
     * @return a linha pronta pra virar JSON
     * @throws SQLException se alguma coluna não existir
     */
    public static DesempenhoPlanoResposta de(ResultSet rs) throws SQLException {
        return new DesempenhoPlanoResposta(
                rs.getString("plano"),
                rs.getLong("total_clientes_ativos"),
                rs.getBigDecimal("faturamento_mensal_total"),
                rs.getBigDecimal("velocidade_media_download"));
    }
}
