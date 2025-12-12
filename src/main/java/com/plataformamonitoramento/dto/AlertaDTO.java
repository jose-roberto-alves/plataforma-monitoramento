package com.plataformamonitoramento.dto;

import lombok.Data;

@Data
public class AlertaDTO {
    private String nome;
    private String descricao;
    private String tipo;
    private String parametroCondicao;
    private String operadorComparacao;
    private Double valorThreshold;
    private Long cidadeId;
    private Boolean ativo;
}