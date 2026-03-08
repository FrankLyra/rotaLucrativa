package br.com.rotalucrativa.repository;

import br.com.rotalucrativa.domain.Planejamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlanejamentoRepository extends JpaRepository<Planejamento, Long> {
    List<Planejamento> findByMotoristaId(Long motoristaId);
}
