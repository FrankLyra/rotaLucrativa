package br.com.rotalucrativa.service.impl;

import br.com.rotalucrativa.domain.Corrida;
import br.com.rotalucrativa.domain.Motorista;
import br.com.rotalucrativa.domain.Planejamento;
import br.com.rotalucrativa.dto.*;
import br.com.rotalucrativa.enuns.PeriodoDia;
import br.com.rotalucrativa.repository.CorridaRepository;
import br.com.rotalucrativa.repository.PlanejamentoRepository;
import br.com.rotalucrativa.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashBoardServiceImpl implements DashboardService {

    @Autowired
    private final CorridaRepository corridaRepository;
    @Autowired
    private final PlanejamentoRepository planejamentoRepository;

    public DashBoardServiceImpl(CorridaRepository corridaRepository, PlanejamentoRepository planejamentoRepository) {
        this.corridaRepository = corridaRepository;
        this.planejamentoRepository = planejamentoRepository;
    }

    @Override
    public List<EstrategiaHorarioDTO> estrategiaPorHorario(
            Long motoristaId,
            LocalDate inicio,
            LocalDate fim) {

        List<Corrida> corridas = corridaRepository
                .findByMotoristaIdAndPeriodo(
                        motoristaId,
                        inicio.atStartOfDay(),
                        fim.atTime(23,59)
                );

        Map<PeriodoDia, Map<String, List<BigDecimal>>> mapa = new HashMap<>();

        for (Corrida corrida : corridas) {

            int hora = corrida.getDataHora().getHour();

            PeriodoDia periodo = PeriodoDia.fromHora(hora);

            mapa
                    .computeIfAbsent(periodo, k -> new HashMap<>())
                    .computeIfAbsent(corrida.getBairroDestino(), k -> new ArrayList<>())
                    .add(Optional.ofNullable(corrida.getLucro()).orElse(BigDecimal.ZERO));
        }

        List<EstrategiaHorarioDTO> resultado = new ArrayList<>();

        for (PeriodoDia periodo : mapa.keySet()) {

            Map<String, List<BigDecimal>> regioes = mapa.get(periodo);

            Map.Entry<String, List<BigDecimal>> melhor = regioes.entrySet()
                    .stream()
                    .max(Comparator.comparing(e ->
                            e.getValue().stream()
                                    .reduce(BigDecimal.ZERO, BigDecimal::add)))
                    .orElse(null);

            if (melhor == null) continue;

            BigDecimal total = melhor.getValue()
                    .stream()
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal media = total.divide(
                    BigDecimal.valueOf(melhor.getValue().size()),
                    2,
                    RoundingMode.HALF_UP
            );

            resultado.add(
                    EstrategiaHorarioDTO.builder()
                            .periodo(periodo.name())
                            .melhorRegiao(melhor.getKey())
                            .lucroMedio(media)
                            .totalCorridas((long) melhor.getValue().size())
                            .build()
            );
        }

        return resultado;
    }

    @Override
    public ReposicionamentoDTO sugerirReposicionamento(Long motoristaId) {

        List<Corrida> corridas = corridaRepository
                .findTop20ByMotoristaIdOrderByDataHoraDesc(motoristaId);

        if (corridas.size() < 2) return null;

        Corrida ultima = corridas.get(0);
        String bairroAtual = ultima.getBairroDestino();

        Map<String, List<BigDecimal>> lucroPorDestino = new HashMap<>();

        for (int i = 1; i < corridas.size(); i++) {

            Corrida anterior = corridas.get(i);
            Corrida atual = corridas.get(i - 1);

            if (anterior.getBairroDestino().equalsIgnoreCase(bairroAtual)) {

                lucroPorDestino
                        .computeIfAbsent(atual.getBairroDestino(), k -> new ArrayList<>())
                        .add(Optional.ofNullable(atual.getLucro()).orElse(BigDecimal.ZERO));
            }
        }

        if (lucroPorDestino.isEmpty()) return null;

        Map.Entry<String, BigDecimal> melhor = lucroPorDestino.entrySet().stream()
                .map(e -> Map.entry(
                        e.getKey(),
                        e.getValue().stream().reduce(BigDecimal.ZERO, BigDecimal::add)
                                .divide(BigDecimal.valueOf(e.getValue().size()), 2, RoundingMode.HALF_UP)
                ))
                .max(Map.Entry.comparingByValue())
                .orElse(null);

        if (melhor == null) return null;

        return ReposicionamentoDTO.builder()
                .bairroAtual(bairroAtual)
                .bairroSugerido(melhor.getKey())
                .lucroMedio(melhor.getValue())
                .mensagem("Histórico indica melhor oportunidade saindo desta região.")
                .build();
    }

    @Override
    public List<AlertaKmVazioDTO> detectarKmVazio(Long motoristaId, LocalDate inicio, LocalDate fim) {

        List<Corrida> corridas = corridaRepository
                .findByMotoristaIdAndDataHoraBetween(motoristaId, inicio.atStartOfDay(), fim.atTime(23,59));

        if (corridas.size() < 2) return Collections.emptyList();

        corridas.sort(Comparator.comparing(Corrida::getDataHora));

        Map<String, BigDecimal> kmVazioPorRegiao = new HashMap<>();

        for (int i = 1; i < corridas.size(); i++) {

            Corrida anterior = corridas.get(i - 1);
            Corrida atual = corridas.get(i);

            if (!anterior.getBairroDestino()
                    .equalsIgnoreCase(atual.getBairroOrigem())) {

                BigDecimal vazio = BigDecimal.valueOf(2); // regra simples

                String regiao = anterior.getBairroDestino();

                kmVazioPorRegiao.merge(regiao, vazio, BigDecimal::add);
            }
        }

        // Gerar alertas
        return kmVazioPorRegiao.entrySet().stream()
                .filter(e -> e.getValue().compareTo(BigDecimal.valueOf(5)) > 0)
                .map(e -> AlertaKmVazioDTO.builder()
                        .regiao(e.getKey())
                        .kmVazio(e.getValue())
                        .mensagem("Alto km vazio detectado. Evite reposicionar manualmente nesta região.")
                        .build())
                .toList();
    }

    @Override
    public List<RecomendacaoRegiaoDTO> gerarRecomendacoes(Long motoristaId, LocalDate inicio, LocalDate fim) {

        List<RankingRegiaoDTO> ranking = rankingRegioes(motoristaId, inicio, fim);

        List<RecomendacaoRegiaoDTO> recomendacoes = new ArrayList<>();

        if (ranking.isEmpty()) return recomendacoes;

        RankingRegiaoDTO melhor = ranking.getFirst();
        RankingRegiaoDTO pior = ranking.getLast();

        // Melhor região
        recomendacoes.add(RecomendacaoRegiaoDTO.builder()
                .regiao(melhor.getRegiao())
                .tipo("BOA")
                .mensagem("Região com melhor performance. Vale priorizar corridas aqui.")
                .build());

        // Pior região
        recomendacoes.add(RecomendacaoRegiaoDTO.builder()
                .regiao(pior.getRegiao())
                .tipo("ALERTA")
                .mensagem("Região com baixa eficiência. Avalie evitar horários de pouco movimento.")
                .build());

        // Oportunidade → ticket médio alto
        ranking.stream()
                .filter(r -> r.getTicketMedio().compareTo(BigDecimal.valueOf(25)) > 0)
                .forEach(r ->
                        recomendacoes.add(RecomendacaoRegiaoDTO.builder()
                                .regiao(r.getRegiao())
                                .tipo("OPORTUNIDADE")
                                .mensagem("Região com ticket médio alto. Pode gerar boas corridas.")
                                .build())
                );

        return recomendacoes;
    }

    @Override
    public List<RankingRegiaoDTO> rankingRegioes(Long motoristaId, LocalDate inicio, LocalDate fim) {

        List<Corrida> corridas =
                corridaRepository.findByMotoristaIdAndDataHoraBetween(motoristaId, inicio.atStartOfDay(), fim.atStartOfDay());

        Map<String, List<Corrida>> agrupado =
                corridas.stream().collect(Collectors.groupingBy(Corrida::getBairroDestino));

        return agrupado.entrySet().stream().map(entry -> {

                    String regiao = entry.getKey();
                    List<Corrida> lista = entry.getValue();

                    BigDecimal lucroTotal = lista.stream()
                            .map(Corrida::getLucro)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    BigDecimal ticketMedio = lista.stream()
                            .map(Corrida::getValor)
                            .reduce(BigDecimal.ZERO, BigDecimal::add)
                            .divide(BigDecimal.valueOf(lista.size()), 2, RoundingMode.HALF_UP);

                    BigDecimal kmMedio = lista.stream()
                            .map(Corrida::getKm)
                            .reduce(BigDecimal.ZERO, BigDecimal::add)
                            .divide(BigDecimal.valueOf(lista.size()), 2, RoundingMode.HALF_UP);

                    BigDecimal score = lucroTotal.multiply(BigDecimal.valueOf(0.6))
                            .add(ticketMedio.multiply(BigDecimal.valueOf(0.3)))
                            .subtract(kmMedio.multiply(BigDecimal.valueOf(0.1)));

                    return RankingRegiaoDTO.builder()
                            .regiao(regiao)
                            .lucroTotal(lucroTotal)
                            .ticketMedio(ticketMedio)
                            .kmMedio(kmMedio)
                            .score(score)
                            .build();

                }).sorted(Comparator.comparing(RankingRegiaoDTO::getScore).reversed())
                .toList();
    }

    @Override
    public DashboardDTO obterDashboard(Long motoristaId, LocalDate data) {

        List<Corrida> corridas =
                corridaRepository.findByMotoristaIdAndData(data, motoristaId);

        if (corridas.isEmpty()) {
            return DashboardDTO.builder().build();
        }

        BigDecimal ganhoBruto = corridas.stream()
                .map(Corrida::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal custo = corridas.stream()
                .map(Corrida::getCustoCombustivel)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal lucro = corridas.stream()
                .map(Corrida::getLucro)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal kmTotal = corridas.stream()
                .map(Corrida::getKm)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal kmVazio = calcularKmVazio(corridas);

        BigDecimal metaDia = buscarMetaDia(corridas.get(0).getMotorista(), data);

        return DashboardDTO.builder()
                .ganhoBruto(ganhoBruto)
                .custoCombustivel(custo)
                .lucroLiquido(lucro)
                .kmTotal(kmTotal)
                .kmVazio(kmVazio)
                .metaDiaria(metaDia)
                .realizadoDia(lucro)
                .build();
    }

    @Override
    public BigDecimal calcularKmVazio(List<Corrida> corridas) {
        BigDecimal vazio = BigDecimal.ZERO;

        for (int i = 1; i < corridas.size(); i++) {
            if (!corridas.get(i - 1).getBairroDestino()
                    .equalsIgnoreCase(corridas.get(i).getBairroOrigem())) {
                vazio = vazio.add(BigDecimal.valueOf(2)); // regra simples
            }
        }
        return vazio;
    }

    @Override
    public BigDecimal buscarMetaDia(Motorista motorista, LocalDate data) {
        return motorista.getPlanejamentos().stream()
                .filter(p -> p.getDiaSemana()
                        .equalsIgnoreCase(data.getDayOfWeek().name()))
                .map(Planejamento::getMetaLucro)
                .findFirst()
                .orElse(BigDecimal.ZERO);
    }

    @Override
    public DashboardDTO resumoDia(Long motoristaId, LocalDate data) {

        // Buscar corridas do motorista no dia específico
        List<Corrida> corridas = corridaRepository.findByMotoristaIdAndData(data, motoristaId);

        // Calcular ganhos
        BigDecimal ganhoBruto = corridas.stream()
                .map(Corrida::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal custoTotal = corridas.stream()
                .map(c -> c.getCustoCombustivel() != null ? c.getCustoCombustivel() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal lucroLiquido = ganhoBruto.subtract(custoTotal);

        // calcular KM TOTAL
        BigDecimal kmTotal = corridas.stream()
                .map(c -> c.getKm() != null ? c.getKm() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        //calcular KM vazio (usando método já criado)
        BigDecimal kmVazio = calcularKmVazio(corridas);

        // Preparar DTO
        DashboardDTO dto = new DashboardDTO();
        dto.setGanhoBruto(ganhoBruto);
        dto.setCustoCombustivel(custoTotal);
        dto.setLucroLiquido(lucroLiquido);
        dto.setKmTotal(kmTotal);
        dto.setKmVazio(kmVazio);

        // cálculo da meta
        BigDecimal meta = BigDecimal.ZERO;

        if (!corridas.isEmpty() && corridas.getFirst().getMotorista() != null) {
            List<Planejamento> planejamentos =
                    Optional.ofNullable(corridas.getFirst().getMotorista().getPlanejamentos())
                            .orElse(Collections.emptyList());

            meta = planejamentos.stream()
                    .filter(p -> p.getDiaSemana().equalsIgnoreCase(data.getDayOfWeek().name()))
                    .map(Planejamento::getMetaLucro)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        dto.setMetaDiaria(meta);
        dto.setRealizadoDia(lucroLiquido);
        dto.setMetaAtingida(lucroLiquido.compareTo(meta) >= 0);

        return dto;
    }

    @Override
    public List<GraficoDiarioDTO> obterGraficoMensal(Long motoristaId, YearMonth mes) {

        LocalDateTime inicio = mes.atDay(1).atStartOfDay();
        LocalDateTime fim = mes.atEndOfMonth().atTime(23, 59, 59);

        List<Corrida> corridas =
                corridaRepository.findByMotoristaIdAndDataHoraBetween(motoristaId, inicio, fim);

        // Agrupar lucro por dia
        Map<LocalDate, BigDecimal> lucroPorDia = corridas.stream()
                .collect(Collectors.groupingBy(
                        c -> c.getDataHora().toLocalDate(),
                        Collectors.mapping(
                                c -> c.getLucro() != null ? c.getLucro() : BigDecimal.ZERO,
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)
                        )
                ));

        // Garantir dias sem corrida com zero
        List<GraficoDiarioDTO> resultado = new ArrayList<>();

        for (int i = 1; i <= mes.lengthOfMonth(); i++) {
            LocalDate dia = mes.atDay(i);

            resultado.add(
                    GraficoDiarioDTO.builder()
                            .data(dia)
                            .lucro(lucroPorDia.getOrDefault(dia, BigDecimal.ZERO))
                            .build()
            );
        }

        return resultado;
    }
}
