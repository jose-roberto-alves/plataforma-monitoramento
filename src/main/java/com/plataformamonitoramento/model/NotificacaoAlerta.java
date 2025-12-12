package com.plataformamonitoramento.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "notificacoes_alerta")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificacaoAlerta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String mensagem;

    @Column(name = "data_notificacao")
    private LocalDateTime dataNotificacao;

    @Column(name = "lida")
    private Boolean lida = false;

    @ManyToOne
    @JoinColumn(name = "alerta_id", nullable = false)
    private Alerta alerta;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "cidade_id")
    private CidadeMonitorada cidade;

    @PrePersist
    protected void onCreate() {
        dataNotificacao = LocalDateTime.now();
    }
}