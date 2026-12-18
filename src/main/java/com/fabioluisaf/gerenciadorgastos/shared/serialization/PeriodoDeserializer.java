package com.fabioluisaf.gerenciadorgastos.shared.serialization;

import com.fabioluisaf.gerenciadorgastos.shared.constantes.FormatoPeriodo;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.Optional;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

public class PeriodoDeserializer extends ValueDeserializer<YearMonth> {

  private static final LeitorTemporal<YearMonth> LEITOR =
      new LeitorTemporal<>(
          Arrays.stream(FormatoPeriodo.values()).map(FormatoPeriodo::getFormato), YearMonth::from);

  @Override
  public YearMonth deserialize(JsonParser parser, DeserializationContext context) {
    final var lido =
        parser.hasToken(JsonToken.VALUE_STRING)
            ? LEITOR.ler(parser.getString())
            : Optional.<YearMonth>empty();

    return lido.isPresent()
        ? lido.get()
        : context.reportInputMismatch(YearMonth.class, "PERIODO_FATURA_INVALIDO");
  }
}
