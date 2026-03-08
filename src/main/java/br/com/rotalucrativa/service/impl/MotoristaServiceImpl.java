package br.com.rotalucrativa.service.impl;

import br.com.rotalucrativa.domain.Motorista;
import br.com.rotalucrativa.repository.MotoristaRepository;
import br.com.rotalucrativa.service.MotoristaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MotoristaServiceImpl implements MotoristaService {

    private final MotoristaRepository repository;

    @Override
    public Motorista salvar(Motorista motorista) {
        motorista.setDataCriacao(LocalDateTime.now());
        return repository.save(motorista);
    }

    @Override
    public List<Motorista> listar() {
        return repository.findAll();
    }
}
