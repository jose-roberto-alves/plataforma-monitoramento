package com.plataformamonitoramento.repository;

import com.plataformamonitoramento.model.NotificacaoAlerta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificacaoAlertaRepository extends JpaRepository<NotificacaoAlerta, Long> {
    List<NotificacaoAlerta> findByUsuarioIdOrderByDataNotificacaoDesc(Long usuarioId);
    List<NotificacaoAlerta> findByUsuarioIdAndLidaFalse(Long usuarioId);
    long countByUsuarioIdAndLidaFalse(Long usuarioId);
}