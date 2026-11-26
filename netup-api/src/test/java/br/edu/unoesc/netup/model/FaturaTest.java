package br.edu.unoesc.netup.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Testes da situação da fatura. No banco só existe Pendente e Paga, o Atrasada
 * é calculado pelo Java comparando o vencimento com a data de hoje.
 *
 * @author Grupo NetUp
 */
class FaturaTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 11, 25);

    private Fatura fatura(StatusFatura status, LocalDate vencimento) {
        Fatura fatura = new Fatura();
        ReflectionTestUtils.setField(fatura, "status", status);
        ReflectionTestUtils.setField(fatura, "dataVencimento", vencimento);
        return fatura;
    }

    @Test
    @DisplayName("Fatura paga é sempre Paga, mesmo vencida")
    void pagaContinuaPaga() {
        assertThat(fatura(StatusFatura.PAGA, HOJE.minusDays(40)).situacaoEm(HOJE)).isEqualTo(SituacaoFatura.PAGA);
    }

    @Test
    @DisplayName("Fatura pendente com vencimento no passado fica Atrasada")
    void pendenteVencidaFicaAtrasada() {
        assertThat(fatura(StatusFatura.PENDENTE, HOJE.minusDays(1)).situacaoEm(HOJE)).isEqualTo(SituacaoFatura.ATRASADA);
    }

    @Test
    @DisplayName("Fatura que vence hoje ainda não está atrasada")
    void venceHojeAindaPendente() {
        assertThat(fatura(StatusFatura.PENDENTE, HOJE).situacaoEm(HOJE)).isEqualTo(SituacaoFatura.PENDENTE);
    }

    @Test
    @DisplayName("Fatura pendente com vencimento no futuro fica Pendente")
    void pendenteNoFuturo() {
        assertThat(fatura(StatusFatura.PENDENTE, HOJE.plusDays(10)).situacaoEm(HOJE)).isEqualTo(SituacaoFatura.PENDENTE);
    }
}
