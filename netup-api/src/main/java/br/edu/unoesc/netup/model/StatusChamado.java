package br.edu.unoesc.netup.model;

/**
 * Situações que um chamado técnico pode ter.
 *
 * Aqui tem polimorfismo: cada constante tem a sua própria versão do método
 * podeMudarPara, porque a regra de pra onde o chamado pode ir muda conforme
 * onde ele está agora. O caminho normal é Aberto, depois Em Andamento e depois
 * Fechado, e um chamado fechado ainda pode ser reaberto.
 *
 * @author Grupo NetUp
 */
public enum StatusChamado implements ComRotulo {

    /** Chamado acabou de ser aberto e ninguém começou a atender ainda. */
    ABERTO("Aberto") {
        @Override
        public boolean podeMudarPara(StatusChamado novo) {
            return novo == EM_ANDAMENTO || novo == FECHADO;
        }
    },

    /** O técnico já está atendendo. */
    EM_ANDAMENTO("Em Andamento") {
        @Override
        public boolean podeMudarPara(StatusChamado novo) {
            return novo == FECHADO;
        }
    },

    /** Atendimento encerrado. */
    FECHADO("Fechado") {
        @Override
        public boolean podeMudarPara(StatusChamado novo) {
            return novo == ABERTO;
        }
    };

    private final String rotulo;

    StatusChamado(String rotulo) {
        this.rotulo = rotulo;
    }

    /**
     * Diz se dá pra sair do status atual e ir pro novo.
     *
     * @param novo o status pra onde querem mudar
     * @return true se a mudança for permitida
     */
    public abstract boolean podeMudarPara(StatusChamado novo);

    @Override
    public String getRotulo() {
        return rotulo;
    }
}
