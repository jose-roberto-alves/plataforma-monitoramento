package com.plataformamonitoramento.repository;

import com.plataformamonitoramento.model.CidadeMonitorada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CidadeRepository extends JpaRepository<CidadeMonitorada, Long> {
    List<CidadeMonitorada> findByUsuarioId(Long usuarioId);
    List<CidadeMonitorada> findByUsuarioEmail(String email);
    boolean existsByNomeAndPaisAndUsuarioId(String nome, String pais, Long usuarioId);
}