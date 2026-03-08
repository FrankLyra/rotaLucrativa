package br.com.rotalucrativa.domain;

import br.com.rotalucrativa.AppCorrida;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "corrida")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Corrida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "motorista_id")
    private Motorista motorista;

    @ManyToOne
    @JoinColumn(name = "veiculo_id")
    private Veiculo veiculo;

    private BigDecimal km;
    private BigDecimal valor;

    @Column(name = "bairro_origem")
    private String bairroOrigem;

    @Column(name = "bairro_destino")
    private String bairroDestino;

    @Enumerated(EnumType.STRING)
    private AppCorrida app;

    @Column(name = "custo_combustivel")
    private BigDecimal custoCombustivel;

    private BigDecimal lucro;

    @Column(name = "data_hora")
    private LocalDateTime dataHora;

}