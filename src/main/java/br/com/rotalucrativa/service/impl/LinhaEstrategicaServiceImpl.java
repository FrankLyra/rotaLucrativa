package br.com.rotalucrativa.service.impl;

import br.com.rotalucrativa.dto.LinhaEstrategicaDTO;
import br.com.rotalucrativa.domain.Corrida;
import br.com.rotalucrativa.service.LinhaEstrategicaService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class LinhaEstrategicaServiceImpl implements LinhaEstrategicaService {

    @Override
    public LinhaEstrategicaDTO validarLinhaEstrategica(List<Corrida> corridas, LocalDate data) {
        int totalCorridas = corridas.size();
        BigDecimal kmTotal = BigDecimal.ZERO;
        BigDecimal kmVazio = BigDecimal.ZERO;
        BigDecimal lucroTotal = BigDecimal.ZERO;

        if(totalCorridas == 0){
            return LinhaEstrategicaDTO.builder()
                    .totalCorridas(0)
                    .kmTotal(BigDecimal.ZERO)
                    .kmVazio(BigDecimal.ZERO)
                    .lucroTotal(BigDecimal.ZERO)
                    .recomendacao("Nenhuma corrida registrada para o dia.")
                    .build();
        }

        for (int i = 0; i < corridas.size(); i++) {
            Corrida corrida = corridas.get(i);
            kmTotal = kmTotal.add(corrida.getKm());
            lucroTotal = lucroTotal.add(corrida.getLucro());

            // KM vazio: diferença entre origem da corrida atual e destino da corrida anterior
            if (i > 0) {
                Corrida anterior = corridas.get(i - 1);
                // Aqui podemos ter regra simplificada: se bairros diferentes, considerar 1 km vazio como exemplo
                if (!anterior.getBairroDestino().equalsIgnoreCase(corrida.getBairroOrigem())) {
                    kmVazio = kmVazio.add(BigDecimal.ONE);
                }
            }
        }

        String recomendacao = kmVazio.compareTo(kmTotal.multiply(BigDecimal.valueOf(0.2))) > 0
                ? "Alta quilometragem vazia! Tente reorganizar a sequência de bairros."
                : "Boa sequência de rotas.";

        return LinhaEstrategicaDTO.builder()
                .totalCorridas(totalCorridas)
                .kmTotal(kmTotal)
                .kmVazio(kmVazio)
                .lucroTotal(lucroTotal)
                .recomendacao(recomendacao)
                .build();
    }
}