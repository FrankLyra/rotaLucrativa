package br.com.rotalucrativa.controller;

import br.com.rotalucrativa.domain.Corrida;
import br.com.rotalucrativa.dto.*;
import br.com.rotalucrativa.service.CorridaService;
import br.com.rotalucrativa.service.EstrategiaService;
import br.com.rotalucrativa.service.LinhaEstrategicaService;
import br.com.rotalucrativa.service.RotaOtimizadaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("api/corridas")
public class CorridaController {

    @Autowired
    private CorridaService corridaService;

    @Autowired
    private EstrategiaService estrategiaService;

    @Autowired
    private LinhaEstrategicaService linhaEstrategicaService;

    @Autowired
    private RotaOtimizadaService rotaOtimizadaService;


    @GetMapping("/rota-otimizada")
    public List<RotaOtimizadaDTO> rotaOtimizada(@RequestParam String cidade) {
        return rotaOtimizadaService.gerarRotaOtimizada(cidade);
    }

/*    @GetMapping("/linha-estrategica")
    public List<LinhaEstrategicaDTO> linhaEstrategica(@RequestParam String cidade) {
        return linhaEstrategicaService.gerarLinhaEstrategica(cidade);
    }*/

    @GetMapping("/linha-estrategica")
    public ResponseEntity<LinhaEstrategicaDTO> validarLinhaEstrategica(
            @RequestParam Long motoristaId,
            @RequestParam String data) {

        LocalDate dia = LocalDate.parse(data);
        List<Corrida> corridas = corridaService.obterCorridasPorMotoristaEMes(motoristaId, dia);

        LinhaEstrategicaDTO resultado = linhaEstrategicaService.validarLinhaEstrategica(corridas, dia);
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/estrategia")
    public List<EstrategiaRotaDTO> estrategia(@RequestParam String cidade,
                                              @RequestParam String periodo) {
        return estrategiaService.gerarEstrategiaPorBairro(cidade, periodo);
    }

    @GetMapping("/dashboard/motorista/{id}")
    public DashboardMotoristaDTO dashboard(@PathVariable Long id) {
        return corridaService.obterDashboardMotorista(id);
    }

    @PostMapping
    public ResponseEntity<Corrida> criarCorrida(@RequestBody Corrida corrida,
                                                @RequestParam BigDecimal precoCombustivel) {
        Corrida corridaSalva = corridaService.salvar(corrida, precoCombustivel);
        return ResponseEntity.status(HttpStatus.CREATED).body(corridaSalva);
    }

    @GetMapping
    public ResponseEntity<List<Corrida>> listarCorridas() {
        return ResponseEntity.ok(corridaService.listarTodas());
    }

    @GetMapping("/{id}")
    public Corrida buscarPorId(@PathVariable Long id) {
        return corridaService.buscarPorId(id);
    }

    @GetMapping("/motorista/{id}")
    public List<Corrida> buscarPorMotorista(@PathVariable Long id) {
        return corridaService.buscarPorMotorista(id);
    }

    @DeleteMapping("/{id}")
    public void remover(@PathVariable Long id) {
        corridaService.remover(id);
    }
}