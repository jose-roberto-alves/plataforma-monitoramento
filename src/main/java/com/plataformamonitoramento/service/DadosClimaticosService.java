package com.plataformamonitoramento.service;

import com.plataformamonitoramento.model.CidadeMonitorada;
import com.plataformamonitoramento.model.DadosClimaticos;
import com.plataformamonitoramento.repository.CidadeRepository;
import com.plataformamonitoramento.repository.DadosClimaticosRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DadosClimaticosService {

    private final DadosClimaticosRepository dadosClimaticosRepository;
    private final CidadeRepository cidadeRepository;
    private final ApiClimaService apiClimaService;

    @Transactional
    public DadosClimaticos coletarESalvarDados(Long cidadeId) {
        CidadeMonitorada cidade = cidadeRepository.findById(cidadeId)
                .orElseThrow(() -> new RuntimeException("Cidade não encontrada"));

        DadosClimaticos dados = apiClimaService.coletarDadosCompletos(
                cidade.getLatitude(),
                cidade.getLongitude()
        );

        dados.setCidade(cidade);
        return dadosClimaticosRepository.save(dados);
    }

    public List<DadosClimaticos> buscarHistoricoCidade(Long cidadeId) {
        return dadosClimaticosRepository.findByCidadeIdOrderByDataColetaDesc(cidadeId);
    }

    public List<DadosClimaticos> buscarHistoricoPeriodo(Long cidadeId, LocalDateTime inicio, LocalDateTime fim) {
        return dadosClimaticosRepository.findByCidadeIdAndDataColetaBetween(cidadeId, inicio, fim);
    }

    public DadosClimaticos buscarDadosMaisRecentes(Long cidadeId) {
        List<DadosClimaticos> dadosRecentes = dadosClimaticosRepository
                .findByCidadeIdOrderByDataColetaDesc(cidadeId);

        return dadosRecentes.isEmpty() ? null : dadosRecentes.get(0);
    }

    @Transactional
    public void deletarDadosAntigos() {
        LocalDateTime umMesAtras = LocalDateTime.now().minusMonths(1);
        // Implementar lógica para deletar dados antigos
        // (Para produção, considere usar uma query personalizada no repository)
    }
}