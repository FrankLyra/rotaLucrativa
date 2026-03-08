package br.com.rotalucrativa.service;

import br.com.rotalucrativa.domain.Corrida;
import br.com.rotalucrativa.dto.AjusteDTO;
import br.com.rotalucrativa.dto.EstrategiaRotaDTO;
import br.com.rotalucrativa.repository.CorridaRepository;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface EstrategiaService {

    List<EstrategiaRotaDTO> gerarEstrategiaPorBairro(String cidade, String periodo);
    AjusteDTO ajustar(Long motoristaId);

}