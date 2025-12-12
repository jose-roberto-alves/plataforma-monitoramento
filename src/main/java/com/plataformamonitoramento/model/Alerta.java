package com.plataformamonitoramento.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "alertas")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Alerta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    private String descricao;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TipoAlerta tipo;

    @Column(name = "parametro_condicao")
    private String parametroCondicao; // Ex: "temperatura", "qualidade_ar", "umidade"

    @Column(name = "operador_comparacao")
    private String operadorComparacao; // Ex: ">", "<", "=", ">=", "<="

    @Column(name = "valor_threshold")
    private Double valorThreshold;

    @Column(name = "ativo")
    private Boolean ativo = true;

    @Column(name = "data_criacao")
    private LocalDateTime dataCriacao;

    @Column(name = "ultima_verificacao")
    private LocalDateTime ultimaVerificacao;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "cidade_id")
    private CidadeMonitorada cidadeMonitorada;

    @PrePersist
    protected void onCreate() {
        dataCriacao = LocalDateTime.now();
        ultimaVerificacao = LocalDateTime.now();
    }

    public enum TipoAlerta {
        TEMPERATURA,
        QUALIDADE_AR,
        UMIDADE,
        PRESSAO,
        VELOCIDADE_VENTO,
        PRECIPITACAO
    }
}