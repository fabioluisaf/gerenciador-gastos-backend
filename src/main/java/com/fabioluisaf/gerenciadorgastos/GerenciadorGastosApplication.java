package com.fabioluisaf.gerenciadorgastos;

import com.fabioluisaf.gerenciadorgastos.contas.identidade.DadosLegadosProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(DadosLegadosProperties.class)
public class GerenciadorGastosApplication {

  public static void main(String[] args) {
    SpringApplication.run(GerenciadorGastosApplication.class, args);
  }
}
