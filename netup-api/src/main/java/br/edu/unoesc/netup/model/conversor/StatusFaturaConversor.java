package br.edu.unoesc.netup.model.conversor;

import br.edu.unoesc.netup.model.StatusFatura;
import jakarta.persistence.Converter;

/**
 * Conversor do StatusFatura, só diz pra classe mãe qual enum ele trata.
 *
 * @author Grupo NetUp
 */
@Converter
public class StatusFaturaConversor extends ConversorDeRotulo<StatusFatura> {

    /**
     * Cria o conversor do StatusFatura.
     */
    public StatusFaturaConversor() {
        super(StatusFatura.class);
    }
}
