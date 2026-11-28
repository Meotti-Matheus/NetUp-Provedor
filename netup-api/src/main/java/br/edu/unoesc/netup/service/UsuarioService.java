package br.edu.unoesc.netup.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.unoesc.netup.dto.MeResposta;
import br.edu.unoesc.netup.excecao.RecursoNaoEncontradoException;
import br.edu.unoesc.netup.model.Perfil;
import br.edu.unoesc.netup.model.Pessoa;
import br.edu.unoesc.netup.repository.ClienteRepository;
import br.edu.unoesc.netup.repository.TecnicoRepository;
import br.edu.unoesc.netup.seguranca.ContextoBanco;
import br.edu.unoesc.netup.seguranca.UsuarioLogado;

/**
 * Monta os dados de quem está logado, seja cliente ou técnico.
 *
 * @author Grupo NetUp
 */
@Service
public class UsuarioService {

    private final ContextoBanco contextoBanco;
    private final PerfilService perfilService;
    private final ClienteRepository clienteRepository;
    private final TecnicoRepository tecnicoRepository;

    /**
     * Recebe o que precisa pelo construtor.
     *
     * @param contextoBanco     aplica as regras de acesso do banco
     * @param perfilService     descobre o tipo da conta
     * @param clienteRepository acesso aos clientes
     * @param tecnicoRepository acesso aos técnicos
     */
    public UsuarioService(ContextoBanco contextoBanco, PerfilService perfilService,
            ClienteRepository clienteRepository, TecnicoRepository tecnicoRepository) {
        this.contextoBanco = contextoBanco;
        this.perfilService = perfilService;
        this.clienteRepository = clienteRepository;
        this.tecnicoRepository = tecnicoRepository;
    }

    /**
     * Busca o nome e o tipo de quem está logado.
     *
     * A variável pessoa é do tipo Pessoa, mas lá dentro pode estar um Cliente ou um
     * Tecnico. Quando chamamos apresentar(), cada um responde do seu jeito, e é isso
     * que é o polimorfismo na prática.
     *
     * @param usuario quem está logado
     * @return tipo, nome e apresentação da pessoa
     */
    @Transactional(readOnly = true)
    public MeResposta buscarDadosDoUsuario(UsuarioLogado usuario) {
        contextoBanco.aplicarUsuario(usuario.id());
        Perfil perfil = perfilService.buscarPerfil(usuario);

        Pessoa pessoa;
        if (perfil.isCliente()) {
            pessoa = clienteRepository.findById(perfil.getIdCliente())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado."));
        } else {
            pessoa = tecnicoRepository.findById(perfil.getIdTecnico())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Técnico não encontrado."));
        }

        return new MeResposta(perfil.getTipo(), pessoa.getNome(), pessoa.apresentar());
    }
}
