package com.fabioluisaf.gerenciadorgastos.shared.serialization;

import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.TemporalQuery;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

final class LeitorTemporal<T> {

  private final List<DateTimeFormatter> formatos;
  private final TemporalQuery<T> tipo;

  LeitorTemporal(Stream<String> formatos, TemporalQuery<T> tipo) {
    this.formatos =
        formatos
            .map(formato ->
                DateTimeFormatter.ofPattern(formato).withResolverStyle(ResolverStyle.STRICT))
            .toList();
    this.tipo = tipo;
  }

  Optional<T> ler(String valor) {
    return formatos.stream().flatMap(formato -> ler(valor, formato).stream()).findFirst();
  }

  private Optional<T> ler(String valor, DateTimeFormatter formato) {
    try {
      return Optional.of(formato.parse(valor, tipo));
    } catch (DateTimeParseException _) {
      return Optional.empty();
    }
  }
}
