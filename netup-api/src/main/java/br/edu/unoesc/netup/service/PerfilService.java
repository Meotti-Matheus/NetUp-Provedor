package br.edu.unoesc.netup.service;

import org.springframework.stereotype.Service;

import br.edu.unoesc.netup.excecao.AcessoNegadoException;
import br.edu.unoesc.netup.excecao.RecursoNaoEncontradoException;
import br.edu.unoesc.netup.model.Perfil;
import br.edu.unoesc.netup.repository.PerfilRepository;
import br.edu.unoesc.netup.seguranca.UsuarioLogado;

/**
 * Descobre se quem está logado é cliente ou técnico.
 *
 * Os métodos daqui são chamados de dentro de outros services, que já abriram a
 * transação e já aplicaram o usuário no banco com o ContextoBanco.
 *
 * @author Grupo NetUp
 */
@Service
public class PerfilService {

    private final PerfilRepository perfilRepository;

    /**
     * Recebe o repositório de perfis pelo construtor.
     *
     * @param perfilRepository acesso à tabela perfil
     */
    public PerfilService(PerfilRepository perfilRepository) {
        this.perfilRepository = perfilRepository;
    }

    /**
     * Busca o perfil da pessoa logada.
     *
     * @param usuario quem está logado
     * @return o perfil
     * @throws RecursoNaoEncontradoException se a conta não tiver perfil
     */
    public Perfil buscarPerfil(UsuarioLogado usuario) {
        return perfilRepository.findById(usuario.id())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Essa conta não tem perfil. Fale com o suporte."));
    }

    /**
     * Garante que quem está logado é cliente e devolve o id do cliente dele.
     *
     * @param usuario quem está logado
     * @return o id do cliente
     * @throws AcessoNegadoException se a conta não for de cliente
     */
    public Integer exigirCliente(UsuarioLogado usuario) {
        Perfil perfil = buscarPerfil(usuario);
        if (!perfil.isCliente()) {
            throw new AcessoNegadoException("Essa parte do sistema é só pra clientes.");
        }
        return perfil.getIdCliente();
    }

    /**
     * Garante que quem está logado é técnico e devolve o id do técnico dele.
     *
     * @param usuario quem está logado
     * @return o id do técnico
     * @throws AcessoNegadoException se a conta não for de técnico
     */
    public Integer exigirTecnico(UsuarioLogado usuario) {
        Perfil perfil = buscarPerfil(usuario);
        if (!perfil.isTecnico()) {
            throw new AcessoNegadoException("Essa parte do sistema é só pra técnicos.");
        }
        return perfil.getIdTecnico();
    }
}
