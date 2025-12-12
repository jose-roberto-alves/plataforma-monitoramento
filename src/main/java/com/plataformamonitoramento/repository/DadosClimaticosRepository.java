package com.plataformamonitoramento.repository;

import com.plataformamonitoramento.model.DadosClimaticos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DadosClimaticosRepository extends JpaRepository<DadosClimaticos, Long> {
    List<DadosClimaticos> findByCidadeIdOrderByDataColetaDesc(Long cidadeId);
    List<DadosClimaticos> findByCidadeIdAndDataColetaBetween(Long cidadeId, LocalDateTime inicio, LocalDateTime fim);
}