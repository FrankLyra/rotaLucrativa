package br.com.rotalucrativa.repository;

import br.com.rotalucrativa.domain.Veiculo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {
}