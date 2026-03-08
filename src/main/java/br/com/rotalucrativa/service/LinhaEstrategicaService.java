package br.com.rotalucrativa.service;

import br.com.rotalucrativa.domain.Corrida;
import br.com.rotalucrativa.dto.LinhaEstrategicaDTO;

import java.time.LocalDate;
import java.util.List;

public interface LinhaEstrategicaService {
    LinhaEstrategicaDTO validarLinhaEstrategica(List<Corrida> corridas, LocalDate data);
}