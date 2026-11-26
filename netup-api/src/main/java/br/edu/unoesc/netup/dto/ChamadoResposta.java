package br.edu.unoesc.netup.dto;

import java.time.LocalDate;

import br.edu.unoesc.netup.model.ChamadoTecnico;

/**
 * Um chamado técnico do jeito que aparece no site.
 *
 * @param id             número do chamado
 * @param tipoProblema   tipo do problema
 * @param descricao      o que o cliente escreveu
 * @param status         "Aberto", "Em Andamento" ou "Fechado"
 * @param dataAbertura   dia em que foi aberto
 * @param dataFechamento dia em que foi fechado ou null
 * @param tecnico        nome do técnico responsável
 * @author Grupo NetUp
 */
public record ChamadoResposta(
        Integer id,
        String tipoProblema,
        String descricao,
        String status,
        LocalDate dataAbertura,
        LocalDate dataFechamento,
        String tecnico) {

    /**
     * Monta a resposta a partir do chamado do banco.
     *
     * @param chamado o chamado
     * @return os dados prontos pra virar JSON
     */
    public static ChamadoResposta de(ChamadoTecnico chamado) {
        return new ChamadoResposta(
                chamado.getId(),
                chamado.getTipoProblema(),
                chamado.getDescricao(),
                chamado.getStatus().getRotulo(),
                chamado.getDataAbertura(),
                chamado.getDataFechamento(),
                chamado.getTecnico().getNome());
    }
}
