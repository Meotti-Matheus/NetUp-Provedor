package br.edu.unoesc.netup.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * O que o site manda quando o cliente contrata um plano.
 *
 * Quem é o cliente, a data e o status não vêm daqui, quem decide é o banco.
 * A fidelidade pode vir vazia, que quer dizer sem fidelidade.
 *
 * @param idPlano    número do plano escolhido
 * @param endereco   endereço onde a internet vai ser instalada
 * @param fidelidade "12 meses", "24 meses" ou vazio
 * @author Grupo NetUp
 */
public record NovoContratoRequisicao(
        @NotNull(message = "Escolha um plano.")
        Integer idPlano,

        @NotBlank(message = "Informe o endereço de instalação.")
        @Size(max = 200, message = "O endereço pode ter no máximo 200 caracteres.")
        String endereco,

        @Size(max = 10, message = "Fidelidade inválida.")
        String fidelidade) {
}
