package br.edu.unoesc.netup.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.unoesc.netup.model.ChamadoTecnico;
import br.edu.unoesc.netup.model.StatusChamado;

/**
 * Acesso à tabela chamado_tecnico.
 *
 * @author Grupo NetUp
 */
public interface ChamadoTecnicoRepository extends JpaRepository<ChamadoTecnico, Integer> {

    /**
     * Chamados de um cliente, do mais novo pro mais antigo, já com o técnico junto.
     *
     * @param idCliente id do cliente
     * @return os chamados do cliente
     */
    @EntityGraph(attributePaths = "tecnico")
    List<ChamadoTecnico> findByClienteIdOrderByIdDesc(Integer idCliente);

    /**
     * Todos os chamados, do mais novo pro mais antigo, já com cliente e técnico.
     * Usado na área do técnico.
     *
     * @return todos os chamados
     */
    @EntityGraph(attributePaths = {"cliente", "tecnico"})
    List<ChamadoTecnico> findAllByOrderByIdDesc();

    /**
     * Chamados com um status específico, pro filtro da área do técnico.
     *
     * @param status o status procurado
     * @return os chamados com esse status
     */
    @EntityGraph(attributePaths = {"cliente", "tecnico"})
    List<ChamadoTecnico> findByStatusOrderByIdDesc(StatusChamado status);
}
