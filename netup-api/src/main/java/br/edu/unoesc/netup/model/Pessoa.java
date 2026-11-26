package br.edu.unoesc.netup.model;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

/**
 * Classe mãe das pessoas do sistema, que são os clientes e os técnicos.
 *
 * Herança: as tabelas cliente e tecnico têm as mesmas colunas id, nome, telefone
 * e email. Em vez de repetir isso nas duas classes, Cliente e Tecnico herdam daqui.
 * O MappedSuperclass diz que Pessoa não é uma tabela, os campos dela só vão pra
 * tabela de cada filha.
 *
 * Polimorfismo: o getTipo() é abstrato e cada filha responde de um jeito. O
 * apresentar() usa ele sem precisar saber se o objeto é cliente ou técnico.
 *
 * Encapsulamento: os atributos são privados e só dá pra ler pelos get, não tem set.
 *
 * @author Grupo NetUp
 */
@MappedSuperclass
public abstract class Pessoa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    @Column(name = "telefone", length = 15)
    private String telefone;

    @Column(name = "email", length = 100)
    private String email;

    /**
     * Construtor que o JPA precisa. Deixamos protected pra só as filhas e o
     * próprio JPA conseguirem usar.
     */
    protected Pessoa() {
    }

    /**
     * Diz o tipo da pessoa, cada classe filha responde o seu.
     *
     * @return o tipo, por exemplo "Cliente" ou "Técnico"
     */
    public abstract String getTipo();

    /**
     * Monta uma apresentação curtinha da pessoa usando o tipo que a filha informar.
     *
     * @return um texto tipo "Cliente: Maria Souza"
     */
    public String apresentar() {
        return getTipo() + ": " + nome;
    }

    /**
     * Devolve o id da pessoa no banco.
     *
     * @return o id
     */
    public Integer getId() {
        return id;
    }

    /**
     * Devolve o nome completo.
     *
     * @return o nome
     */
    public String getNome() {
        return nome;
    }

    /**
     * Devolve o telefone, que pode não ter sido informado.
     *
     * @return o telefone ou null
     */
    public String getTelefone() {
        return telefone;
    }

    /**
     * Devolve o e-mail, que pode não ter sido informado.
     *
     * @return o e-mail ou null
     */
    public String getEmail() {
        return email;
    }
}
