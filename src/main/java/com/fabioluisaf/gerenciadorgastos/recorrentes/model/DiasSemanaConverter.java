package com.fabioluisaf.gerenciadorgastos.recorrentes.model;

import static java.util.stream.Collectors.joining;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.Arrays;
import java.util.List;

@Converter
public class DiasSemanaConverter implements AttributeConverter<List<DiaSemana>, String> {

  private static final String SEPARADOR = ",";

  @Override
  public String convertToDatabaseColumn(List<DiaSemana> dias) {
    return dias == null || dias.isEmpty()
        ? null
        : dias.stream().map(DiaSemana::name).collect(joining(SEPARADOR));
  }

  @Override
  public List<DiaSemana> convertToEntityAttribute(String valor) {
    return valor == null
        ? List.of()
        : Arrays.stream(valor.split(SEPARADOR)).map(DiaSemana::valueOf).toList();
  }
}
