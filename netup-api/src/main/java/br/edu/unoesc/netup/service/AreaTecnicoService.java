package br.edu.unoesc.netup.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.unoesc.netup.dto.ChamadoTecnicoResposta;
import br.edu.unoesc.netup.excecao.AcessoNegadoException;
import br.edu.unoesc.netup.excecao.RecursoNaoEncontradoException;
import br.edu.unoesc.netup.excecao.RegraNegocioException;
import br.edu.unoesc.netup.model.ChamadoTecnico;
import br.edu.unoesc.netup.model.StatusChamado;
import br.edu.unoesc.netup.repository.ChamadoTecnicoRepository;
import br.edu.unoesc.netup.seguranca.ContextoBanco;
import br.edu.unoesc.netup.seguranca.UsuarioLogado;

/**
 * Regras da área do técnico: ver os chamados e mudar o status deles.
 *
 * O técnico vê os chamados de todo mundo, mas só pode mexer nos que estão no
 * nome dele. Isso é conferido aqui no Java e de novo no banco, pela policy
 * "tecnico atualiza os proprios chamados".
 *
 * @author Grupo NetUp
 */
@Service
public class AreaTecnicoService {

    /** Fuso usado pra data de fechamento, já que o servidor fica nos EUA. */
    private static final ZoneId FUSO_HORARIO = ZoneId.of("America/Sao_Paulo");

    private final ContextoBanco contextoBanco;
    private final PerfilService perfilService;
    private final ChamadoTecnicoRepository chamadoRepository;

    /**
     * Recebe o que precisa pelo construtor.
     *
     * @param contextoBanco     aplica as regras de acesso do banco
     * @param perfilService     confere se a conta é de técnico
     * @param chamadoRepository acesso aos chamados
     */
    public AreaTecnicoService(ContextoBanco contextoBanco, PerfilService perfilService,
            ChamadoTecnicoRepository chamadoRepository) {
        this.contextoBanco = contextoBanco;
        this.perfilService = perfilService;
        this.chamadoRepository = chamadoRepository;
    }

    /**
     * Lista os chamados, podendo filtrar por status.
     *
     * @param usuario quem está logado
     * @param filtro  status pra filtrar, tipo "Aberto", ou null/vazio pra trazer todos
     * @return os chamados, do mais novo pro mais antigo
     * @throws RegraNegocioException se o filtro não for um status válido
     */
    @Transactional(readOnly = true)
    public List<ChamadoTecnicoResposta> listarChamados(UsuarioLogado usuario, String filtro) {
        Integer idTecnico = prepararTecnico(usuario);

        List<ChamadoTecnico> chamados = (filtro == null || filtro.isBlank())
                ? chamadoRepository.findAllByOrderByIdDesc()
                : chamadoRepository.findByStatusOrderByIdDesc(converterStatus(filtro));

        return chamados.stream()
                .map(chamado -> ChamadoTecnicoResposta.de(chamado, idTecnico))
                .toList();
    }

    /**
     * Muda o status de um chamado do técnico logado.
     *
     * Não precisa chamar save: como o chamado veio do banco dentro da transação,
     * o Hibernate percebe que ele mudou e faz o UPDATE sozinho no final.
     *
     * @param usuario   quem está logado
     * @param idChamado número do chamado
     * @param rotulo    status novo, tipo "Fechado"
     * @return o chamado já atualizado
     * @throws RecursoNaoEncontradoException se o chamado não existir
     * @throws AcessoNegadoException         se o chamado for de outro técnico
     * @throws RegraNegocioException         se a mudança não for permitida
     */
    @Transactional
    public ChamadoTecnicoResposta mudarStatus(UsuarioLogado usuario, Integer idChamado, String rotulo) {
        Integer idTecnico = prepararTecnico(usuario);
        StatusChamado novo = converterStatus(rotulo);

        ChamadoTecnico chamado = chamadoRepository.findById(idChamado)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Chamado #" + idChamado + " não encontrado."));

        if (!chamado.getTecnico().getId().equals(idTecnico)) {
            throw new AcessoNegadoException("Esse chamado é de outro técnico.");
        }

        // a regra de pra onde pode ir fica dentro do próprio chamado
        chamado.mudarStatus(novo, LocalDate.now(FUSO_HORARIO));
        return ChamadoTecnicoResposta.de(chamado, idTecnico);
    }

    /**
     * Passo que todo método repete: avisa o banco quem é o usuário e confere se ele
     * é técnico.
     *
     * @param usuario quem está logado
     * @return o id do técnico
     */
    private Integer prepararTecnico(UsuarioLogado usuario) {
        contextoBanco.aplicarUsuario(usuario.id());
        return perfilService.exigirTecnico(usuario);
    }

    /**
     * Transforma o texto que veio do site no enum, devolvendo um erro amigável se
     * o texto não bater com nenhum status.
     *
     * @param rotulo o texto do status
     * @return o status
     */
    private StatusChamado converterStatus(String rotulo) {
        try {
            return StatusChamado.deRotulo(rotulo.trim());
        } catch (IllegalArgumentException e) {
            throw new RegraNegocioException("Status inválido: " + rotulo);
        }
    }
}
