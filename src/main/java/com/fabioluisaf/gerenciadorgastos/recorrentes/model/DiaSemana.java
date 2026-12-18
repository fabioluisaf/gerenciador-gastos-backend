package com.fabioluisaf.gerenciadorgastos.recorrentes.model;

import java.time.LocalDate;

public enum DiaSemana {
  SEGUNDA,
  TERCA,
  QUARTA,
  QUINTA,
  SEXTA,
  SABADO,
  DOMINGO;

  public static DiaSemana de(LocalDate data) {
    return values()[data.getDayOfWeek().ordinal()];
  }
}
