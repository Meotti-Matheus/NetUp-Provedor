package br.edu.unoesc.netup.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * O que o site manda quando o técnico clica num botão de status.
 *
 * Vem só o status novo escrito igual aparece na tela, tipo "Em Andamento".
 * Se pode ou não mudar quem decide é o servidor.
 *
 * @param status o status novo
 * @author Grupo NetUp
 */
public record MudancaStatusRequisicao(
        @NotBlank(message = "Informe o status novo.")
        String status) {
}
