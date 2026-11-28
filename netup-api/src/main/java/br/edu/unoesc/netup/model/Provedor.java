package br.edu.unoesc.netup.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Empresa que fornece a internet de cada plano, ligada à tabela provedor.
 *
 * @author Grupo NetUp
 */
@Entity
@Table(name = "provedor")
public class Provedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "cnpj", nullable = false, unique = true, length = 18)
    private String cnpj;

    @Column(name = "razao_social", nullable = false, unique = true, length = 100)
    private String razaoSocial;

    @Column(name = "telefone", nullable = false, length = 15)
    private String telefone;

    @Column(name = "email", nullable = false, length = 100)
    private String email;

    /**
     * Construtor que o JPA precisa.
     */
    protected Provedor() {
    }

    /**
     * Devolve o id do provedor no banco.
     *
     * @return o id
     */
    public Integer getId() {
        return id;
    }

    /**
     * Devolve o CNPJ só com números.
     *
     * @return o CNPJ
     */
    public String getCnpj() {
        return cnpj;
    }

    /**
     * Devolve a razão social, que é o nome oficial da empresa.
     *
     * @return a razão social
     */
    public String getRazaoSocial() {
        return razaoSocial;
    }

    /**
     * Devolve o telefone do provedor.
     *
     * @return o telefone
     */
    public String getTelefone() {
        return telefone;
    }

    /**
     * Devolve o e-mail do provedor.
     *
     * @return o e-mail
     */
    public String getEmail() {
        return email;
    }
}
