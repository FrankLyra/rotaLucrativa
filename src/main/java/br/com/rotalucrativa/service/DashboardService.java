package br.com.rotalucrativa.service;

import br.com.rotalucrativa.domain.Corrida;
import br.com.rotalucrativa.domain.Motorista;
import br.com.rotalucrativa.dto.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

public interface DashboardService {

    List<EstrategiaHorarioDTO> estrategiaPorHorario(Long motoristaId,LocalDate inicio,LocalDate fim);

    ReposicionamentoDTO sugerirReposicionamento(Long motoristaId);
    List<AlertaKmVazioDTO> detectarKmVazio(Long motoristaId, LocalDate inicio, LocalDate fim);
    List<RecomendacaoRegiaoDTO> gerarRecomendacoes(Long motoristaId, LocalDate inicio, LocalDate fim);

    List<RankingRegiaoDTO> rankingRegioes(Long motoristaId, LocalDate inicio, LocalDate fim);
    List<GraficoDiarioDTO> obterGraficoMensal(Long motoristaId, YearMonth mes);

    DashboardDTO obterDashboard(Long motoristaId, LocalDate data);

    BigDecimal calcularKmVazio(List<Corrida> corridas);
    BigDecimal buscarMetaDia(Motorista motorista, LocalDate data);
    DashboardDTO resumoDia(Long motoristaId, LocalDate data);
}
