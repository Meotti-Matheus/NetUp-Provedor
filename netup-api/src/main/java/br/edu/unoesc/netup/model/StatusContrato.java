package br.edu.unoesc.netup.model;

/**
 * Situações que um contrato pode ter. São as mesmas que o banco aceita no CHECK.
 *
 * @author Grupo NetUp
 */
public enum StatusContrato implements ComRotulo {

    /** Contrato valendo normalmente. */
    ATIVO("Ativo"),

    /** Contrato parado por um tempo, por exemplo por falta de pagamento. */
    SUSPENSO("Suspenso"),

    /** Contrato encerrado. */
    CANCELADO("Cancelado");

    private final String rotulo;

    StatusContrato(String rotulo) {
        this.rotulo = rotulo;
    }

    @Override
    public String getRotulo() {
        return rotulo;
    }
}
