package br.edu.unoesc.netup.model;

import java.time.LocalDate;

import br.edu.unoesc.netup.model.conversor.StatusContratoConversor;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Contrato entre um cliente e um plano, ligado à tabela contrato.
 *
 * @author Grupo NetUp
 */
@Entity
@Table(name = "contrato")
public class Contrato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Convert(converter = StatusContratoConversor.class)
    @Column(name = "status", nullable = false, length = 20)
    private StatusContrato status;

    @Column(name = "fidelidade", length = 10)
    private String fidelidade;

    @Column(name = "data_inicio", nullable = false)
    private LocalDate dataInicio;

    @Column(name = "data_fim")
    private LocalDate dataFim;

    @Column(name = "endereco_instalacao", nullable = false, length = 200)
    private String enderecoInstalacao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_plano", nullable = false)
    private Plano plano;

    /**
     * Construtor que o JPA precisa.
     */
    protected Contrato() {
    }

    /**
     * Diz se o contrato está ativo.
     *
     * @return true se o status for Ativo
     */
    public boolean isAtivo() {
        return status == StatusContrato.ATIVO;
    }

    /**
     * Devolve o id do contrato.
     *
     * @return o id
     */
    public Integer getId() {
        return id;
    }

    /**
     * Devolve o status do contrato.
     *
     * @return o status
     */
    public StatusContrato getStatus() {
        return status;
    }

    /**
     * Devolve o período de fidelidade, tipo "12 meses".
     *
     * @return a fidelidade ou null se não tiver
     */
    public String getFidelidade() {
        return fidelidade;
    }

    /**
     * Devolve o dia em que o contrato começou.
     *
     * @return a data de início
     */
    public LocalDate getDataInicio() {
        return dataInicio;
    }

    /**
     * Devolve o dia em que o contrato acabou, se já acabou.
     *
     * @return a data de fim ou null
     */
    public LocalDate getDataFim() {
        return dataFim;
    }

    /**
     * Devolve o endereço onde a internet foi instalada.
     *
     * @return o endereço de instalação
     */
    public String getEnderecoInstalacao() {
        return enderecoInstalacao;
    }

    /**
     * Devolve o cliente dono do contrato.
     *
     * @return o cliente
     */
    public Cliente getCliente() {
        return cliente;
    }

    /**
     * Devolve o plano contratado.
     *
     * @return o plano
     */
    public Plano getPlano() {
        return plano;
    }
}
