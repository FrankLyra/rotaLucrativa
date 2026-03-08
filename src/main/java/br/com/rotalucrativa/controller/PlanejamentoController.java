package br.com.rotalucrativa.controller;

import br.com.rotalucrativa.domain.Planejamento;
import br.com.rotalucrativa.service.PlanejamentoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/planejamento")
@RequiredArgsConstructor
public class PlanejamentoController {

    private final PlanejamentoService service;

    @PostMapping
    public ResponseEntity<Planejamento> criar(@RequestBody Planejamento planejamento) {
        return ResponseEntity.ok(service.salvar(planejamento));
    }

    @GetMapping
    public ResponseEntity<List<Planejamento>> listar(@RequestParam Long motoristaId) {
        return ResponseEntity.ok(service.listarPorMotorista(motoristaId));
    }
}
