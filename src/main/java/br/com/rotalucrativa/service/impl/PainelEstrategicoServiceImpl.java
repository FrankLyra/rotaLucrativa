package br.com.rotalucrativa.service.impl;

import br.com.rotalucrativa.dto.PainelEstrategicoDTO;
import br.com.rotalucrativa.domain.Corrida;
import br.com.rotalucrativa.repository.CorridaRepository;
import br.com.rotalucrativa.service.PainelEstrategicoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PainelEstrategicoServiceImpl implements PainelEstrategicoService {

    @Autowired
    private CorridaRepository corridaRepository;

    private final List<String> periodos = Arrays.asList(
            "05:00-08:00", "08:00-11:00",
            "11:00-14:00", "14:00-17:00",
            "17:00-20:00", "20:00-23:00"
    );

    @Override
    public List<PainelEstrategicoDTO> gerarPainel(String cidade) {

        List<Corrida> corridas = corridaRepository.findAll(); // futuramente filtrar por cidade

        List<PainelEstrategicoDTO> painel = new ArrayList<>();

        for (String periodo : periodos) {
            String[] horarios = periodo.split("-");
            LocalTime inicio = LocalTime.parse(horarios[0]);
            LocalTime fim = LocalTime.parse(horarios[1]);

            List<Corrida> corridasPeriodo = corridas.stream()
                    .filter(c -> c.getDataHora() != null)
                    .filter(c -> {
                        LocalTime hora = c.getDataHora().toLocalTime();
                        return !hora.isBefore(inicio) && !hora.isAfter(fim);
                    })
                    .collect(Collectors.toList());

            Map<String, List<Corrida>> agrupadoBairro = corridasPeriodo.stream()
                    .collect(Collectors.groupingBy(Corrida::getBairroDestino));

            for (Map.Entry<String, List<Corrida>> entry : agrupadoBairro.entrySet()) {
                List<Corrida> lista = entry.getValue();

                BigDecimal lucroMedio = lista.stream()
                        .map(c -> c.getLucro() != null ? c.getLucro() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .divide(BigDecimal.valueOf(lista.size()), 2, RoundingMode.HALF_UP);

                BigDecimal custoMedio = lista.stream()
                        .map(c -> c.getCustoCombustivel() != null ? c.getCustoCombustivel() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .divide(BigDecimal.valueOf(lista.size()), 2, RoundingMode.HALF_UP);

                BigDecimal eficiencia = lucroMedio.divide(custoMedio, 2, RoundingMode.HALF_UP);

                PainelEstrategicoDTO dto = new PainelEstrategicoDTO();
                dto.setCidade(
                        cidade != null && !cidade.isBlank()
                                ? cidade
                                : "Cidade Desconhecida");

                dto.setBairro(entry.getKey());
                dto.setPeriodo(periodo);
                dto.setTotalCorridas(lista.size());
                dto.setLucroMedio(lucroMedio);
                dto.setCustoMedioCombustivel(custoMedio);
                dto.setEficiencia(eficiencia);

                painel.add(dto);
            }
        }

        // Ordenar por eficiência decrescente (melhor rota primeiro)
        painel.sort(Comparator.comparing(PainelEstrategicoDTO::getEficiencia).reversed());

        return painel;
    }
}