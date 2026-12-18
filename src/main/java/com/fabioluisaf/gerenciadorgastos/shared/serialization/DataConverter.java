package com.fabioluisaf.gerenciadorgastos.shared.serialization;

import com.fabioluisaf.gerenciadorgastos.shared.constantes.FormatoData;
import java.time.LocalDate;
import java.util.Arrays;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class DataConverter implements Converter<String, LocalDate> {

  private static final LeitorTemporal<LocalDate> LEITOR =
      new LeitorTemporal<>(
          Arrays.stream(FormatoData.values()).map(FormatoData::getFormato), LocalDate::from);

  @Override
  public LocalDate convert(String valor) {
    return LEITOR.ler(valor).orElseThrow(() -> new IllegalArgumentException("DATA_INVALIDA"));
  }
}
