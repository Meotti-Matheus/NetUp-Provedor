package br.edu.unoesc.netup.excecao;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.SQLException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import br.edu.unoesc.netup.dto.ErroResposta;

/**
 * Testes de como os erros viram resposta pro site.
 *
 * @author Grupo NetUp
 */
class TratadorDeErrosTest {

    private final TratadorDeErros tratador = new TratadorDeErros();

    @Test
    @DisplayName("Cada exceção do sistema devolve o seu próprio código HTTP (polimorfismo)")
    void cadaExcecaoComSeuCodigo() {
        assertThat(tratador.tratarErroDoSistema(new RecursoNaoEncontradoException("x")).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(tratador.tratarErroDoSistema(new AcessoNegadoException("x")).getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(tratador.tratarErroDoSistema(new RegraNegocioException("x")).getStatusCode())
                .isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
    }

    @Test
    @DisplayName("Erro levantado pela procedure vira 422 só com a nossa mensagem")
    void erroDaProcedureViraMensagemLimpa() {
        SQLException doBanco = new SQLException(
                "ERROR: Você já tem um plano ativo.\n  Where: PL/pgSQL function sp_contratar_plano", "P0001");

        ResponseEntity<ErroResposta> resposta = tratador.tratarErroDoBanco(
                new DataIntegrityViolationException("falhou", doBanco));

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        assertThat(resposta.getBody().mensagem()).isEqualTo("Você já tem um plano ativo.");
    }

    @Test
    @DisplayName("Outro erro de banco vira 500 e não mostra detalhe interno pro usuário")
    void outroErroDeBancoVira500() {
        SQLException doBanco = new SQLException("ERROR: relation \"xyz\" does not exist", "42P01");

        ResponseEntity<ErroResposta> resposta = tratador.tratarErroDoBanco(
                new DataIntegrityViolationException("falhou", doBanco));

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(resposta.getBody().mensagem()).doesNotContain("xyz");
    }
}
