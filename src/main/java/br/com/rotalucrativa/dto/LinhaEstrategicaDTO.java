package br.com.rotalucrativa.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LinhaEstrategicaDTO {
    private int totalCorridas;
    private BigDecimal kmTotal;
    private BigDecimal kmVazio;
    private BigDecimal lucroTotal;
    private String recomendacao; // sugestões para melhorar a rota
}