package com.plataformamonitoramento.config;

import com.plataformamonitoramento.model.*;
import com.plataformamonitoramento.repository.*;
import com.plataformamonitoramento.service.ApiClimaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class ScheduledTasks {

    private final CidadeRepository cidadeRepository;
    private final DadosClimaticosRepository dadosClimaticosRepository;
    private final AlertaRepository alertaRepository;
    private final NotificacaoAlertaRepository notificacaoAlertaRepository;
    private final ApiClimaService apiClimaService;

    /**
     * Método 1: Atualização periódica de dados climáticos (a cada 30 minutos)
     * Usando @Scheduled(fixedRate = ...)
     */
    @Scheduled(fixedRate = 30 * 60 * 1000) // 30 minutos em milissegundos
    @Transactional
    public void atualizarDadosClimaticos() {
        log.info("Iniciando atualização periódica de dados climáticos...");

        List<CidadeMonitorada> cidades = cidadeRepository.findAll();
        int atualizacoes = 0;

        for (CidadeMonitorada cidade : cidades) {
            try {
                DadosClimaticos dados = apiClimaService.coletarDadosCompletos(
                        cidade.getLatitude(),
                        cidade.getLongitude()
                );
                dados.setCidade(cidade);
                dadosClimaticosRepository.save(dados);

                cidade.setUltimaAtualizacao(LocalDateTime.now());
                cidadeRepository.save(cidade);

                atualizacoes++;
                log.debug("Dados atualizados para cidade: {}", cidade.getNome());

            } catch (Exception e) {
                log.error("Erro ao atualizar dados para cidade {}: {}",
                        cidade.getNome(), e.getMessage());
            }
        }

        log.info("Atualização periódica concluída. {} cidades atualizadas.", atualizacoes);
    }

    /**
     * Método 2: Verificação de alertas (a cada hora)
     * Usando @Scheduled(cron = "...")
     */
    @Scheduled(cron = "0 0 * * * *") // A cada hora, no minuto 0
    @Transactional
    public void verificarAlertas() {
        log.info("Iniciando verificação de alertas...");

        List<Alerta> alertasAtivos = alertaRepository.findByAtivoTrue();
        int alertasDisparados = 0;

        for (Alerta alerta : alertasAtivos) {
            try {
                // Buscar dados mais recentes da cidade
                List<DadosClimaticos> dadosRecentes = dadosClimaticosRepository
                        .findByCidadeIdOrderByDataColetaDesc(alerta.getCidadeMonitorada().getId());

                if (dadosRecentes.isEmpty()) {
                    continue;
                }

                DadosClimaticos dadosAtuais = dadosRecentes.get(0);
                boolean condicaoAtendida = verificarCondicaoAlerta(alerta, dadosAtuais);

                if (condicaoAtendida) {
                    criarNotificacaoAlerta(alerta, dadosAtuais);
                    alertasDisparados++;
                    log.info("Alerta disparado: {} - {}", alerta.getNome(), alerta.getUsuario().getEmail());
                }

                alerta.setUltimaVerificacao(LocalDateTime.now());
                alertaRepository.save(alerta);

            } catch (Exception e) {
                log.error("Erro ao verificar alerta {}: {}", alerta.getId(), e.getMessage());
            }
        }

        log.info("Verificação de alertas concluída. {} alertas disparados.", alertasDisparados);
    }

    private boolean verificarCondicaoAlerta(Alerta alerta, DadosClimaticos dados) {
        Double valorAtual = obterValorPorParametro(alerta.getParametroCondicao(), dados);

        if (valorAtual == null) {
            return false;
        }

        return switch (alerta.getOperadorComparacao()) {
            case ">" -> valorAtual > alerta.getValorThreshold();
            case "<" -> valorAtual < alerta.getValorThreshold();
            case "=" -> Math.abs(valorAtual - alerta.getValorThreshold()) < 0.1;
            case ">=" -> valorAtual >= alerta.getValorThreshold();
            case "<=" -> valorAtual <= alerta.getValorThreshold();
            default -> false;
        };
    }

    private Double obterValorPorParametro(String parametro, DadosClimaticos dados) {
        return switch (parametro.toLowerCase()) {
            case "temperatura" -> dados.getTemperatura();
            case "umidade" -> dados.getUmidade();
            case "pressao" -> dados.getPressao();
            case "velocidade_vento" -> dados.getVelocidadeVento();
            case "precipitacao" -> dados.getPrecipitacao();
            case "qualidade_ar" -> dados.getIndiceQualidadeAr() != null ?
                    dados.getIndiceQualidadeAr().doubleValue() : null;
            case "pm25" -> dados.getConcentracaoPM25();
            case "pm10" -> dados.getConcentracaoPM10();
            default -> null;
        };
    }

    private void criarNotificacaoAlerta(Alerta alerta, DadosClimaticos dados) {
        NotificacaoAlerta notificacao = new NotificacaoAlerta();
        notificacao.setAlerta(alerta);
        notificacao.setUsuario(alerta.getUsuario());
        notificacao.setCidade(alerta.getCidadeMonitorada());

        String mensagem = String.format(
                "Alerta: %s - Condição atendida: %s %s %.1f (Valor atual: %.1f)",
                alerta.getNome(),
                alerta.getParametroCondicao(),
                alerta.getOperadorComparacao(),
                alerta.getValorThreshold(),
                obterValorPorParametro(alerta.getParametroCondicao(), dados)
        );

        notificacao.setMensagem(mensagem);
        notificacaoAlertaRepository.save(notificacao);
    }
}