package com.plataformamonitoramento.controller;

import com.plataformamonitoramento.model.DadosClimaticos;
import com.plataformamonitoramento.service.DadosClimaticosService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/dados-climaticos")
@RequiredArgsConstructor
@Tag(name = "Dados Climáticos", description = "Gerenciamento de dados climáticos e de qualidade do ar")
public class DadosClimaticosController {

    private final DadosClimaticosService dadosClimaticosService;

    @PostMapping("/cidade/{cidadeId}")
    @Operation(summary = "Coletar e salvar dados climáticos para uma cidade")
    public ResponseEntity<DadosClimaticos> coletarDadosCidade(
            @PathVariable Long cidadeId,
            @AuthenticationPrincipal UserDetails userDetails) {

        DadosClimaticos dados = dadosClimaticosService.coletarESalvarDados(cidadeId);
        return ResponseEntity.ok(dados);
    }

    @GetMapping("/cidade/{cidadeId}")
    @Operation(summary = "Buscar histórico de dados de uma cidade")
    public ResponseEntity<List<DadosClimaticos>> buscarHistoricoCidade(@PathVariable Long cidadeId) {
        List<DadosClimaticos> historico = dadosClimaticosService.buscarHistoricoCidade(cidadeId);
        return ResponseEntity.ok(historico);
    }

    @GetMapping("/cidade/{cidadeId}/recente")
    @Operation(summary = "Buscar dados mais recentes de uma cidade")
    public ResponseEntity<DadosClimaticos> buscarDadosRecentes(@PathVariable Long cidadeId) {
        DadosClimaticos dados = dadosClimaticosService.buscarDadosMaisRecentes(cidadeId);

        if (dados == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(dados);
    }

    @GetMapping("/cidade/{cidadeId}/periodo")
    @Operation(summary = "Buscar dados por período")
    public ResponseEntity<List<DadosClimaticos>> buscarPorPeriodo(
            @PathVariable Long cidadeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {

        List<DadosClimaticos> dados = dadosClimaticosService.buscarHistoricoPeriodo(cidadeId, inicio, fim);
        return ResponseEntity.ok(dados);
    }
}