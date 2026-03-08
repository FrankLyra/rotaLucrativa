package br.com.rotalucrativa.service;

import br.com.rotalucrativa.domain.Corrida;
import br.com.rotalucrativa.dto.DashboardMotoristaDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface CorridaService {
    Corrida salvar(Corrida corrida, BigDecimal precoCombustivel);
    List<Corrida> listarTodas();
    Corrida buscarPorId(Long id);
    List<Corrida> buscarPorMotorista(Long motoristaId);
    List<Corrida> obterCorridasPorMotoristaEMes(Long motoristaId, LocalDate data);
    void remover(Long id);
    DashboardMotoristaDTO obterDashboardMotorista(Long motoristaId);
}
