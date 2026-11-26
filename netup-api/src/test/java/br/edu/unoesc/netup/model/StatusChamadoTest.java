package br.edu.unoesc.netup.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Testes das regras de mudança de status do chamado.
 *
 * Aqui dá pra ver o polimorfismo funcionando: cada constante do enum responde
 * diferente pro mesmo método podeMudarPara.
 *
 * @author Grupo NetUp
 */
class StatusChamadoTest {

    @Test
    @DisplayName("Chamado aberto pode ir pra em andamento ou fechado, mas não continuar aberto")
    void abertoPodeIrParaAndamentoOuFechado() {
        assertThat(StatusChamado.ABERTO.podeMudarPara(StatusChamado.EM_ANDAMENTO)).isTrue();
        assertThat(StatusChamado.ABERTO.podeMudarPara(StatusChamado.FECHADO)).isTrue();
        assertThat(StatusChamado.ABERTO.podeMudarPara(StatusChamado.ABERTO)).isFalse();
    }

    @Test
    @DisplayName("Chamado em andamento só pode ser fechado")
    void emAndamentoSoPodeFechar() {
        assertThat(StatusChamado.EM_ANDAMENTO.proximosPossiveis()).containsExactly(StatusChamado.FECHADO);
    }

    @Test
    @DisplayName("Chamado fechado só pode ser reaberto")
    void fechadoSoPodeReabrir() {
        assertThat(StatusChamado.FECHADO.proximosPossiveis()).containsExactly(StatusChamado.ABERTO);
    }

    @Test
    @DisplayName("deRotulo acha o status pelo texto que aparece na tela")
    void deRotuloAchaPeloTexto() {
        assertThat(StatusChamado.deRotulo("Em Andamento")).isEqualTo(StatusChamado.EM_ANDAMENTO);
        assertThat(StatusChamado.deRotulo("Fechado")).isEqualTo(StatusChamado.FECHADO);
    }

    @Test
    @DisplayName("deRotulo recusa um texto que não é status")
    void deRotuloRecusaTextoInvalido() {
        assertThatThrownBy(() -> StatusChamado.deRotulo("Cancelado"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
