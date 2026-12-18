package com.fabioluisaf.gerenciadorgastos.shared.serialization;

import com.fabioluisaf.gerenciadorgastos.shared.constantes.FormatoData;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

public class DataDeserializer extends ValueDeserializer<LocalDate> {

  private static final LeitorTemporal<LocalDate> LEITOR =
      new LeitorTemporal<>(
          Arrays.stream(FormatoData.values()).map(FormatoData::getFormato), LocalDate::from);

  @Override
  public LocalDate deserialize(JsonParser parser, DeserializationContext context) {
    final var lido =
        parser.hasToken(JsonToken.VALUE_STRING)
            ? LEITOR.ler(parser.getString())
            : Optional.<LocalDate>empty();

    return lido.isPresent()
        ? lido.get()
        : context.reportInputMismatch(LocalDate.class, "DATA_INVALIDA");
  }
}
