package br.com.rotalucrativa.service.impl;

import br.com.rotalucrativa.domain.Veiculo;
import br.com.rotalucrativa.repository.VeiculoRepository;
import br.com.rotalucrativa.service.VeiculoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VeiculoServiceImpl implements VeiculoService {

    private final VeiculoRepository repository;

    @Override
    public Veiculo salvar(Veiculo veiculo) {
        veiculo.setDataCriacao(LocalDateTime.now());
        return repository.save(veiculo);
    }

    @Override
    public List<Veiculo> listar() {
        return repository.findAll();
    }
}