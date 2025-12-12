package com.plataformamonitoramento.controller;

import com.plataformamonitoramento.model.CidadeMonitorada;
import com.plataformamonitoramento.service.CidadeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cidades")
@RequiredArgsConstructor
@Tag(name = "Cidades Monitoradas", description = "Gerenciamento de cidades monitoradas")
public class CidadeController {

    private final CidadeService cidadeService;

    @GetMapping
    @Operation(summary = "Listar cidades do usuário")
    public ResponseEntity<List<CidadeMonitorada>> listarCidades(
            @AuthenticationPrincipal UserDetails userDetails) {
        // Em uma implementação real, buscar ID do usuário a partir do token
        List<CidadeMonitorada> cidades = cidadeService.listarCidadesPorUsuario(1L); // Exemplo
        return ResponseEntity.ok(cidades);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar cidade por ID")
    public ResponseEntity<CidadeMonitorada> buscarPorId(@PathVariable Long id) {
        CidadeMonitorada cidade = cidadeService.buscarPorId(id);
        return ResponseEntity.ok(cidade);
    }

    @PostMapping
    @Operation(summary = "Cadastrar nova cidade")
    public ResponseEntity<CidadeMonitorada> cadastrarCidade(
            @RequestBody CidadeMonitorada cidade,
            @AuthenticationPrincipal UserDetails userDetails) {
        CidadeMonitorada novaCidade = cidadeService.cadastrarCidade(cidade, userDetails.getUsername());
        return ResponseEntity.ok(novaCidade);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar cidade")
    public ResponseEntity<CidadeMonitorada> atualizarCidade(
            @PathVariable Long id,
            @RequestBody CidadeMonitorada cidadeAtualizada) {
        CidadeMonitorada cidade = cidadeService.atualizarCidade(id, cidadeAtualizada);
        return ResponseEntity.ok(cidade);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar cidade")
    public ResponseEntity<Void> deletarCidade(@PathVariable Long id) {
        cidadeService.deletarCidade(id);
        return ResponseEntity.noContent().build();
    }
}