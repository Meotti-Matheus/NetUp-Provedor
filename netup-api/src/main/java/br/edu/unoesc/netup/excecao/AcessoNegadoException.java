package br.edu.unoesc.netup.excecao;

import org.springframework.http.HttpStatus;

/**
 * Erro pra quando a pessoa está logada mas não tem permissão, tipo um cliente tentando usar uma rota de técnico.
 *
 * @author Grupo NetUp
 */
public class AcessoNegadoException extends NetUpException {

    private static final long serialVersionUID = 1L;

    /**
     * Cria o erro com a mensagem pro usuário.
     *
     * @param mensagem explicação do que aconteceu
     */
    public AcessoNegadoException(String mensagem) {
        super(mensagem);
    }

    /**
     * Sem permissão vira o código 403.
     *
     * @return FORBIDDEN
     */
    @Override
    public HttpStatus getStatus() {
        return HttpStatus.FORBIDDEN;
    }
}
