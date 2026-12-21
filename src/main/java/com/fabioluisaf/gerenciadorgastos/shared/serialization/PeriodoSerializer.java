package com.fabioluisaf.gerenciadorgastos.shared.serialization;

import com.fabioluisaf.gerenciadorgastos.shared.constantes.FormatoPeriodo;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

public class PeriodoSerializer extends ValueSerializer<YearMonth> {

  private static final DateTimeFormatter FORMATO =
      DateTimeFormatter.ofPattern(FormatoPeriodo.ANO_MES_HIFEN.getFormato());

  @Override
  public void serialize(YearMonth valor, JsonGenerator generator, SerializationContext context) {
    generator.writeString(valor.format(FORMATO));
  }
}
