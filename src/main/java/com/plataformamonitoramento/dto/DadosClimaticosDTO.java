package com.plataformamonitoramento.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DadosClimaticosDTO {
    private Long cidadeId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dataColeta;

    private Double temperatura;
    private Double umidade;
    private Double pressao;
    private Double velocidadeVento;
    private String direcaoVento;
    private Double precipitacao;
    private Integer indiceQualidadeAr;
    private Double concentracaoPM25;
    private Double concentracaoPM10;
    private Double concentracaoOzonio;
    private Double concentracaoDioxidoNitrogenio;
    private String categoriaQualidadeAr;
}