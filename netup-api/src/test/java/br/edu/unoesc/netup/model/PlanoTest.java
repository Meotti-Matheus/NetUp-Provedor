package br.edu.unoesc.netup.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Testes da conta da barrinha de velocidade que aparece nos planos do site.
 *
 * @author Grupo NetUp
 */
class PlanoTest {

    private Plano planoCom(int download) {
        Plano plano = new Plano();
        ReflectionTestUtils.setField(plano, "velocidadeDownload", download);
        return plano;
    }

    @Test
    @DisplayName("500 Mega comparado com 1000 Mega dá 50%")
    void metadeDaVelocidade() {
        assertThat(planoCom(500).percentualDaVelocidade(1000)).isEqualTo(50);
    }

    @Test
    @DisplayName("O plano mais rápido fica com a barra cheia")
    void planoMaisRapidoDa100() {
        assertThat(planoCom(1000).percentualDaVelocidade(1000)).isEqualTo(100);
    }

    @Test
    @DisplayName("A barra nunca passa de 100%")
    void nuncaPassaDe100() {
        assertThat(planoCom(2000).percentualDaVelocidade(1000)).isEqualTo(100);
    }

    @Test
    @DisplayName("Velocidade de referência zero dá erro em vez de dividir por zero")
    void referenciaZeroDaErro() {
        assertThatThrownBy(() -> planoCom(500).percentualDaVelocidade(0))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
