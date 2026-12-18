package com.fabioluisaf.gerenciadorgastos.shared.serialization;

import com.fabioluisaf.gerenciadorgastos.shared.constantes.FormatoPeriodo;
import java.time.YearMonth;
import java.util.Arrays;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class PeriodoConverter implements Converter<String, YearMonth> {

  private static final LeitorTemporal<YearMonth> LEITOR =
      new LeitorTemporal<>(
          Arrays.stream(FormatoPeriodo.values())
              .map(FormatoPeriodo::getFormato)
              .filter(formato -> !formato.contains("/")),
          YearMonth::from);

  @Override
  public YearMonth convert(String valor) {
    return LEITOR.ler(valor).orElseThrow(() -> new IllegalArgumentException("PERIODO_INVALIDO"));
  }
}
