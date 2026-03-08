package br.com.rotalucrativa.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class EstrategiaHorarioDTO {

    private String periodo;
    private String melhorRegiao;
    private BigDecimal lucroMedio;
    private Long totalCorridas;
}
