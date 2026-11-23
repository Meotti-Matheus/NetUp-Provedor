package br.edu.unoesc.netup.model;

import java.util.Arrays;
import java.util.List;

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

    /**
     * Acha o status a partir do texto, tipo "Em Andamento" vira EM_ANDAMENTO.
     *
     * @param rotulo o texto do status
     * @return o status correspondente
     * @throws IllegalArgumentException se o texto não for de nenhum status
     */
    public static StatusChamado deRotulo(String rotulo) {
        for (StatusChamado status : values()) {
            if (status.rotulo.equals(rotulo)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Status de chamado desconhecido: " + rotulo);
    }

    /**
     * Lista pra onde o chamado pode ir a partir deste status. Usa o podeMudarPara
     * de cada constante, então a resposta muda conforme o status atual.
     *
     * @return os status possíveis a partir daqui
     */
    public List<StatusChamado> proximosPossiveis() {
        return Arrays.stream(values())
                .filter(this::podeMudarPara)
                .toList();
    }
}
