package br.edu.unoesc.netup.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.unoesc.netup.model.Cliente;

/**
 * Acesso à tabela cliente.
 *
 * @author Grupo NetUp
 */
public interface ClienteRepository extends JpaRepository<Cliente, Integer> {
}
