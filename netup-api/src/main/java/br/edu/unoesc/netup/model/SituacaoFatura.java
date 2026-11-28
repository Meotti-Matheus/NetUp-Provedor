package br.edu.unoesc.netup.model;

/**
 * Situação da fatura do jeito que o cliente vê no site.
 *
 * Diferente do StatusFatura, aqui tem a opção atrasada, que é calculada na hora:
 * fatura pendente com o vencimento antes de hoje.
 *
 * @author Grupo NetUp
 */
public enum SituacaoFatura implements ComRotulo {

    /** Fatura paga. */
    PAGA("Paga"),

    /** Fatura ainda dentro do prazo. */
    PENDENTE("Pendente"),

    /** Fatura não paga e com o vencimento já passado. */
    ATRASADA("Atrasada");

    private final String rotulo;

    SituacaoFatura(String rotulo) {
        this.rotulo = rotulo;
    }

    @Override
    public String getRotulo() {
        return rotulo;
    }
}
