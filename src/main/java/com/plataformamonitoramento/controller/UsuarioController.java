package com.plataformamonitoramento.controller;

import com.plataformamonitoramento.dto.RegistroDTO;
import com.plataformamonitoramento.model.Usuario;
import com.plataformamonitoramento.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuários", description = "Gerenciamento de usuários")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping("/me")
    @Operation(summary = "Obter informações do usuário logado")
    public ResponseEntity<Map<String, Object>> getUsuarioAtual(
            @AuthenticationPrincipal UserDetails userDetails) {

        Usuario usuario = usuarioService.buscarUsuarioPorEmail(userDetails.getUsername());

        Map<String, Object> response = new HashMap<>();
        response.put("id", usuario.getId());
        response.put("nome", usuario.getNome());
        response.put("email", usuario.getEmail());
        response.put("dataCadastro", usuario.getDataCadastro());

        return ResponseEntity.ok(response);
    }

    @PutMapping("/me")
    @Operation(summary = "Atualizar informações do usuário logado")
    public ResponseEntity<Map<String, String>> atualizarUsuarioAtual(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody RegistroDTO atualizacaoDTO) {

        Usuario usuario = usuarioService.buscarUsuarioPorEmail(userDetails.getUsername());
        usuarioService.atualizarUsuario(usuario.getId(), atualizacaoDTO);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Usuário atualizado com sucesso");

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/me")
    @Operation(summary = "Deletar conta do usuário logado")
    public ResponseEntity<Map<String, String>> deletarUsuarioAtual(
            @AuthenticationPrincipal UserDetails userDetails) {

        Usuario usuario = usuarioService.buscarUsuarioPorEmail(userDetails.getUsername());
        usuarioService.deletarUsuario(usuario.getId());

        Map<String, String> response = new HashMap<>();
        response.put("message", "Conta deletada com sucesso");

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')") // Apenas admin pode buscar outros usuários
    @Operation(summary = "Buscar usuário por ID (apenas admin)")
    public ResponseEntity<Usuario> buscarUsuarioPorId(@PathVariable Long id) {
        Usuario usuario = usuarioService.buscarUsuarioPorId(id);
        return ResponseEntity.ok(usuario);
    }

    @GetMapping("/email/{email}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Buscar usuário por email (apenas admin)")
    public ResponseEntity<Usuario> buscarUsuarioPorEmail(@PathVariable String email) {
        Usuario usuario = usuarioService.buscarUsuarioPorEmail(email);
        return ResponseEntity.ok(usuario);
    }
}