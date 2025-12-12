package com.plataformamonitoramento.service;

import com.plataformamonitoramento.model.CidadeMonitorada;
import com.plataformamonitoramento.model.Usuario;
import com.plataformamonitoramento.repository.CidadeRepository;
import com.plataformamonitoramento.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CidadeService {

    private final CidadeRepository cidadeRepository;
    private final UsuarioRepository usuarioRepository;

    public List<CidadeMonitorada> listarCidadesPorUsuario(Long usuarioId) {
        return cidadeRepository.findByUsuarioId(usuarioId);
    }

    public CidadeMonitorada buscarPorId(Long id) {
        return cidadeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cidade não encontrada"));
    }

    @Transactional
    public CidadeMonitorada cadastrarCidade(CidadeMonitorada cidade, String usuarioEmail) {
        Usuario usuario = usuarioRepository.findByEmail(usuarioEmail)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        // Verificar se cidade já está cadastrada para o usuário
        if (cidadeRepository.existsByNomeAndPaisAndUsuarioId(
                cidade.getNome(), cidade.getPais(), usuario.getId())) {
            throw new RuntimeException("Cidade já cadastrada para este usuário");
        }

        cidade.setUsuario(usuario);
        return cidadeRepository.save(cidade);
    }

    @Transactional
    public CidadeMonitorada atualizarCidade(Long id, CidadeMonitorada cidadeAtualizada) {
        CidadeMonitorada cidadeExistente = buscarPorId(id);

        cidadeExistente.setNome(cidadeAtualizada.getNome());
        cidadeExistente.setPais(cidadeAtualizada.getPais());
        cidadeExistente.setEstado(cidadeAtualizada.getEstado());
        cidadeExistente.setLatitude(cidadeAtualizada.getLatitude());
        cidadeExistente.setLongitude(cidadeAtualizada.getLongitude());

        return cidadeRepository.save(cidadeExistente);
    }

    @Transactional
    public void deletarCidade(Long id) {
        CidadeMonitorada cidade = buscarPorId(id);
        cidadeRepository.delete(cidade);
    }
}