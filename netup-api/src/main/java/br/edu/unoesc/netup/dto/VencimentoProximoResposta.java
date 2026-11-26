package br.edu.unoesc.netup.dto;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Uma linha do relatório 1 (view vw_vencimentos_proximos): faturas de contratos
 * ativos que vencem nos próximos 10 dias.
 *
 * @param fatura            número da fatura
 * @param cliente           nome do cliente
 * @param cpfCnpj           documento do cliente
 * @param endereco          endereço de instalação
 * @param plano             nome do plano
 * @param velocidadeConexao velocidade de download, tipo "500 Mbps"
 * @param valor             valor da fatura
 * @param dataVencimento    dia do vencimento
 * @author Grupo NetUp
 */
public record VencimentoProximoResposta(
        Integer fatura,
        String cliente,
        String cpfCnpj,
        String endereco,
        String plano,
        String velocidadeConexao,
        BigDecimal valor,
        LocalDate dataVencimento) {

    /**
     * Monta a linha a partir do resultado da consulta. Os nomes entre aspas são
     * os nomes das colunas da view.
     *
     * @param rs a linha atual do resultado
     * @return a linha pronta pra virar JSON
     * @throws SQLException se alguma coluna não existir
     */
    public static VencimentoProximoResposta de(ResultSet rs) throws SQLException {
        return new VencimentoProximoResposta(
                rs.getInt("fatura"),
                rs.getString("cliente"),
                rs.getString("cpf_cnpj"),
                rs.getString("endereco"),
                rs.getString("plano"),
                rs.getString("velocidade_conexao"),
                rs.getBigDecimal("valor"),
                rs.getObject("data_vencimento", LocalDate.class));
    }
}
