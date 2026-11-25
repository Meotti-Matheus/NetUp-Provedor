package br.edu.unoesc.netup.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.unoesc.netup.model.Fatura;
import br.edu.unoesc.netup.model.StatusFatura;

/**
 * Acesso à tabela fatura.
 *
 * @author Grupo NetUp
 */
public interface FaturaRepository extends JpaRepository<Fatura, Integer> {

    /**
     * Faturas de todos os contratos de um cliente, da mais nova pra mais antiga.
     * O nome do método faz o Spring juntar fatura, contrato e cliente sozinho.
     *
     * @param idCliente id do cliente
     * @return as faturas do cliente
     */
    List<Fatura> findByContratoClienteIdOrderByDataVencimentoDesc(Integer idCliente);

    /**
     * Faturas com um status, da que vence primeiro pra última. Já traz o contrato,
     * o cliente e o plano juntos, pra lista do técnico não fazer uma consulta por linha.
     *
     * @param status o status procurado
     * @return as faturas com esse status
     */
    @EntityGraph(attributePaths = {"contrato", "contrato.cliente", "contrato.plano"})
    List<Fatura> findByStatusOrderByDataVencimentoAsc(StatusFatura status);
}
