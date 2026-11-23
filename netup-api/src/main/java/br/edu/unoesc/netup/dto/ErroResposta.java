package br.edu.unoesc.netup.dto;

/**
 * Formato das respostas de erro da API, só com a mensagem pro usuário.
 *
 * @param mensagem explicação do erro
 * @author Grupo NetUp
 */
public record ErroResposta(String mensagem) {
}
