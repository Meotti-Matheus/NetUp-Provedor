package br.edu.unoesc.netup.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.unoesc.netup.model.Contrato;

/**
 * Acesso à tabela contrato.
 *
 * @author Grupo NetUp
 */
public interface ContratoRepository extends JpaRepository<Contrato, Integer> {

    /**
     * Contratos de um cliente, do mais novo pro mais antigo, já com o plano junto.
     *
     * @param idCliente id do cliente
     * @return os contratos do cliente
     */
    @EntityGraph(attributePaths = "plano")
    List<Contrato> findByClienteIdOrderByDataInicioDesc(Integer idCliente);
}
