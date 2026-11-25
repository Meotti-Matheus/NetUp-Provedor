package br.edu.unoesc.netup.dto;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Uma linha do relatório 2 (view vw_chamados_pendentes): chamados abertos ou em
 * andamento dos últimos 30 dias.
 *
 * @param numeroChamado      número do chamado
 * @param cliente            nome do cliente
 * @param endereco           endereço do contrato ativo, pode vir null
 * @param tipoProblema       tipo do problema
 * @param status             "Aberto" ou "Em Andamento"
 * @param tecnicoResponsavel nome do técnico
 * @param dataAbertura       dia em que foi aberto
 * @author Grupo NetUp
 */
public record ChamadoPendenteResposta(
        Integer numeroChamado,
        String cliente,
        String endereco,
        String tipoProblema,
        String status,
        String tecnicoResponsavel,
        LocalDate dataAbertura) {

    /**
     * Monta a linha a partir do resultado da consulta.
     *
     * @param rs a linha atual do resultado
     * @return a linha pronta pra virar JSON
     * @throws SQLException se alguma coluna não existir
     */
    public static ChamadoPendenteResposta de(ResultSet rs) throws SQLException {
        return new ChamadoPendenteResposta(
                rs.getInt("numero_chamado"),
                rs.getString("cliente"),
                rs.getString("endereco"),
                rs.getString("tipo_problema"),
                rs.getString("status"),
                rs.getString("tecnico_responsavel"),
                rs.getObject("data_abertura", LocalDate.class));
    }
}
