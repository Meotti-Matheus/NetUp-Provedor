package br.edu.unoesc.netup.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Técnico que atende os chamados, ligado à tabela tecnico.
 *
 * A tabela de técnico tem exatamente as colunas que todas as pessoas têm, então
 * aqui não precisa de nenhum atributo novo, vem tudo de Pessoa.
 *
 * @author Grupo NetUp
 */
@Entity
@Table(name = "tecnico")
public class Tecnico extends Pessoa {

    /**
     * Construtor que o JPA precisa.
     */
    protected Tecnico() {
    }

    /**
     * Resposta do técnico pro getTipo() da classe mãe.
     *
     * @return sempre "Técnico"
     */
    @Override
    public String getTipo() {
        return "Técnico";
    }
}
