package br.edu.unoesc.netup.dto;

import java.time.LocalDate;
import java.util.List;

import br.edu.unoesc.netup.model.ChamadoTecnico;
import br.edu.unoesc.netup.model.StatusChamado;

/**
 * Um chamado do jeito que aparece na tela do técnico.
 *
 * É parecido com o ChamadoResposta do cliente, mas tem o nome do cliente e mais
 * duas informações pra montar os botões: se o chamado é do técnico logado e pra
 * quais status ele pode ir. Assim o site não precisa saber a regra, ele só
 * desenha os botões que o servidor mandou.
 *
 * @param id              número do chamado
 * @param tipoProblema    tipo do problema
 * @param descricao       o que o cliente escreveu
 * @param status          status atual
 * @param dataAbertura    dia em que foi aberto
 * @param dataFechamento  dia em que foi fechado ou null
 * @param cliente         nome do cliente
 * @param tecnico         nome do técnico responsável
 * @param meu             true se o chamado é do técnico logado
 * @param acoesPermitidas status pra onde dá pra mudar (vazio se não for dele)
 * @author Grupo NetUp
 */
public record ChamadoTecnicoResposta(
        Integer id,
        String tipoProblema,
        String descricao,
        String status,
        LocalDate dataAbertura,
        LocalDate dataFechamento,
        String cliente,
        String tecnico,
        boolean meu,
        List<String> acoesPermitidas) {

    /**
     * Monta a resposta a partir do chamado do banco.
     *
     * @param chamado   o chamado
     * @param idTecnico id do técnico que está logado
     * @return os dados prontos pra virar JSON
     */
    public static ChamadoTecnicoResposta de(ChamadoTecnico chamado, Integer idTecnico) {
        boolean meu = chamado.getTecnico().getId().equals(idTecnico);

        // se o chamado é de outro técnico não tem botão nenhum, só dá pra olhar
        List<String> acoes = meu
                ? chamado.getStatus().proximosPossiveis().stream().map(StatusChamado::getRotulo).toList()
                : List.of();

        return new ChamadoTecnicoResposta(
                chamado.getId(),
                chamado.getTipoProblema(),
                chamado.getDescricao(),
                chamado.getStatus().getRotulo(),
                chamado.getDataAbertura(),
                chamado.getDataFechamento(),
                chamado.getCliente().getNome(),
                chamado.getTecnico().getNome(),
                meu,
                acoes);
    }
}
