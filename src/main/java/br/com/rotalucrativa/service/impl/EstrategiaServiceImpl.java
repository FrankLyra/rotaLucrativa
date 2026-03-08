package br.com.rotalucrativa.service.impl;

import br.com.rotalucrativa.dto.AjusteDTO;
import br.com.rotalucrativa.dto.EstrategiaRotaDTO;
import br.com.rotalucrativa.domain.Corrida;
import br.com.rotalucrativa.repository.CorridaRepository;
import br.com.rotalucrativa.service.EstrategiaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EstrategiaServiceImpl implements EstrategiaService {

    @Autowired
    private CorridaRepository corridaRepository;

    public AjusteDTO ajustar(Long motoristaId) {
        // Buscar corridas dos últimos 7 dias
        List<Corrida> corridas = corridaRepository.findByMotoristaIdAndUltimosDias(motoristaId, 7);

        // Regra simples: região com maior lucro
        Map<String, BigDecimal> lucroPorRegiao = new HashMap<>();
        for (Corrida c : corridas) {
            lucroPorRegiao.merge(c.getBairroDestino(), c.getLucro(), BigDecimal::add);
        }

        String melhorRegiao = lucroPorRegiao.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Maricá");

        AjusteDTO dto = new AjusteDTO();
        dto.setRegiaoSugerida(melhorRegiao);
        dto.setHorarioSugerido("17:30 - 21:30"); // Exemplo fixo por hora, depois podemos refinar
        return dto;
    }

    @Override
    public List<EstrategiaRotaDTO> gerarEstrategiaPorBairro(String cidade, String periodo) {
        List<Corrida> corridas = corridaRepository.findAll(); // Podemos filtrar por cidade se houver campo

        // Filtrar por período (ex: "17:30-20:00")
        String[] horarios = periodo.split("-");
        LocalTime inicio = LocalTime.parse(horarios[0]);
        LocalTime fim = LocalTime.parse(horarios[1]);

        List<Corrida> corridasFiltradas = corridas.stream()
                .filter(c -> c.getDataHora() != null)
                .filter(c -> {
                    LocalTime hora = c.getDataHora().toLocalTime();
                    return !hora.isBefore(inicio) && !hora.isAfter(fim);
                })
                .collect(Collectors.toList());

        // Agrupar por bairro
        Map<String, List<Corrida>> agrupado = corridasFiltradas.stream()
                .collect(Collectors.groupingBy(c -> c.getBairroDestino())); // Assumindo campo bairroDestino na Corrida

        // Montar lista de estratégia
        List<EstrategiaRotaDTO> estrategia = new ArrayList<>();
        for (Map.Entry<String, List<Corrida>> entry : agrupado.entrySet()) {
            List<Corrida> lista = entry.getValue();
            BigDecimal lucroMedio = lista.stream()
                    .map(c -> c.getLucro() != null ? c.getLucro() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(lista.size()), 2, RoundingMode.HALF_UP);

            BigDecimal custoMedio = lista.stream()
                    .map(c -> c.getCustoCombustivel() != null ? c.getCustoCombustivel() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(lista.size()), 2, RoundingMode.HALF_UP);

            EstrategiaRotaDTO dto = new EstrategiaRotaDTO();
            dto.setBairro(entry.getKey());
            dto.setPeriodo(periodo);
            dto.setTotalCorridas(lista.size());
            dto.setLucroMedio(lucroMedio);
            dto.setCustoMedioCombustivel(custoMedio);

            estrategia.add(dto);
        }

        return estrategia;
    }
}