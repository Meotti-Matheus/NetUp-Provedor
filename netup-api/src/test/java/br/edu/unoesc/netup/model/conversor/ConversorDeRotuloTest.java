package br.edu.unoesc.netup.model.conversor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.edu.unoesc.netup.model.StatusChamado;
import br.edu.unoesc.netup.model.StatusFatura;

/**
 * Testes do conversor que traduz o enum do Java pro texto gravado no banco e
 * de volta. Os conversores de cada enum herdam todo o código do ConversorDeRotulo,
 * então testar dois deles já mostra que a herança funciona.
 *
 * @author Grupo NetUp
 */
class ConversorDeRotuloTest {

    private final StatusChamadoConversor conversorChamado = new StatusChamadoConversor();
    private final StatusFaturaConversor conversorFatura = new StatusFaturaConversor();

    @Test
    @DisplayName("Enum vira o texto que vai pro banco")
    void enumViraTexto() {
        assertThat(conversorChamado.convertToDatabaseColumn(StatusChamado.EM_ANDAMENTO)).isEqualTo("Em Andamento");
        assertThat(conversorFatura.convertToDatabaseColumn(StatusFatura.PAGA)).isEqualTo("Paga");
    }

    @Test
    @DisplayName("Texto do banco volta a ser o enum")
    void textoViraEnum() {
        assertThat(conversorChamado.convertToEntityAttribute("Fechado")).isEqualTo(StatusChamado.FECHADO);
        assertThat(conversorFatura.convertToEntityAttribute("Pendente")).isEqualTo(StatusFatura.PENDENTE);
    }

    @Test
    @DisplayName("Valor vazio no banco continua vazio")
    void nuloContinuaNulo() {
        assertThat(conversorChamado.convertToDatabaseColumn(null)).isNull();
        assertThat(conversorChamado.convertToEntityAttribute(null)).isNull();
    }

    @Test
    @DisplayName("Texto desconhecido no banco dá erro em vez de virar qualquer coisa")
    void textoDesconhecidoDaErro() {
        assertThatThrownBy(() -> conversorChamado.convertToEntityAttribute("Perdido"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Perdido");
    }
}
