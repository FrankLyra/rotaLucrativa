package br.com.rotalucrativa.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class AlertaKmVazioDTO {

    private String regiao;
    private BigDecimal kmVazio;
    private String mensagem;
}
