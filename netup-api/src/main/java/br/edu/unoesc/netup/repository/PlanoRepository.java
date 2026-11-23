package br.edu.unoesc.netup.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.unoesc.netup.model.Plano;

/**
 * Acesso à tabela de planos.
 *
 * É só uma interface, o Spring Data cria o código sozinho olhando o nome do
 * método. O findAllByOrderByValorMensalAsc por exemplo vira um SELECT na tabela
 * plano ordenado pelo valor_mensal.
 *
 * @author Grupo NetUp
 */
public interface PlanoRepository extends JpaRepository<Plano, Integer> {

    /**
     * Lista os planos do mais barato pro mais caro e já traz o provedor de cada
     * um na mesma consulta, pra não precisar ir no banco de novo.
     *
     * @return os planos ordenados pelo valor
     */
    @EntityGraph(attributePaths = "provedor")
    List<Plano> findAllByOrderByValorMensalAsc();
}
