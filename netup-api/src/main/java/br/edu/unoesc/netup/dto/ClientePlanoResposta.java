package br.edu.unoesc.netup.dto;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Uma linha do relatório 3 (view vw_clientes_planos): cada contrato com o
 * cliente e o plano.
 *
 * @param cliente            nome do cliente
 * @param cpfCnpj            documento do cliente
 * @param enderecoInstalacao endereço de instalação
 * @param status             status do contrato
 * @param plano              nome do plano
 * @param velocidadeDownload download em Mbps
 * @param velocidadeUpload   upload em Mbps
 * @param valorMensal        valor por mês
 * @author Grupo NetUp
 */
public record ClientePlanoResposta(
        String cliente,
        String cpfCnpj,
        String enderecoInstalacao,
        String status,
        String plano,
        Integer velocidadeDownload,
        Integer velocidadeUpload,
        BigDecimal valorMensal) {

    /**
     * Monta a linha a partir do resultado da consulta.
     *
     * @param rs a linha atual do resultado
     * @return a linha pronta pra virar JSON
     * @throws SQLException se alguma coluna não existir
     */
    public static ClientePlanoResposta de(ResultSet rs) throws SQLException {
        return new ClientePlanoResposta(
                rs.getString("cliente"),
                rs.getString("cpf_cnpj"),
                rs.getString("endereco_instalacao"),
                rs.getString("status"),
                rs.getString("plano"),
                rs.getInt("velocidade_download"),
                rs.getInt("velocidade_upload"),
                rs.getBigDecimal("valor_mensal"));
    }
}
