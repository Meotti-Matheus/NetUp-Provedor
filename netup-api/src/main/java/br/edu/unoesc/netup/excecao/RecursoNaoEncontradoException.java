package br.edu.unoesc.netup.excecao;

import org.springframework.http.HttpStatus;

/**
 * Erro pra quando a coisa que pediram não existe, tipo um chamado que não está no banco.
 *
 * @author Grupo NetUp
 */
public class RecursoNaoEncontradoException extends NetUpException {

    private static final long serialVersionUID = 1L;

    /**
     * Cria o erro com a mensagem pro usuário.
     *
     * @param mensagem explicação do que aconteceu
     */
    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }

    /**
     * Não encontrado vira o código 404.
     *
     * @return NOT_FOUND
     */
    @Override
    public HttpStatus getStatus() {
        return HttpStatus.NOT_FOUND;
    }
}
