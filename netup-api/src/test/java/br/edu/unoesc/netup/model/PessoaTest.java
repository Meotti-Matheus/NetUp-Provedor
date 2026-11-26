package br.edu.unoesc.netup.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Testes da herança Pessoa, Cliente e Tecnico.
 *
 * As duas variáveis são do tipo Pessoa, mas cada uma responde o getTipo do jeito
 * da sua classe, que é o polimorfismo que o UsuarioService usa no /api/me.
 *
 * @author Grupo NetUp
 */
class PessoaTest {

    @Test
    @DisplayName("Cliente e técnico respondem o tipo de jeitos diferentes")
    void polimorfismoDoTipo() {
        Pessoa cliente = new Cliente();
        Pessoa tecnico = new Tecnico();

        assertThat(cliente.getTipo()).isEqualTo("Cliente");
        assertThat(tecnico.getTipo()).isNotEqualTo(cliente.getTipo());
    }

    @Test
    @DisplayName("Documento com 14 números é CNPJ (pessoa jurídica)")
    void cnpjEhPessoaJuridica() {
        Cliente cliente = new Cliente();
        ReflectionTestUtils.setField(cliente, "cpfCnpj", "12345678000199");

        assertThat(cliente.isPessoaJuridica()).isTrue();
    }

    @Test
    @DisplayName("Documento com 11 números é CPF (pessoa física)")
    void cpfEhPessoaFisica() {
        Cliente cliente = new Cliente();
        ReflectionTestUtils.setField(cliente, "cpfCnpj", "12345678901");

        assertThat(cliente.isPessoaJuridica()).isFalse();
    }
}
