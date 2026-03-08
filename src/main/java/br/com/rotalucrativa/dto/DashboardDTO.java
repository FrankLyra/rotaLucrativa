package br.com.rotalucrativa.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DashboardDTO {

    private BigDecimal ganhoBruto;
    private BigDecimal custoCombustivel;

    //lucro calculado
    private BigDecimal lucroLiquido;

    private BigDecimal kmTotal;
    private BigDecimal kmVazio;

    //metas
    private BigDecimal metaDiaria;
    private BigDecimal realizadoDia;

    private Boolean metaAtingida;
}
