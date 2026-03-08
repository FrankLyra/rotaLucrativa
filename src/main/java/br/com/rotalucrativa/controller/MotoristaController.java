package br.com.rotalucrativa.controller;

import br.com.rotalucrativa.domain.Motorista;
import br.com.rotalucrativa.service.MotoristaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/motoristas")
@RequiredArgsConstructor
public class MotoristaController {

    private final MotoristaService service;

    @PostMapping
    public Motorista salvar(@RequestBody Motorista motorista){
        return service.salvar(motorista);
    }

    @GetMapping
    public List<Motorista> listar(){
        return service.listar();
    }
}
