package br.edu.unoesc.netup.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.unoesc.netup.model.Tecnico;

/**
 * Acesso à tabela tecnico.
 *
 * @author Grupo NetUp
 */
public interface TecnicoRepository extends JpaRepository<Tecnico, Integer> {
}
