package br.com.rotalucrativa.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HeatmapDTO {

    private String regiao;
    private Long totalCorridas;
}
