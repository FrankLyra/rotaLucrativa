package br.com.rotalucrativa.dto;

import java.math.BigDecimal;

public class RotaOtimizadaDTO {

    private String cidade;
    private String bairro;
    private String periodo;
    private int totalCorridas;
    private BigDecimal lucroMedio;
    private BigDecimal custoMedioCombustivel;
    private BigDecimal eficiencia; // lucro / custo

    // Getters e setters
    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }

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

    public BigDecimal getEficiencia() { return eficiencia; }
    public void setEficiencia(BigDecimal eficiencia) { this.eficiencia = eficiencia; }
}