package br.edu.unoesc.netup.excecao;

import java.sql.SQLException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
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

    /** Código que o PostgreSQL usa quando o erro veio de um RAISE EXCEPTION nosso. */
    private static final String ERRO_LEVANTADO_NO_BANCO = "P0001";

    /**
     * Erros vindos do banco.
     *
     * As procedures sp_contratar_plano e sp_registrar_pagamento avisam que algo
     * não pode com RAISE EXCEPTION, tipo "Você já tem um plano ativo.". Esses erros
     * chegam aqui com o código P0001, e aí a mensagem é nossa e pode ir pro site
     * como erro de regra (422). Qualquer outro erro de banco é inesperado e vira 500.
     *
     * @param erro o erro que aconteceu
     * @return a resposta com o código e a mensagem
     */
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErroResposta> tratarErroDoBanco(DataAccessException erro) {
        Throwable causa = erro;
        while (causa != null) {
            if (causa instanceof SQLException sql && ERRO_LEVANTADO_NO_BANCO.equals(sql.getSQLState())) {
                return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                        .body(new ErroResposta(limparMensagemDoBanco(sql.getMessage())));
            }
            causa = causa.getCause();
        }
        return tratarErroInesperado(erro);
    }

    /**
     * O PostgreSQL manda a mensagem assim: "ERROR: Você já tem um plano ativo." e
     * depois umas linhas dizendo onde foi o erro. Aqui fica só a primeira linha e
     * sem o "ERROR:" da frente.
     *
     * @param mensagem a mensagem completa do banco
     * @return só o texto que escrevemos no RAISE EXCEPTION
     */
    private String limparMensagemDoBanco(String mensagem) {
        String primeiraLinha = mensagem.lines().findFirst().orElse("").trim();
        return primeiraLinha.replaceFirst("^[A-ZÇÃÉ]+:\\s*", "");
    }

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
