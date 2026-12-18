package com.fabioluisaf.gerenciadorgastos.contas.identidade;

import java.util.Locale;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "api.identidade")
public record DadosLegadosProperties(String donoDadosLegados) {

  public DadosLegadosProperties {
    donoDadosLegados =
        donoDadosLegados == null || donoDadosLegados.isBlank()
            ? null
            : donoDadosLegados.trim().toLowerCase(Locale.ROOT);
  }
}
