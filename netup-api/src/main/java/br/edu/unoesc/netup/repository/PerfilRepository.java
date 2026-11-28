package br.edu.unoesc.netup.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.unoesc.netup.model.Perfil;

/**
 * Acesso à tabela perfil. O id é o UUID do login no Supabase.
 *
 * @author Grupo NetUp
 */
public interface PerfilRepository extends JpaRepository<Perfil, UUID> {
}
