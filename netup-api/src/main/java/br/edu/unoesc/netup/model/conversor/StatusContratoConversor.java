package br.edu.unoesc.netup.model.conversor;

import br.edu.unoesc.netup.model.StatusContrato;
import jakarta.persistence.Converter;

/**
 * Conversor do StatusContrato, só diz pra classe mãe qual enum ele trata.
 *
 * @author Grupo NetUp
 */
@Converter
public class StatusContratoConversor extends ConversorDeRotulo<StatusContrato> {

    /**
     * Cria o conversor do StatusContrato.
     */
    public StatusContratoConversor() {
        super(StatusContrato.class);
    }
}
