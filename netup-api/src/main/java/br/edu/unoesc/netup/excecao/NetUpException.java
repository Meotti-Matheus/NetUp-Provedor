package br.edu.unoesc.netup.excecao;

import org.springframework.http.HttpStatus;

/**
 * Classe mãe dos erros "esperados" do sistema, aqueles que a gente sabe que podem
 * acontecer e quer mostrar uma mensagem certinha pra pessoa.
 *
 * Cada filha diz qual código HTTP combina com ela (polimorfismo no getStatus), e
 * o TratadorDeErros só chama esse método sem precisar saber qual erro é.
 *
 * @author Grupo NetUp
 */
public abstract class NetUpException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Cria o erro com a mensagem que vai aparecer pro usuário.
     *
     * @param mensagem explicação do que deu errado
     */
    protected NetUpException(String mensagem) {
        super(mensagem);
    }

    /**
     * Código HTTP que a API devolve pra esse tipo de erro.
     *
     * @return o status HTTP
     */
    public abstract HttpStatus getStatus();
}
