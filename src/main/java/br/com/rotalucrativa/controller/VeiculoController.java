package br.com.rotalucrativa.controller;

import br.com.rotalucrativa.domain.Veiculo;
import br.com.rotalucrativa.service.VeiculoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/veiculos")
@RequiredArgsConstructor
public class VeiculoController {

    private final VeiculoService service;

    @PostMapping
    public Veiculo salvar(@RequestBody Veiculo veiculo){
        return service.salvar(veiculo);
    }

    @GetMapping
    public List<Veiculo> listar(){
        return service.listar();
    }
}