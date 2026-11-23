package br.edu.unoesc.netup.model;

/**
 * Interface pros enums que têm um texto guardado no banco.
 *
 * No banco os status ficam escritos tipo "Em Andamento", mas no Java a convenção é
 * usar constantes em maiúsculo, tipo EM_ANDAMENTO. Então cada enum que implementa
 * essa interface diz qual é o texto (rótulo) dele no banco.
 *
 * @author Grupo NetUp
 */
public interface ComRotulo {

    /**
     * Devolve o texto que fica salvo no banco.
     *
     * @return o rótulo, por exemplo "Em Andamento"
     */
    String getRotulo();
}
