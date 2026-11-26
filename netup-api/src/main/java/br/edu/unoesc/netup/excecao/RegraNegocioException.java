package br.edu.unoesc.netup.excecao;

import org.springframework.http.HttpStatus;

/**
 * Erro pra quando o pedido quebra alguma regra do negócio, tipo tentar fechar um chamado que já está fechado.
 *
 * @author Grupo NetUp
 */
public class RegraNegocioException extends NetUpException {

    private static final long serialVersionUID = 1L;

    /**
     * Cria o erro com a mensagem pro usuário.
     *
     * @param mensagem explicação do que aconteceu
     */
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }

    /**
     * Regra quebrada vira o código 422.
     *
     * @return UNPROCESSABLE_ENTITY
     */
    @Override
    public HttpStatus getStatus() {
        return HttpStatus.UNPROCESSABLE_ENTITY;
    }
}
