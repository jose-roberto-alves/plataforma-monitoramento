package com.plataformamonitoramento.dto;

import lombok.Data;

@Data
public class CidadeDTO {
    private String nome;
    private String pais;
    private String estado;
    private Double latitude;
    private Double longitude;
}