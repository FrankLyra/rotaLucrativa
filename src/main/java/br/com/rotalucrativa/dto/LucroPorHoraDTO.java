package br.com.rotalucrativa.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class LucroPorHoraDTO {

    private Integer hora;
    private BigDecimal lucroTotal;
}
