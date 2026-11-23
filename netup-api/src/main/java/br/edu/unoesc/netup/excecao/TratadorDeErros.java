package br.edu.unoesc.netup.excecao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import br.edu.unoesc.netup.dto.ErroResposta;

/**
 * Pega os erros que acontecem em qualquer controller e transforma numa resposta
 * JSON com uma mensagem que dá pra mostrar no site.
 *
 * @author Grupo NetUp
 */
@RestControllerAdvice
public class TratadorDeErros {

    private static final Logger LOG = LoggerFactory.getLogger(TratadorDeErros.class);

    /**
     * Erros do próprio sistema. Cada um já sabe o seu código HTTP.
     *
     * @param erro o erro que aconteceu
     * @return a resposta com o código e a mensagem
     */
    @ExceptionHandler(NetUpException.class)
    public ResponseEntity<ErroResposta> tratarErroDoSistema(NetUpException erro) {
        return ResponseEntity.status(erro.getStatus()).body(new ErroResposta(erro.getMessage()));
    }

    /**
     * Erros de validação, quando algum campo veio vazio ou grande demais.
     *
     * @param erro o erro de validação do Spring
     * @return resposta 400 com a mensagem do primeiro campo errado
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResposta> tratarValidacao(MethodArgumentNotValidException erro) {
        String mensagem = erro.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(campo -> campo.getDefaultMessage())
                .orElse("Dados inválidos.");
        return ResponseEntity.badRequest().body(new ErroResposta(mensagem));
    }

    /**
     * Quando o corpo do pedido nem é um JSON válido.
     *
     * @param erro o erro de leitura do Spring
     * @return resposta 400
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResposta> tratarJsonInvalido(HttpMessageNotReadableException erro) {
        return ResponseEntity.badRequest().body(new ErroResposta("Os dados enviados estão num formato inválido."));
    }

    /**
     * Qualquer outro erro que a gente não esperava. Mostra uma mensagem genérica pro
     * usuário e escreve o detalhe no log pra gente investigar.
     *
     * @param erro o erro inesperado
     * @return resposta 500
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResposta> tratarErroInesperado(Exception erro) {
        // erros do próprio Spring (rota que não existe, método errado...) já vêm com o código certo
        if (erro instanceof ErrorResponse respostaDoSpring) {
            return ResponseEntity.status(respostaDoSpring.getStatusCode())
                    .body(new ErroResposta("Não foi possível atender esse pedido."));
        }
        LOG.error("Erro inesperado na API", erro);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErroResposta("Aconteceu um erro no servidor. Tente de novo daqui a pouco."));
    }
}
