package br.com.rotalucrativa.service;

import br.com.rotalucrativa.domain.Planejamento;
import br.com.rotalucrativa.repository.PlanejamentoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlanejamentoService {

    private final PlanejamentoRepository repository;

    public Planejamento salvar(Planejamento planejamento) {
        return repository.save(planejamento);
    }

    public List<Planejamento> listarPorMotorista(Long motoristaId) {
        return repository.findByMotoristaId(motoristaId);
    }
}