package br.edu.unoesc.netup.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * O que o site manda quando o cliente abre um chamado.
 *
 * Só vem o problema. Quem é o cliente, qual técnico, status e data não vêm do
 * site, quem decide isso é o servidor e o banco, assim ninguém consegue trapacear
 * mexendo no JavaScript.
 *
 * @param tipoProblema tipo do problema escolhido na lista
 * @param descricao    explicação escrita pelo cliente
 * @author Grupo NetUp
 */
public record NovoChamadoRequisicao(
        @NotBlank(message = "Escolha o tipo de problema.")
        @Size(max = 100, message = "O tipo de problema pode ter no máximo 100 caracteres.")
        String tipoProblema,

        @NotBlank(message = "Descreva o problema.")
        @Size(max = 500, message = "A descrição pode ter no máximo 500 caracteres.")
        String descricao) {
}
