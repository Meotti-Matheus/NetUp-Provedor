package br.edu.unoesc.netup.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.edu.unoesc.netup.dto.ChamadoTecnicoResposta;
import br.edu.unoesc.netup.dto.FaturaTecnicoResposta;
import br.edu.unoesc.netup.dto.MudancaStatusRequisicao;
import br.edu.unoesc.netup.seguranca.UsuarioLogado;
import br.edu.unoesc.netup.service.AreaTecnicoService;
import jakarta.validation.Valid;

/**
 * Rotas da área do técnico. Todas precisam de login e só funcionam pra conta de técnico.
 *
 * @author Grupo NetUp
 */
@RestController
@RequestMapping("/api/tecnico")
public class TecnicoController {

    private final AreaTecnicoService areaTecnicoService;

    /**
     * Recebe o serviço da área do técnico pelo construtor.
     *
     * @param areaTecnicoService onde ficam as regras da área do técnico
     */
    public TecnicoController(AreaTecnicoService areaTecnicoService) {
        this.areaTecnicoService = areaTecnicoService;
    }

    /**
     * Lista os chamados. Dá pra filtrar com ?status=Aberto, por exemplo.
     *
     * @param token  token de quem está logado
     * @param status filtro opcional de status
     * @return os chamados
     */
    @GetMapping("/chamados")
    public List<ChamadoTecnicoResposta> listarChamados(@AuthenticationPrincipal Jwt token,
            @RequestParam(required = false) String status) {
        return areaTecnicoService.listarChamados(UsuarioLogado.de(token), status);
    }

    /**
     * Muda o status de um chamado. É PATCH porque muda só um pedaço do chamado.
     *
     * @param token      token de quem está logado
     * @param id         número do chamado
     * @param requisicao o status novo
     * @return o chamado atualizado
     */
    @PatchMapping("/chamados/{id}/status")
    public ChamadoTecnicoResposta mudarStatus(@AuthenticationPrincipal Jwt token, @PathVariable Integer id,
            @Valid @RequestBody MudancaStatusRequisicao requisicao) {
        return areaTecnicoService.mudarStatus(UsuarioLogado.de(token), id, requisicao.status());
    }

    /**
     * Lista as faturas que ainda não foram pagas.
     *
     * @param token token de quem está logado
     * @return as faturas em aberto
     */
    @GetMapping("/faturas")
    public List<FaturaTecnicoResposta> listarFaturas(@AuthenticationPrincipal Jwt token) {
        return areaTecnicoService.listarFaturasEmAberto(UsuarioLogado.de(token));
    }

    /**
     * Registra o pagamento de uma fatura. É POST porque registra uma coisa nova
     * (o pagamento), não é só trocar um campo.
     *
     * @param token token de quem está logado
     * @param id    número da fatura
     * @return a fatura já paga
     */
    @PostMapping("/faturas/{id}/pagamento")
    public FaturaTecnicoResposta registrarPagamento(@AuthenticationPrincipal Jwt token, @PathVariable Integer id) {
        return areaTecnicoService.registrarPagamento(UsuarioLogado.de(token), id);
    }
}
