package br.edu.unoesc.netup.model;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Perfil de quem faz login, ligado à tabela perfil.
 *
 * O login em si (e-mail e senha) fica no Supabase. Essa tabela é a ponte que diz
 * se aquela conta é de um cliente ou de um técnico, e qual cliente ou técnico ela é.
 * O id aqui é o mesmo id do login no Supabase.
 *
 * @author Grupo NetUp
 */
@Entity
@Table(name = "perfil")
public class Perfil {

    /** Texto que o banco usa pra conta de cliente. */
    public static final String TIPO_CLIENTE = "cliente";

    /** Texto que o banco usa pra conta de técnico. */
    public static final String TIPO_TECNICO = "tecnico";

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "tipo", nullable = false, length = 10)
    private String tipo;

    @Column(name = "id_cliente")
    private Integer idCliente;

    @Column(name = "id_tecnico")
    private Integer idTecnico;

    /**
     * Construtor que o JPA precisa.
     */
    protected Perfil() {
    }

    /**
     * Diz se a conta é de cliente.
     *
     * @return true se for cliente
     */
    public boolean isCliente() {
        return TIPO_CLIENTE.equals(tipo);
    }

    /**
     * Diz se a conta é de técnico.
     *
     * @return true se for técnico
     */
    public boolean isTecnico() {
        return TIPO_TECNICO.equals(tipo);
    }

    /**
     * Devolve o id do login no Supabase.
     *
     * @return o id da conta
     */
    public UUID getId() {
        return id;
    }

    /**
     * Devolve o tipo da conta, "cliente" ou "tecnico".
     *
     * @return o tipo
     */
    public String getTipo() {
        return tipo;
    }

    /**
     * Devolve o id do cliente, quando a conta é de cliente.
     *
     * @return o id do cliente ou null
     */
    public Integer getIdCliente() {
        return idCliente;
    }

    /**
     * Devolve o id do técnico, quando a conta é de técnico.
     *
     * @return o id do técnico ou null
     */
    public Integer getIdTecnico() {
        return idTecnico;
    }
}
