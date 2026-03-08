package br.com.rotalucrativa.repository;

import br.com.rotalucrativa.domain.Motorista;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MotoristaRepository extends JpaRepository<Motorista, Long> {
}