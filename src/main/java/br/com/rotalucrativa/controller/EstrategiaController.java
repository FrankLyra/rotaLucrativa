package br.com.rotalucrativa.controller;

import br.com.rotalucrativa.dto.AjusteDTO;
import br.com.rotalucrativa.service.EstrategiaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/estrategia")
@RequiredArgsConstructor
public class EstrategiaController {

    private final EstrategiaService service;

    @GetMapping("/ajuste")
    public ResponseEntity<AjusteDTO> ajuste(@RequestParam Long motoristaId) {
        return ResponseEntity.ok(service.ajustar(motoristaId));
    }
}
