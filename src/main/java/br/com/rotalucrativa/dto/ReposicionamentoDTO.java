package br.com.rotalucrativa.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class ReposicionamentoDTO {

    private String bairroAtual;
    private String bairroSugerido;
    private BigDecimal lucroMedio;
    private String mensagem;
}