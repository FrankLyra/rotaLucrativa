package br.com.rotalucrativa.service;

import br.com.rotalucrativa.domain.Veiculo;

import java.util.List;

public interface VeiculoService {

    Veiculo salvar(Veiculo veiculo);

    List<Veiculo> listar();
}