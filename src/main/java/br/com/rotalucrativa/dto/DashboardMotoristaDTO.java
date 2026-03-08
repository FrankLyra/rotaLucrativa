package br.com.rotalucrativa.dto;

import java.math.BigDecimal;

public class DashboardMotoristaDTO {

    private Long motoristaId;
    private int totalCorridas;
    private BigDecimal totalLucro;
    private BigDecimal totalCombustivelGasto;

    // Getters e setters

    public Long getMotoristaId() { return motoristaId; }
    public void setMotoristaId(Long motoristaId) { this.motoristaId = motoristaId; }

    public int getTotalCorridas() { return totalCorridas; }
    public void setTotalCorridas(int totalCorridas) { this.totalCorridas = totalCorridas; }

    public BigDecimal getTotalLucro() { return totalLucro; }
    public void setTotalLucro(BigDecimal totalLucro) { this.totalLucro = totalLucro; }

    public BigDecimal getTotalCombustivelGasto() { return totalCombustivelGasto; }
    public void setTotalCombustivelGasto(BigDecimal totalCombustivelGasto) { this.totalCombustivelGasto = totalCombustivelGasto; }
}