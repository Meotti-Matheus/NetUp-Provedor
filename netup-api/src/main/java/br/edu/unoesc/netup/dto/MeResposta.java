package br.edu.unoesc.netup.dto;

/**
 * O que a rota /api/me devolve sobre quem está logado.
 *
 * @param tipo         "cliente" ou "tecnico", que é o que o site usa pra decidir o que mostrar
 * @param nome         nome da pessoa
 * @param apresentacao texto pronto tipo "Cliente: Maria Souza"
 * @author Grupo NetUp
 */
public record MeResposta(String tipo, String nome, String apresentacao) {
}
