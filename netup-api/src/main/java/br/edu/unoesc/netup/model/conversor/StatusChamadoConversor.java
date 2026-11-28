package br.edu.unoesc.netup.model.conversor;

import br.edu.unoesc.netup.model.StatusChamado;
import jakarta.persistence.Converter;

/**
 * Conversor do StatusChamado, só diz pra classe mãe qual enum ele trata.
 *
 * @author Grupo NetUp
 */
@Converter
public class StatusChamadoConversor extends ConversorDeRotulo<StatusChamado> {

    /**
     * Cria o conversor do StatusChamado.
     */
    public StatusChamadoConversor() {
        super(StatusChamado.class);
    }
}
