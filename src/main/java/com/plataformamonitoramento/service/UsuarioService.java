package com.plataformamonitoramento.service;

import com.plataformamonitoramento.dto.LoginDTO;
import com.plataformamonitoramento.dto.RegistroDTO;
import com.plataformamonitoramento.model.Usuario;
import com.plataformamonitoramento.repository.UsuarioRepository;
import com.plataformamonitoramento.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public Usuario registrarUsuario(RegistroDTO registroDTO) {
        // Verificar se email já existe
        if (usuarioRepository.existsByEmail(registroDTO.getEmail())) {
            throw new RuntimeException("Email já cadastrado");
        }

        // Criar novo usuário
        Usuario usuario = new Usuario();
        usuario.setNome(registroDTO.getNome());
        usuario.setEmail(registroDTO.getEmail());
        usuario.setSenha(passwordEncoder.encode(registroDTO.getSenha()));

        return usuarioRepository.save(usuario);
    }

    public String autenticarUsuario(LoginDTO loginDTO) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginDTO.getEmail(),
                            loginDTO.getSenha()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            Usuario usuario = (Usuario) authentication.getPrincipal();
            return jwtService.generateToken(usuario);

        } catch (Exception e) {
            throw new RuntimeException("Credenciais inválidas");
        }
    }

    public Usuario buscarUsuarioPorEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }

    public Usuario buscarUsuarioPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }

    @Transactional
    public Usuario atualizarUsuario(Long id, RegistroDTO atualizacaoDTO) {
        Usuario usuario = buscarUsuarioPorId(id);

        if (atualizacaoDTO.getNome() != null) {
            usuario.setNome(atualizacaoDTO.getNome());
        }

        if (atualizacaoDTO.getEmail() != null &&
                !atualizacaoDTO.getEmail().equals(usuario.getEmail())) {

            if (usuarioRepository.existsByEmail(atualizacaoDTO.getEmail())) {
                throw new RuntimeException("Email já está em uso");
            }
            usuario.setEmail(atualizacaoDTO.getEmail());
        }

        if (atualizacaoDTO.getSenha() != null) {
            usuario.setSenha(passwordEncoder.encode(atualizacaoDTO.getSenha()));
        }

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public void deletarUsuario(Long id) {
        Usuario usuario = buscarUsuarioPorId(id);
        usuarioRepository.delete(usuario);
    }

    public boolean verificarCredenciais(String email, String senha) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, senha)
            );
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public Long getUsuarioIdFromEmail(String email) {
        Usuario usuario = buscarUsuarioPorEmail(email);
        return usuario.getId();
    }
}