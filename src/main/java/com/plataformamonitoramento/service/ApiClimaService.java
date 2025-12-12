package com.plataformamonitoramento.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.plataformamonitoramento.model.DadosClimaticos;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class ApiClimaService {

    private final WebClient.Builder webClientBuilder;

    @Value("${app.api.open-meteo.url}")
    private String openMeteoUrl;

    @Value("${app.api.qualidade-ar.url}")
    private String qualidadeArUrl;

    // Método auxiliar para criar ObjectMapper quando necessário
    private ObjectMapper createObjectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        return objectMapper;
    }

    // Configurar WebClient para APIs externas
    public JsonNode buscarDadosClimaticosOpenMeteo(Double latitude, Double longitude) {
        String url = String.format("%s?latitude=%s&longitude=%s&current=temperature_2m,relative_humidity_2m,pressure_msl,wind_speed_10m,wind_direction_10m,precipitation&timezone=America/Sao_Paulo",
                openMeteoUrl, latitude, longitude);

        try {
            return webClientBuilder.build()
                    .get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();
        } catch (Exception e) {
            System.err.println("Erro ao buscar dados climáticos: " + e.getMessage());
            return null;
        }
    }

    public JsonNode buscarQualidadeAr(Double latitude, Double longitude) {
        String url = String.format("%s?latitude=%s&longitude=%s&current=us_aqi,pm10,pm2_5,ozone,nitrogen_dioxide",
                qualidadeArUrl, latitude, longitude);

        try {
            return webClientBuilder.build()
                    .get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();
        } catch (Exception e) {
            System.err.println("Erro ao buscar dados de qualidade do ar: " + e.getMessage());
            return null;
        }
    }

    public DadosClimaticos coletarDadosCompletos(Double latitude, Double longitude) {
        DadosClimaticos dados = new DadosClimaticos();
        dados.setDataColeta(LocalDateTime.now());

        try {
            // Buscar dados climáticos
            JsonNode dadosClima = buscarDadosClimaticosOpenMeteo(latitude, longitude);
            processarDadosClimaticos(dados, dadosClima);

            // Buscar dados de qualidade do ar
            JsonNode dadosQualidadeAr = buscarQualidadeAr(latitude, longitude);
            processarDadosQualidadeAr(dados, dadosQualidadeAr);

        } catch (Exception e) {
            System.err.println("Erro ao coletar dados completos: " + e.getMessage());
            // Cria dados de exemplo para demonstração
            criarDadosDemonstracao(dados);
        }

        return dados;
    }

    // Método para criar dados de demonstração se a API falhar
    private void criarDadosDemonstracao(DadosClimaticos dados) {
        dados.setTemperatura(25.5);
        dados.setUmidade(65.0);
        dados.setPressao(1013.0);
        dados.setVelocidadeVento(12.5);
        dados.setDirecaoVento("180");
        dados.setPrecipitacao(0.0);
        dados.setIndiceQualidadeAr(45);
        dados.setCategoriaQualidadeAr("Boa");
        dados.setConcentracaoPM25(10.2);
        dados.setConcentracaoPM10(15.8);
        dados.setConcentracaoOzonio(45.3);
        dados.setConcentracaoDioxidoNitrogenio(22.1);
    }

    private void processarDadosClimaticos(DadosClimaticos dados, JsonNode dadosClima) {
        if (dadosClima != null && dadosClima.has("current")) {
            JsonNode current = dadosClima.get("current");

            if (current.has("temperature_2m")) {
                dados.setTemperatura(current.get("temperature_2m").asDouble());
            }

            if (current.has("relative_humidity_2m")) {
                dados.setUmidade(current.get("relative_humidity_2m").asDouble());
            }

            if (current.has("pressure_msl")) {
                dados.setPressao(current.get("pressure_msl").asDouble());
            }

            if (current.has("wind_speed_10m")) {
                dados.setVelocidadeVento(current.get("wind_speed_10m").asDouble());
            }

            if (current.has("wind_direction_10m")) {
                dados.setDirecaoVento(String.valueOf(current.get("wind_direction_10m").asDouble()));
            }

            if (current.has("precipitation")) {
                dados.setPrecipitacao(current.get("precipitation").asDouble());
            }
        } else {
            // Se não conseguir dados reais, usa dados de demonstração
            criarDadosDemonstracao(dados);
        }
    }

    private void processarDadosQualidadeAr(DadosClimaticos dados, JsonNode dadosQualidadeAr) {
        if (dadosQualidadeAr != null && dadosQualidadeAr.has("current")) {
            JsonNode current = dadosQualidadeAr.get("current");

            if (current.has("us_aqi")) {
                int aqi = current.get("us_aqi").asInt();
                dados.setIndiceQualidadeAr(aqi);
                dados.setCategoriaQualidadeAr(determinarCategoriaQualidadeAr(aqi));
            }

            if (current.has("pm2_5")) {
                dados.setConcentracaoPM25(current.get("pm2_5").asDouble());
            }

            if (current.has("pm10")) {
                dados.setConcentracaoPM10(current.get("pm10").asDouble());
            }

            if (current.has("ozone")) {
                dados.setConcentracaoOzonio(current.get("ozone").asDouble());
            }

            if (current.has("nitrogen_dioxide")) {
                dados.setConcentracaoDioxidoNitrogenio(current.get("nitrogen_dioxide").asDouble());
            }
        }
    }

    private String determinarCategoriaQualidadeAr(int aqi) {
        if (aqi <= 50) {
            return "Boa";
        } else if (aqi <= 100) {
            return "Moderada";
        } else if (aqi <= 150) {
            return "Ruim para grupos sensíveis";
        } else if (aqi <= 200) {
            return "Ruim";
        } else if (aqi <= 300) {
            return "Muito Ruim";
        } else {
            return "Perigosa";
        }
    }

    // Método para histórico de dados (últimos 7 dias)
    public JsonNode buscarHistoricoClimaticos(Double latitude, Double longitude) {
        LocalDateTime hoje = LocalDateTime.now();
        LocalDateTime umaSemanaAtras = hoje.minusDays(7);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String startDate = umaSemanaAtras.format(formatter);
        String endDate = hoje.format(formatter);

        String url = String.format("%s?latitude=%s&longitude=%s&start_date=%s&end_date=%s&hourly=temperature_2m,relative_humidity_2m,pressure_msl,wind_speed_10m,precipitation",
                openMeteoUrl, latitude, longitude, startDate, endDate);

        try {
            return webClientBuilder.build()
                    .get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();
        } catch (Exception e) {
            System.err.println("Erro ao buscar histórico climático: " + e.getMessage());
            return null;
        }
    }

    // Método simples para teste
    public String testarConexao() {
        try {
            JsonNode dados = buscarDadosClimaticosOpenMeteo(-23.5505, -46.6333);
            if (dados != null) {
                return "✅ Conexão com API Open-Meteo estabelecida com sucesso!";
            } else {
                return "⚠️ API não respondeu, usando dados de demonstração.";
            }
        } catch (Exception e) {
            return "❌ Erro na conexão com API: " + e.getMessage();
        }
    }
}