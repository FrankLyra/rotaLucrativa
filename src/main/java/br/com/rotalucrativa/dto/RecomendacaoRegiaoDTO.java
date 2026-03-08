package br.com.rotalucrativa.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RecomendacaoRegiaoDTO {

    private String regiao;
    private String tipo; // BOA, ALERTA, OPORTUNIDADE
    private String mensagem;
}
