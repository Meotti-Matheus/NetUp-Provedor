package br.edu.unoesc.netup.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.unoesc.netup.dto.ChamadoResposta;
import br.edu.unoesc.netup.dto.ContratoResposta;
import br.edu.unoesc.netup.dto.FaturaResposta;
import br.edu.unoesc.netup.dto.NovoContratoRequisicao;
import br.edu.unoesc.netup.dto.NovoChamadoRequisicao;
import br.edu.unoesc.netup.excecao.RecursoNaoEncontradoException;
import br.edu.unoesc.netup.model.Contrato;
import br.edu.unoesc.netup.repository.ChamadoTecnicoRepository;
import br.edu.unoesc.netup.repository.ContratoRepository;
import br.edu.unoesc.netup.repository.FaturaRepository;
import br.edu.unoesc.netup.seguranca.ContextoBanco;
import br.edu.unoesc.netup.seguranca.UsuarioLogado;

/**
 * Regras da área do cliente: plano, faturas e chamados.
 *
 * Todo método começa aplicando o usuário no banco (ContextoBanco) e conferindo se
 * a conta é mesmo de cliente. Além disso as consultas já filtram pelo id do cliente,
 * então tem duas proteções: a do Java e a do RLS lá no banco.
 *
 * @author Grupo NetUp
 */
@Service
public class AreaClienteService {

    /** Fuso usado pra saber que dia é hoje, já que o servidor fica nos EUA. */
    private static final ZoneId FUSO_HORARIO = ZoneId.of("America/Sao_Paulo");

    private final ContextoBanco contextoBanco;
    private final PerfilService perfilService;
    private final ContratoRepository contratoRepository;
    private final FaturaRepository faturaRepository;
    private final ChamadoTecnicoRepository chamadoRepository;
    private final JdbcTemplate jdbcTemplate;

    /**
     * Recebe o que precisa pelo construtor.
     *
     * @param contextoBanco      aplica as regras de acesso do banco
     * @param perfilService      confere se a conta é de cliente
     * @param contratoRepository acesso aos contratos
     * @param faturaRepository   acesso às faturas
     * @param chamadoRepository  acesso aos chamados
     * @param jdbcTemplate       usado pra inserir o chamado direto com SQL
     */
    public AreaClienteService(ContextoBanco contextoBanco, PerfilService perfilService,
            ContratoRepository contratoRepository, FaturaRepository faturaRepository,
            ChamadoTecnicoRepository chamadoRepository, JdbcTemplate jdbcTemplate) {
        this.contextoBanco = contextoBanco;
        this.perfilService = perfilService;
        this.contratoRepository = contratoRepository;
        this.faturaRepository = faturaRepository;
        this.chamadoRepository = chamadoRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Busca o contrato que aparece no "Seu plano": o ativo, ou se não tiver nenhum
     * ativo, o mais recente.
     *
     * @param usuario quem está logado
     * @return o contrato, ou vazio se o cliente ainda não contratou nada
     */
    @Transactional(readOnly = true)
    public Optional<ContratoResposta> buscarContratoAtual(UsuarioLogado usuario) {
        Integer idCliente = prepararCliente(usuario);
        List<Contrato> contratos = contratoRepository.findByClienteIdOrderByDataInicioDesc(idCliente);

        return contratos.stream()
                .filter(Contrato::isAtivo)
                .findFirst()
                .or(() -> contratos.stream().findFirst())
                .map(ContratoResposta::de);
    }

    /**
     * Lista as faturas do cliente já com a situação calculada (paga, pendente ou atrasada).
     *
     * @param usuario quem está logado
     * @return as faturas, da mais nova pra mais antiga
     */
    @Transactional(readOnly = true)
    public List<FaturaResposta> listarFaturas(UsuarioLogado usuario) {
        Integer idCliente = prepararCliente(usuario);
        LocalDate hoje = LocalDate.now(FUSO_HORARIO);

        return faturaRepository.findByContratoClienteIdOrderByDataVencimentoDesc(idCliente).stream()
                .map(fatura -> FaturaResposta.de(fatura, hoje))
                .toList();
    }

    /**
     * Lista os chamados que o cliente abriu.
     *
     * @param usuario quem está logado
     * @return os chamados, do mais novo pro mais antigo
     */
    @Transactional(readOnly = true)
    public List<ChamadoResposta> listarChamados(UsuarioLogado usuario) {
        Integer idCliente = prepararCliente(usuario);

        return chamadoRepository.findByClienteIdOrderByIdDesc(idCliente).stream()
                .map(ChamadoResposta::de)
                .toList();
    }

    /**
     * Abre um chamado novo pro cliente logado.
     *
     * Aqui a gente manda pro banco só o tipo e a descrição. O trigger
     * antes_de_abrir_chamado completa o resto: coloca o cliente certo, o status
     * Aberto, a data de hoje e escolhe o técnico com menos chamados.
     *
     * @param usuario    quem está logado
     * @param requisicao tipo e descrição do problema
     * @return o chamado criado, já com o técnico escolhido
     */
    @Transactional
    public ChamadoResposta abrirChamado(UsuarioLogado usuario, NovoChamadoRequisicao requisicao) {
        prepararCliente(usuario);

        Integer idNovoChamado = jdbcTemplate.queryForObject(
                "INSERT INTO chamado_tecnico (tipo_problema, descricao) VALUES (?, ?) RETURNING id",
                Integer.class,
                requisicao.tipoProblema().trim(),
                requisicao.descricao().trim());

        return chamadoRepository.findById(idNovoChamado)
                .map(ChamadoResposta::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Não foi possível encontrar o chamado criado."));
    }

    /**
     * Contrata um plano pro cliente logado.
     *
     * Quem faz o trabalho é a procedure sp_contratar_plano lá no banco: ela confere
     * se o cliente já tem plano ativo, cria o contrato e gera a primeira fatura. Aqui
     * a gente só chama ela com CALL e pega o número do contrato que ela devolve.
     * Se ela recusar, o erro vai pro TratadorDeErros e vira uma mensagem no site.
     *
     * @param usuario    quem está logado
     * @param requisicao plano escolhido, endereço e fidelidade
     * @return o contrato criado
     */
    @Transactional
    public ContratoResposta contratarPlano(UsuarioLogado usuario, NovoContratoRequisicao requisicao) {
        prepararCliente(usuario);

        // fidelidade em branco quer dizer sem fidelidade, no banco fica null
        String fidelidade = (requisicao.fidelidade() == null || requisicao.fidelidade().isBlank())
                ? null
                : requisicao.fidelidade().trim();

        Integer idContrato = jdbcTemplate.queryForObject(
                "CALL public.sp_contratar_plano(?, ?, ?, NULL)",
                Integer.class,
                requisicao.idPlano(),
                requisicao.endereco().trim(),
                fidelidade);

        return contratoRepository.findById(idContrato)
                .map(ContratoResposta::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Não foi possível encontrar o contrato criado."));
    }

    /**
     * Passo que todo método repete: avisa o banco quem é o usuário e confere se ele
     * é cliente.
     *
     * @param usuario quem está logado
     * @return o id do cliente
     */
    private Integer prepararCliente(UsuarioLogado usuario) {
        contextoBanco.aplicarUsuario(usuario.id());
        return perfilService.exigirCliente(usuario);
    }
}
