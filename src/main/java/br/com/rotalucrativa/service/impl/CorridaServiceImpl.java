package br.com.rotalucrativa.service.impl;

import br.com.rotalucrativa.domain.Corrida;
import br.com.rotalucrativa.domain.Veiculo;
import br.com.rotalucrativa.dto.DashboardMotoristaDTO;
import br.com.rotalucrativa.dto.GraficoDiarioDTO;
import br.com.rotalucrativa.repository.CorridaRepository;
import br.com.rotalucrativa.repository.VeiculoRepository;
import br.com.rotalucrativa.service.CorridaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CorridaServiceImpl implements CorridaService {

    @Autowired
    private CorridaRepository repository;

    @Autowired
    private VeiculoRepository veiculoRepository;




    @Override
    public List<Corrida> obterCorridasPorMotoristaEMes(Long motoristaId, LocalDate data) {
        // Busca todas as corridas do motorista no mesmo dia
        return repository.findByMotoristaIdAndData(data, motoristaId);
    }

    @Override
    public DashboardMotoristaDTO obterDashboardMotorista(Long motoristaId) {
        List<Corrida> corridas = repository.findByMotoristaId(motoristaId);

        BigDecimal totalLucro = corridas.stream()
                .map(c -> c.getLucro() != null ? c.getLucro() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalCombustivel = corridas.stream()
                .map(c -> c.getCustoCombustivel() != null ? c.getCustoCombustivel() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        DashboardMotoristaDTO dto = new DashboardMotoristaDTO();
        dto.setMotoristaId(motoristaId);
        dto.setTotalCorridas(corridas.size());
        dto.setTotalLucro(totalLucro);
        dto.setTotalCombustivelGasto(totalCombustivel);

        return dto;
    }

    @Override
    public Corrida salvar(Corrida corrida, BigDecimal precoCombustivel) {
        // Buscar veículo completo do banco
        Veiculo veiculo = veiculoRepository.findById(corrida.getVeiculo().getId())
                .orElseThrow(() -> new IllegalArgumentException("Veículo não encontrado"));

        // Garantir kmPorLitro
        BigDecimal kmPorLitro = veiculo.getKmPorLitro();
        if (kmPorLitro == null || kmPorLitro.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Km/L do veículo deve ser maior que zero!");
        }

        // Garantir km e valor
        BigDecimal km = Optional.ofNullable(corrida.getKm()).orElse(BigDecimal.ZERO);
        BigDecimal valor = Optional.ofNullable(corrida.getValor()).orElse(BigDecimal.ZERO);
        precoCombustivel = precoCombustivel != null ? precoCombustivel : BigDecimal.ZERO;

        // Calcular litros, custo e lucro
        BigDecimal litros = km.divide(kmPorLitro, 2, RoundingMode.HALF_UP);
        BigDecimal custo = litros.multiply(precoCombustivel);
        BigDecimal lucro = valor.subtract(custo);

        // Atualizar corrida
        corrida.setVeiculo(veiculo);
        corrida.setCustoCombustivel(custo);
        corrida.setLucro(lucro);
        corrida.setDataHora(LocalDateTime.now());
        corrida.setBairroDestino(corrida.getBairroDestino());

        return repository.save(corrida);
    }

    @Override
    public List<Corrida> listarTodas() {
        return repository.findAll();
    }

    @Override
    public Corrida buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Corrida não encontrada"));
    }

    @Override
    public List<Corrida> buscarPorMotorista(Long motoristaId) {
        return repository.findByMotoristaId(motoristaId);
    }

    @Override
    public void remover(Long id) {
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("Corrida não encontrada para remoção");
        }
        repository.deleteById(id);
    }
}