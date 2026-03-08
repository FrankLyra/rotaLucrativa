package br.com.rotalucrativa.repository;

import br.com.rotalucrativa.domain.Corrida;
import br.com.rotalucrativa.dto.HeatmapDTO;
import br.com.rotalucrativa.dto.LucroPorHoraDTO;
import br.com.rotalucrativa.dto.RankingRegiaoDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface CorridaRepository extends JpaRepository<Corrida, Long> {

    @Query("""
    SELECT new br.com.rotalucrativa.dto.RankingRegiaoDTO(
        c.bairroDestino,
        SUM(c.lucro),
        COUNT(c)
    )
    FROM Corrida c
    WHERE c.motorista.id = :motoristaId
    AND c.dataHora BETWEEN :inicio AND :fim
    GROUP BY c.bairroDestino
    ORDER BY SUM(c.lucro) DESC
    """)
    List<RankingRegiaoDTO> rankingRegioes(
            Long motoristaId,
            LocalDateTime inicio,
            LocalDateTime fim
    );


    @Query("""
    SELECT new br.com.rotalucrativa.dto.LucroPorHoraDTO(
        HOUR(c.dataHora),
        SUM(c.lucro)
    )
    FROM Corrida c
    WHERE c.motorista.id = :motoristaId
    AND c.dataHora BETWEEN :inicio AND :fim
    GROUP BY HOUR(c.dataHora)
    ORDER BY HOUR(c.dataHora)
    """)
    List<LucroPorHoraDTO> lucroPorHora(
            Long motoristaId,
            LocalDateTime inicio,
            LocalDateTime fim
    );


    @Query("""
    SELECT new br.com.rotalucrativa.dto.HeatmapDTO(
        c.bairroDestino,
        COUNT(c)
    )
    FROM Corrida c
    WHERE c.dataHora BETWEEN :inicio AND :fim
    GROUP BY c.bairroDestino
    ORDER BY COUNT(c) DESC
    """)
    List<HeatmapDTO> heatmapCorridas(
            LocalDateTime inicio,
            LocalDateTime fim
    );


    @Query("""
        SELECT c FROM Corrida c
        WHERE c.motorista.id = :motoristaId
        AND c.dataHora BETWEEN :inicio AND :fim
        ORDER BY c.dataHora
    """)
    List<Corrida> findByMotoristaIdAndPeriodo(
            @Param("motoristaId") Long motoristaId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim
    );

    List<Corrida> findTop20ByMotoristaIdOrderByDataHoraDesc(Long motoristaId);

    @Query("""
    SELECT c.bairroDestino,
           SUM(c.lucro),
           COUNT(c)
    FROM Corrida c
    WHERE c.motorista.id = :motoristaId
      AND DATE(c.dataHora) BETWEEN :inicio AND :fim
    GROUP BY c.bairroDestino
    ORDER BY SUM(c.lucro) DESC
""")
    List<Object[]> rankingRegioes(Long motoristaId, LocalDate inicio, LocalDate fim);

    List<Corrida> findByMotoristaIdAndDataHoraBetween(
            Long motoristaId,
            LocalDateTime inicio,
            LocalDateTime fim
    );

    List<Corrida> findByMotoristaId(Long motoristaId);

   /* List<Corrida> findByMotoristaIdAndData(Long motoristaId, LocalDate data);*/

    // Buscar corridas de um motorista em uma data específica
    @Query("SELECT c FROM Corrida c WHERE c.motorista.id = :motoristaId AND DATE(c.dataHora) = :data")
    List<Corrida> findByMotoristaIdAndData(@Param("data") LocalDate data, @Param("motoristaId") Long motoristaId);

    // Para o serviço de estratégia (últimos N dias)
    @Query("SELECT c FROM Corrida c WHERE c.motorista.id = :motoristaId AND c.dataHora >= :dataInicial")
    List<Corrida> findByMotoristaIdAndUltimosDias(@Param("motoristaId") Long motoristaId,
                                                  @Param("dataInicial") LocalDateTime dataInicial);

    // Conveniência para chamar pelo serviço de estratégia
    default List<Corrida> findByMotoristaIdAndUltimosDias(Long motoristaId, int dias) {
        LocalDateTime dataInicial = LocalDateTime.now().minusDays(dias);
        return findByMotoristaIdAndUltimosDias(motoristaId, dataInicial);
    }
}
