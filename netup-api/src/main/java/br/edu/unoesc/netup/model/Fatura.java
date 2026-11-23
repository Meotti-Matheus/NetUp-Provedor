package br.edu.unoesc.netup.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import br.edu.unoesc.netup.model.conversor.StatusFaturaConversor;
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
 * Fatura mensal de um contrato, ligada à tabela fatura.
 *
 * @author Grupo NetUp
 */
@Entity
@Table(name = "fatura")
public class Fatura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "data_vencimento", nullable = false)
    private LocalDate dataVencimento;

    @Column(name = "data_pagamento")
    private LocalDate dataPagamento;

    @Column(name = "valor", nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Convert(converter = StatusFaturaConversor.class)
    @Column(name = "status", nullable = false, length = 20)
    private StatusFatura status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_contrato", nullable = false)
    private Contrato contrato;

    /**
     * Construtor que o JPA precisa.
     */
    protected Fatura() {
    }

    /**
     * Regra de negócio da situação da fatura: se foi paga é paga, se não foi paga
     * e o vencimento já passou está atrasada, e se não, está pendente.
     *
     * @param hoje a data de hoje, que vem de fora pra facilitar testar
     * @return a situação da fatura nesse dia
     */
    public SituacaoFatura situacaoEm(LocalDate hoje) {
        if (status == StatusFatura.PAGA) {
            return SituacaoFatura.PAGA;
        }
        return dataVencimento.isBefore(hoje) ? SituacaoFatura.ATRASADA : SituacaoFatura.PENDENTE;
    }

    /**
     * Devolve o número da fatura.
     *
     * @return o id
     */
    public Integer getId() {
        return id;
    }

    /**
     * Devolve o dia do vencimento.
     *
     * @return a data de vencimento
     */
    public LocalDate getDataVencimento() {
        return dataVencimento;
    }

    /**
     * Devolve o dia em que foi paga.
     *
     * @return a data de pagamento ou null se ainda não pagou
     */
    public LocalDate getDataPagamento() {
        return dataPagamento;
    }

    /**
     * Devolve o valor da fatura em reais.
     *
     * @return o valor
     */
    public BigDecimal getValor() {
        return valor;
    }

    /**
     * Devolve o status salvo no banco (pendente ou paga).
     *
     * @return o status
     */
    public StatusFatura getStatus() {
        return status;
    }

    /**
     * Devolve o contrato da fatura.
     *
     * @return o contrato
     */
    public Contrato getContrato() {
        return contrato;
    }
}
