package br.com.rotalucrativa.controller;

import br.com.rotalucrativa.dto.PainelEstrategicoDTO;
import br.com.rotalucrativa.service.PainelEstrategicoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/painel")
public class PainelEstrategicoController {

    @Autowired
    private PainelEstrategicoService painelService;

    @GetMapping("/diario")
    public List<PainelEstrategicoDTO> painelDiario(@RequestParam String cidade) {
        return painelService.gerarPainel(cidade);
    }
}