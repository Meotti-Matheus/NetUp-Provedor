package br.edu.unoesc.netup.model.conversor;

import br.edu.unoesc.netup.model.ComRotulo;
import jakarta.persistence.AttributeConverter;

/**
 * Converte um enum no texto que fica no banco e o texto de volta no enum.
 *
 * Fizemos uma classe só, genérica, e cada enum ganha uma filha bem pequena que só
 * diz qual é o enum dela (herança). Assim a lógica de conversão fica escrita uma vez.
 *
 * @param <E> o enum que vai ser convertido
 * @author Grupo NetUp
 */
public abstract class ConversorDeRotulo<E extends Enum<E> & ComRotulo> implements AttributeConverter<E, String> {

    private final Class<E> tipo;

    /**
     * Guarda qual é o enum que essa conversão trata.
     *
     * @param tipo a classe do enum
     */
    protected ConversorDeRotulo(Class<E> tipo) {
        this.tipo = tipo;
    }

    /**
     * Do Java pro banco: pega o rótulo do enum.
     *
     * @param valor o enum
     * @return o texto que vai pro banco
     */
    @Override
    public String convertToDatabaseColumn(E valor) {
        return valor == null ? null : valor.getRotulo();
    }

    /**
     * Do banco pro Java: procura qual constante tem aquele rótulo.
     *
     * @param rotulo o texto que veio do banco
     * @return o enum correspondente
     * @throws IllegalArgumentException se vier um texto que o enum não conhece
     */
    @Override
    public E convertToEntityAttribute(String rotulo) {
        if (rotulo == null) {
            return null;
        }
        for (E constante : tipo.getEnumConstants()) {
            if (constante.getRotulo().equals(rotulo)) {
                return constante;
            }
        }
        throw new IllegalArgumentException("Valor desconhecido pra " + tipo.getSimpleName() + ": " + rotulo);
    }
}
