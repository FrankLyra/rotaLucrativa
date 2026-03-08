package br.com.rotalucrativa.service;

import br.com.rotalucrativa.dto.PainelEstrategicoDTO;

import java.util.List;

public interface PainelEstrategicoService {
    List<PainelEstrategicoDTO> gerarPainel(String cidade);
}