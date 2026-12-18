package com.fabioluisaf.gerenciadorgastos.recorrentes.model;

import java.time.temporal.ChronoUnit;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Frequencia {
  SEMANAL(ChronoUnit.WEEKS),
  MENSAL(ChronoUnit.MONTHS),
  ANUAL(ChronoUnit.YEARS);

  private final ChronoUnit unidade;
}
