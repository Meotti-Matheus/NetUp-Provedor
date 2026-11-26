package br.edu.unoesc.netup.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Plano de internet de um provedor, ligado à tabela plano.
 *
 * O valor usa BigDecimal porque com double a gente pode perder centavos nas
 * contas, e assim fica igual ao NUMERIC(10,2) do banco.
 *
 * @author Grupo NetUp
 */
@Entity
@Table(name = "plano")
public class Plano {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    @Column(name = "velocidade_download", nullable = false)
    private Integer velocidadeDownload;

    @Column(name = "velocidade_upload", nullable = false)
    private Integer velocidadeUpload;

    @Column(name = "valor_mensal", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorMensal;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_provedor", nullable = false)
    private Provedor provedor;

    /**
     * Construtor que o JPA precisa.
     */
    protected Plano() {
    }

    /**
     * Calcula quanto esse plano representa da velocidade de outro, em porcentagem.
     * É o que define o tamanho da barrinha de velocidade no site.
     *
     * @param velocidadeReferencia download do plano mais rápido, em Mbps
     * @return a porcentagem, de 0 a 100
     * @throws IllegalArgumentException se a velocidade de referência for zero ou negativa
     */
    public int percentualDaVelocidade(int velocidadeReferencia) {
        if (velocidadeReferencia <= 0) {
            throw new IllegalArgumentException("A velocidade de referência precisa ser maior que zero");
        }
        return Math.min(100, Math.round(velocidadeDownload * 100f / velocidadeReferencia));
    }

    /**
     * Devolve o id do plano no banco.
     *
     * @return o id
     */
    public Integer getId() {
        return id;
    }

    /**
     * Devolve o nome do plano, tipo "Fibra 500 Mega".
     *
     * @return o nome
     */
    public String getNome() {
        return nome;
    }

    /**
     * Devolve a velocidade de download em Mbps.
     *
     * @return o download
     */
    public Integer getVelocidadeDownload() {
        return velocidadeDownload;
    }

    /**
     * Devolve a velocidade de upload em Mbps.
     *
     * @return o upload
     */
    public Integer getVelocidadeUpload() {
        return velocidadeUpload;
    }

    /**
     * Devolve o valor da mensalidade em reais.
     *
     * @return o valor mensal
     */
    public BigDecimal getValorMensal() {
        return valorMensal;
    }

    /**
     * Devolve o provedor que oferece esse plano.
     *
     * @return o provedor
     */
    public Provedor getProvedor() {
        return provedor;
    }
}
