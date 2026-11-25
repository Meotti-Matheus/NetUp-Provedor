package br.edu.unoesc.netup.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.unoesc.netup.dto.ChamadoTecnicoResposta;
import br.edu.unoesc.netup.dto.FaturaTecnicoResposta;
import br.edu.unoesc.netup.excecao.AcessoNegadoException;
import br.edu.unoesc.netup.excecao.RecursoNaoEncontradoException;
import br.edu.unoesc.netup.excecao.RegraNegocioException;
import br.edu.unoesc.netup.model.ChamadoTecnico;
import br.edu.unoesc.netup.model.StatusChamado;
import br.edu.unoesc.netup.model.StatusFatura;
import br.edu.unoesc.netup.repository.ChamadoTecnicoRepository;
import br.edu.unoesc.netup.repository.FaturaRepository;
import br.edu.unoesc.netup.seguranca.ContextoBanco;
import br.edu.unoesc.netup.seguranca.UsuarioLogado;

/**
 * Regras da área do técnico: chamados e faturas em aberto.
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
    private final FaturaRepository faturaRepository;
    private final JdbcTemplate jdbcTemplate;

    /**
     * Recebe o que precisa pelo construtor.
     *
     * @param contextoBanco     aplica as regras de acesso do banco
     * @param perfilService     confere se a conta é de técnico
     * @param chamadoRepository acesso aos chamados
     * @param faturaRepository  acesso às faturas
     * @param jdbcTemplate      usado pra chamar a procedure de pagamento
     */
    public AreaTecnicoService(ContextoBanco contextoBanco, PerfilService perfilService,
            ChamadoTecnicoRepository chamadoRepository, FaturaRepository faturaRepository,
            JdbcTemplate jdbcTemplate) {
        this.contextoBanco = contextoBanco;
        this.perfilService = perfilService;
        this.chamadoRepository = chamadoRepository;
        this.faturaRepository = faturaRepository;
        this.jdbcTemplate = jdbcTemplate;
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
     * Lista as faturas que ainda não foram pagas, de todos os clientes, da que
     * vence primeiro pra última. As atrasadas vêm marcadas como Atrasada.
     *
     * @param usuario quem está logado
     * @return as faturas em aberto
     */
    @Transactional(readOnly = true)
    public List<FaturaTecnicoResposta> listarFaturasEmAberto(UsuarioLogado usuario) {
        prepararTecnico(usuario);
        LocalDate hoje = LocalDate.now(FUSO_HORARIO);

        return faturaRepository.findByStatusOrderByDataVencimentoAsc(StatusFatura.PENDENTE).stream()
                .map(fatura -> FaturaTecnicoResposta.de(fatura, hoje))
                .toList();
    }

    /**
     * Registra o pagamento de uma fatura com a data de hoje.
     *
     * Igual ao contratar plano, quem confere tudo é a procedure sp_registrar_pagamento
     * (se a fatura existe, se já não está paga, se quem chamou é técnico).
     *
     * @param usuario  quem está logado
     * @param idFatura número da fatura
     * @return a fatura já paga
     */
    @Transactional
    public FaturaTecnicoResposta registrarPagamento(UsuarioLogado usuario, Integer idFatura) {
        prepararTecnico(usuario);
        LocalDate hoje = LocalDate.now(FUSO_HORARIO);

        jdbcTemplate.update("CALL public.sp_registrar_pagamento(?, ?)", idFatura, hoje);

        return faturaRepository.findById(idFatura)
                .map(fatura -> FaturaTecnicoResposta.de(fatura, hoje))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fatura #" + idFatura + " não encontrada."));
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
