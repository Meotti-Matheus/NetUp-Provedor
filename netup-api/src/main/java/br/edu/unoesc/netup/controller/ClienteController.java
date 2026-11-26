package br.edu.unoesc.netup.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.unoesc.netup.dto.ChamadoResposta;
import br.edu.unoesc.netup.dto.ContratoResposta;
import br.edu.unoesc.netup.dto.FaturaResposta;
import br.edu.unoesc.netup.dto.NovoChamadoRequisicao;
import br.edu.unoesc.netup.dto.NovoContratoRequisicao;
import br.edu.unoesc.netup.seguranca.UsuarioLogado;
import br.edu.unoesc.netup.service.AreaClienteService;
import jakarta.validation.Valid;

/**
 * Rotas da área do cliente. Todas precisam de login e só funcionam pra conta de cliente.
 *
 * @author Grupo NetUp
 */
@RestController
@RequestMapping("/api/cliente")
public class ClienteController {

    private final AreaClienteService areaClienteService;

    /**
     * Recebe o serviço da área do cliente pelo construtor.
     *
     * @param areaClienteService onde ficam as regras da área do cliente
     */
    public ClienteController(AreaClienteService areaClienteService) {
        this.areaClienteService = areaClienteService;
    }

    /**
     * Devolve o plano do cliente. Se ele ainda não tem contrato, devolve 204 (sem conteúdo).
     *
     * @param token token de quem está logado
     * @return o contrato ou resposta vazia
     */
    @GetMapping("/contrato")
    public ResponseEntity<ContratoResposta> buscarContrato(@AuthenticationPrincipal Jwt token) {
        return areaClienteService.buscarContratoAtual(UsuarioLogado.de(token))
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    /**
     * Contrata um plano. Devolve 201 com o contrato novo, ou 422 se o banco recusar
     * (por exemplo, quando o cliente já tem um plano ativo).
     *
     * @param token      token de quem está logado
     * @param requisicao plano, endereço e fidelidade
     * @return o contrato criado
     */
    @PostMapping("/contrato")
    public ResponseEntity<ContratoResposta> contratarPlano(@AuthenticationPrincipal Jwt token,
            @Valid @RequestBody NovoContratoRequisicao requisicao) {
        ContratoResposta criado = areaClienteService.contratarPlano(UsuarioLogado.de(token), requisicao);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    /**
     * Lista as faturas do cliente.
     *
     * @param token token de quem está logado
     * @return as faturas
     */
    @GetMapping("/faturas")
    public List<FaturaResposta> listarFaturas(@AuthenticationPrincipal Jwt token) {
        return areaClienteService.listarFaturas(UsuarioLogado.de(token));
    }

    /**
     * Lista os chamados do cliente.
     *
     * @param token token de quem está logado
     * @return os chamados
     */
    @GetMapping("/chamados")
    public List<ChamadoResposta> listarChamados(@AuthenticationPrincipal Jwt token) {
        return areaClienteService.listarChamados(UsuarioLogado.de(token));
    }

    /**
     * Abre um chamado novo. O Valid faz o Spring conferir os campos antes de chegar aqui.
     *
     * @param token      token de quem está logado
     * @param requisicao tipo e descrição do problema
     * @return o chamado criado, com o código 201
     */
    @PostMapping("/chamados")
    public ResponseEntity<ChamadoResposta> abrirChamado(@AuthenticationPrincipal Jwt token,
            @Valid @RequestBody NovoChamadoRequisicao requisicao) {
        ChamadoResposta criado = areaClienteService.abrirChamado(UsuarioLogado.de(token), requisicao);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }
}
