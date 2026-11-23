package br.edu.unoesc.netup.model;

/**
 * Status que fica salvo no banco pra cada fatura.
 *
 * Repara que "atrasada" não está aqui, porque isso não é guardado, é calculado
 * olhando a data de vencimento. Quem faz essa conta é a Fatura, no método situacaoEm.
 *
 * @author Grupo NetUp
 */
public enum StatusFatura implements ComRotulo {

    /** Ainda não foi paga. */
    PENDENTE("Pendente"),

    /** Já foi paga. */
    PAGA("Paga");

    private final String rotulo;

    StatusFatura(String rotulo) {
        this.rotulo = rotulo;
    }

    @Override
    public String getRotulo() {
        return rotulo;
    }
}
