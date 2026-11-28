package br.edu.unoesc.netup.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Cliente da NetUp, ligado à tabela cliente.
 *
 * Ele herda de Pessoa o id, nome, telefone e e-mail, e só acrescenta o CPF ou
 * CNPJ, que fica salvo só com os números.
 *
 * @author Grupo NetUp
 */
@Entity
@Table(name = "cliente")
public class Cliente extends Pessoa {

    @Column(name = "cpf_cnpj", nullable = false, unique = true, length = 18)
    private String cpfCnpj;

    /**
     * Construtor que o JPA precisa.
     */
    protected Cliente() {
    }

    /**
     * Resposta do cliente pro getTipo() da classe mãe.
     *
     * @return sempre "Cliente"
     */
    @Override
    public String getTipo() {
        return "Cliente";
    }

    /**
     * Diz se o cliente é empresa (CNPJ tem 14 números) ou pessoa física (CPF tem 11).
     *
     * @return true se for CNPJ
     */
    public boolean isPessoaJuridica() {
        return cpfCnpj != null && cpfCnpj.length() == 14;
    }

    /**
     * Devolve o CPF ou CNPJ só com números.
     *
     * @return o documento do cliente
     */
    public String getCpfCnpj() {
        return cpfCnpj;
    }
}
