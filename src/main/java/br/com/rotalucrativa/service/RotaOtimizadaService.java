package br.com.rotalucrativa.service;

import br.com.rotalucrativa.dto.RotaOtimizadaDTO;
import java.util.List;

public interface RotaOtimizadaService {
    List<RotaOtimizadaDTO> gerarRotaOtimizada(String cidade);
}