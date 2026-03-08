package br.com.rotalucrativa.dto;

import java.math.BigDecimal;

public class EstrategiaRotaDTO {

    private String bairro;
    private String periodo; // Ex: "17:30-20:00"
    private int totalCorridas;
    private BigDecimal lucroMedio;
    private BigDecimal custoMedioCombustivel;

    // Getters e setters
    public String getBairro() { return bairro; }
    public void setBairro(String bairro) { this.bairro = bairro; }

    public String getPeriodo() { return periodo; }
    public void setPeriodo(String periodo) { this.periodo = periodo; }

    public int getTotalCorridas() { return totalCorridas; }
    public void setTotalCorridas(int totalCorridas) { this.totalCorridas = totalCorridas; }

    public BigDecimal getLucroMedio() { return lucroMedio; }
    public void setLucroMedio(BigDecimal lucroMedio) { this.lucroMedio = lucroMedio; }

    public BigDecimal getCustoMedioCombustivel() { return custoMedioCombustivel; }
    public void setCustoMedioCombustivel(BigDecimal custoMedioCombustivel) { this.custoMedioCombustivel = custoMedioCombustivel; }
}