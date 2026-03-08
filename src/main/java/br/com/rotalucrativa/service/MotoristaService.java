package br.com.rotalucrativa.service;

import br.com.rotalucrativa.domain.Motorista;

import java.util.List;
public interface MotoristaService {

    Motorista salvar(Motorista motorista);

    List<Motorista> listar();
}