package br.edu.unoesc.netup.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

/**
 * Testes das validações (@NotBlank, @Size, @NotNull) do que o site manda pra API.
 * É o mesmo validador que o Spring usa quando o controller tem @Valid.
 *
 * @author Grupo NetUp
 */
class ValidacaoRequisicoesTest {

    private static ValidatorFactory fabrica;
    private static Validator validador;

    @BeforeAll
    static void criarValidador() {
        fabrica = Validation.buildDefaultValidatorFactory();
        validador = fabrica.getValidator();
    }

    @AfterAll
    static void fecharValidador() {
        fabrica.close();
    }

    /** Junta só as mensagens de erro, que é o que aparece no site. */
    private Set<String> mensagens(Object requisicao) {
        return validador.validate(requisicao).stream()
                .map(ConstraintViolation::getMessage)
                .collect(java.util.stream.Collectors.toSet());
    }

    @Test
    @DisplayName("Chamado preenchido certo passa sem erro")
    void chamadoValido() {
        assertThat(mensagens(new NovoChamadoRequisicao("Lentidão", "Internet lenta à noite"))).isEmpty();
    }

    @Test
    @DisplayName("Chamado sem tipo e sem descrição mostra as duas mensagens")
    void chamadoVazio() {
        assertThat(mensagens(new NovoChamadoRequisicao(" ", "")))
                .containsExactlyInAnyOrder("Escolha o tipo de problema.", "Descreva o problema.");
    }

    @Test
    @DisplayName("Descrição com mais de 500 caracteres é recusada")
    void descricaoGrandeDemais() {
        assertThat(mensagens(new NovoChamadoRequisicao("Outro", "a".repeat(501))))
                .containsExactly("A descrição pode ter no máximo 500 caracteres.");
    }

    @Test
    @DisplayName("Contrato sem plano e sem endereço é recusado")
    void contratoIncompleto() {
        assertThat(mensagens(new NovoContratoRequisicao(null, "", null)))
                .containsExactlyInAnyOrder("Escolha um plano.", "Informe o endereço de instalação.");
    }

    @Test
    @DisplayName("Contrato sem fidelidade é aceito (fidelidade é opcional)")
    void contratoSemFidelidade() {
        assertThat(mensagens(new NovoContratoRequisicao(1, "Rua A, 100 - Centro", null))).isEmpty();
    }

    @Test
    @DisplayName("Mudança de status em branco é recusada")
    void statusEmBranco() {
        assertThat(mensagens(new MudancaStatusRequisicao(""))).containsExactly("Informe o status novo.");
    }
}
