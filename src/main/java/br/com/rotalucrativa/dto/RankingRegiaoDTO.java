package br.com.rotalucrativa.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RankingRegiaoDTO {

    private String regiao;
    private BigDecimal lucroTotal;
    private BigDecimal ticketMedio;
    private BigDecimal kmMedio;
    private BigDecimal score;
    private Long totalCorridas;


}
