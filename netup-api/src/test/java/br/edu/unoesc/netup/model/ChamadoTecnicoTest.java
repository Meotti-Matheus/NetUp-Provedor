package br.edu.unoesc.netup.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import br.edu.unoesc.netup.excecao.RegraNegocioException;

/**
 * Testes do mudarStatus do chamado, que é o único jeito de trocar o status.
 *
 * Como a classe não tem setStatus (de propósito, pra ninguém pular a regra), o
 * teste usa o ReflectionTestUtils do Spring pra montar o chamado no status que
 * precisa. No sistema de verdade quem preenche isso é o Hibernate, vindo do banco.
 *
 * @author Grupo NetUp
 */
class ChamadoTecnicoTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 11, 25);

    /** Cria um chamado já num status, como se tivesse vindo do banco. */
    private ChamadoTecnico chamadoCom(StatusChamado status) {
        ChamadoTecnico chamado = new ChamadoTecnico();
        ReflectionTestUtils.setField(chamado, "status", status);
        ReflectionTestUtils.setField(chamado, "dataAbertura", HOJE.minusDays(3));
        return chamado;
    }

    @Test
    @DisplayName("Ao iniciar o atendimento o status muda e não tem data de fechamento")
    void iniciarAtendimento() {
        ChamadoTecnico chamado = chamadoCom(StatusChamado.ABERTO);

        chamado.mudarStatus(StatusChamado.EM_ANDAMENTO, HOJE);

        assertThat(chamado.getStatus()).isEqualTo(StatusChamado.EM_ANDAMENTO);
        assertThat(chamado.getDataFechamento()).isNull();
    }

    @Test
    @DisplayName("Ao encerrar grava a data de fechamento")
    void encerrarGravaData() {
        ChamadoTecnico chamado = chamadoCom(StatusChamado.EM_ANDAMENTO);

        chamado.mudarStatus(StatusChamado.FECHADO, HOJE);

        assertThat(chamado.getStatus()).isEqualTo(StatusChamado.FECHADO);
        assertThat(chamado.getDataFechamento()).isEqualTo(HOJE);
    }

    @Test
    @DisplayName("Ao reabrir apaga a data de fechamento")
    void reabrirApagaData() {
        ChamadoTecnico chamado = chamadoCom(StatusChamado.EM_ANDAMENTO);
        chamado.mudarStatus(StatusChamado.FECHADO, HOJE);

        chamado.mudarStatus(StatusChamado.ABERTO, HOJE);

        assertThat(chamado.getStatus()).isEqualTo(StatusChamado.ABERTO);
        assertThat(chamado.getDataFechamento()).isNull();
    }

    @Test
    @DisplayName("Mudança proibida dá erro de regra de negócio e não altera nada")
    void mudancaProibida() {
        ChamadoTecnico chamado = chamadoCom(StatusChamado.FECHADO);

        assertThatThrownBy(() -> chamado.mudarStatus(StatusChamado.EM_ANDAMENTO, HOJE))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Fechado")
                .hasMessageContaining("Em Andamento");
        assertThat(chamado.getStatus()).isEqualTo(StatusChamado.FECHADO);
    }
}
