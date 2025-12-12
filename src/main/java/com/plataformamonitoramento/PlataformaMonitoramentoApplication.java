package com.plataformamonitoramento;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PlataformaMonitoramentoApplication {

	public static void main(String[] args) {
		SpringApplication.run(PlataformaMonitoramentoApplication.class, args);
	}
}