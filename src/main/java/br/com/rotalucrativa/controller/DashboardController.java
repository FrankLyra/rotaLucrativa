package br.com.rotalucrativa.controller;

import br.com.rotalucrativa.dto.*;
import br.com.rotalucrativa.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/estrategia-horario/{motoristaId}")
    public List<EstrategiaHorarioDTO> estrategiaHorario(
            @PathVariable Long motoristaId,
            @RequestParam LocalDate inicio,
            @RequestParam LocalDate fim) {

        return dashboardService.estrategiaPorHorario(motoristaId, inicio, fim);
    }

    @GetMapping("/reposicionamento/{motoristaId}")
    public ReposicionamentoDTO reposicionamento(@PathVariable Long motoristaId) {
        return dashboardService.sugerirReposicionamento(motoristaId);
    }

    @GetMapping("/alerta-km-vazio/{motoristaId}")
    public List<AlertaKmVazioDTO> alertaKmVazio(
            @PathVariable Long motoristaId,
            @RequestParam LocalDate inicio,
            @RequestParam LocalDate fim) {

        return dashboardService.detectarKmVazio(motoristaId, inicio, fim);
    }

    @GetMapping("/recomendacoes/{motoristaId}")
    public List<RecomendacaoRegiaoDTO> recomendacoes(
            @PathVariable Long motoristaId,
            @RequestParam LocalDate inicio,
            @RequestParam LocalDate fim) {

        return dashboardService.gerarRecomendacoes(motoristaId, inicio, fim);
    }

    @GetMapping("/ranking-regioes/{motoristaId}")
    public List<RankingRegiaoDTO> rankingRegioes(
            @PathVariable Long motoristaId,
            @RequestParam LocalDate inicio,
            @RequestParam LocalDate fim) {

        return dashboardService.rankingRegioes(motoristaId, inicio, fim);
    }

    @GetMapping("/mensal")
    public List<GraficoDiarioDTO> graficoMensal(
            @RequestParam Long motoristaId,
            @RequestParam String mes
    ) {
        YearMonth yearMonth = YearMonth.parse(mes);
        return dashboardService.obterGraficoMensal(motoristaId, yearMonth);
    }

    @GetMapping("/dia")
    public ResponseEntity<DashboardDTO> resumoDia(
            @RequestParam Long motoristaId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data
    ) {
        return ResponseEntity.ok(dashboardService.resumoDia(motoristaId, data));
    }


    @GetMapping
    public DashboardDTO obterDashboard(
            @RequestParam Long motoristaId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {

        return dashboardService.obterDashboard(motoristaId, data);
    }
}
