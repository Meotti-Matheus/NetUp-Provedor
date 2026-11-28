package br.edu.unoesc.netup.model;

import java.time.LocalDate;

import br.edu.unoesc.netup.excecao.RegraNegocioException;
import br.edu.unoesc.netup.model.conversor.StatusChamadoConversor;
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
 * Chamado técnico aberto por um cliente, ligado à tabela chamado_tecnico.
 *
 * @author Grupo NetUp
 */
@Entity
@Table(name = "chamado_tecnico")
public class ChamadoTecnico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "tipo_problema", nullable = false, length = 100)
    private String tipoProblema;

    @Column(name = "descricao", columnDefinition = "text")
    private String descricao;

    @Convert(converter = StatusChamadoConversor.class)
    @Column(name = "status", nullable = false, length = 20)
    private StatusChamado status;

    @Column(name = "data_abertura", nullable = false)
    private LocalDate dataAbertura;

    @Column(name = "data_fechamento")
    private LocalDate dataFechamento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_tecnico", nullable = false)
    private Tecnico tecnico;

    /**
     * Construtor que o JPA precisa.
     */
    protected ChamadoTecnico() {
    }

    /**
     * Muda o status do chamado seguindo as regras do StatusChamado.
     *
     * Esse é o único jeito de mudar o status por fora da classe (não tem setStatus),
     * então não tem como pular a regra. Quando fecha, grava a data de fechamento, e
     * quando reabre ou volta pro atendimento, apaga ela.
     *
     * @param novo o status novo
     * @param hoje a data de hoje
     * @throws RegraNegocioException se a mudança não for permitida
     */
    public void mudarStatus(StatusChamado novo, LocalDate hoje) {
        if (!status.podeMudarPara(novo)) {
            throw new RegraNegocioException("Não dá pra mudar um chamado de "
                    + status.getRotulo() + " para " + novo.getRotulo() + ".");
        }
        this.status = novo;
        this.dataFechamento = (novo == StatusChamado.FECHADO) ? hoje : null;
    }

    /**
     * Devolve o número do chamado.
     *
     * @return o id
     */
    public Integer getId() {
        return id;
    }

    /**
     * Devolve o tipo de problema, tipo "Lentidão".
     *
     * @return o tipo de problema
     */
    public String getTipoProblema() {
        return tipoProblema;
    }

    /**
     * Devolve o que o cliente escreveu explicando o problema.
     *
     * @return a descrição
     */
    public String getDescricao() {
        return descricao;
    }

    /**
     * Devolve a situação atual do chamado.
     *
     * @return o status
     */
    public StatusChamado getStatus() {
        return status;
    }

    /**
     * Devolve o dia em que o chamado foi aberto.
     *
     * @return a data de abertura
     */
    public LocalDate getDataAbertura() {
        return dataAbertura;
    }

    /**
     * Devolve o dia em que o chamado foi fechado.
     *
     * @return a data de fechamento ou null se ainda está aberto
     */
    public LocalDate getDataFechamento() {
        return dataFechamento;
    }

    /**
     * Devolve o cliente que abriu o chamado.
     *
     * @return o cliente
     */
    public Cliente getCliente() {
        return cliente;
    }

    /**
     * Devolve o técnico responsável.
     *
     * @return o técnico
     */
    public Tecnico getTecnico() {
        return tecnico;
    }
}
