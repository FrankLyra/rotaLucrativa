package br.com.rotalucrativa.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "veiculo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Veiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "motorista_id")
    private Motorista motorista;

    private String modelo;
    private String placa;


    @Column(name="km_por_litro", nullable = false)
    @Builder.Default
    private BigDecimal kmPorLitro = BigDecimal.ZERO;

    private String combustivel;

    @Column(name = "data_criacao")
    private LocalDateTime dataCriacao;
}