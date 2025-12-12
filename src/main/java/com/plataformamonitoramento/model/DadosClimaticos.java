package com.plataformamonitoramento.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "dados_climaticos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DadosClimaticos {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "data_coleta", nullable = false)
    private LocalDateTime dataColeta;

    private Double temperatura; // em Celsius
    private Double umidade; // porcentagem
    private Double pressao; // hPa
    private Double velocidadeVento; // m/s
    private String direcaoVento; // graus
    private Double precipitacao; // mm

    // Dados de qualidade do ar
    @Column(name = "indice_qualidade_ar")
    private Integer indiceQualidadeAr;

    @Column(name = "concentracao_pm25")
    private Double concentracaoPM25; // µg/m³

    @Column(name = "concentracao_pm10")
    private Double concentracaoPM10; // µg/m³

    @Column(name = "concentracao_ozonio")
    private Double concentracaoOzonio; // µg/m³

    @Column(name = "concentracao_dioxido_nitrogenio")
    private Double concentracaoDioxidoNitrogenio; // µg/m³

    @Column(name = "categoria_qualidade_ar")
    private String categoriaQualidadeAr;

    @ManyToOne
    @JoinColumn(name = "cidade_id", nullable = false)
    private CidadeMonitorada cidade;

    // Construtor simplificado para testes
    public DadosClimaticos(LocalDateTime dataColeta, Double temperatura, Double umidade) {
        this.dataColeta = dataColeta;
        this.temperatura = temperatura;
        this.umidade = umidade;
    }
}