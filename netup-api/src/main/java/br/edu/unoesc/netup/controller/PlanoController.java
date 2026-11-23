package br.edu.unoesc.netup.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.unoesc.netup.dto.PlanoResposta;
import br.edu.unoesc.netup.service.PlanoService;

/**
 * Rotas dos planos de internet.
 *
 * O controller só recebe o pedido e devolve a resposta, quem pensa nas regras
 * é o PlanoService.
 *
 * @author Grupo NetUp
 */
@RestController
@RequestMapping("/api/planos")
public class PlanoController {

    private final PlanoService planoService;

    /**
     * Recebe o serviço de planos pelo construtor.
     *
     * @param planoService onde ficam as regras dos planos
     */
    public PlanoController(PlanoService planoService) {
        this.planoService = planoService;
    }

    /**
     * Lista os planos. Essa rota é aberta, não precisa de login.
     *
     * @return os planos do mais barato pro mais caro
     */
    @GetMapping
    public List<PlanoResposta> listar() {
        return planoService.listarPlanos();
    }
}
