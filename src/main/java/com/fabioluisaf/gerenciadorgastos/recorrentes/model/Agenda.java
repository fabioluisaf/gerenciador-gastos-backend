package com.fabioluisaf.gerenciadorgastos.recorrentes.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

public record Agenda(
    Frequencia frequencia, int intervalo, List<DiaSemana> diasSemana, LocalDate inicio) {

  public Agenda {
    if (frequencia != Frequencia.SEMANAL) {
      diasSemana = List.of();
    } else if (diasSemana == null || diasSemana.isEmpty()) {
      diasSemana = List.of(DiaSemana.de(inicio));
    } else {
      diasSemana = diasSemana.stream().distinct().sorted().toList();
    }
  }

  LocalDate data(long numero) {
    if (diasSemana.isEmpty()) {
      return inicio.plus(numero * intervalo, frequencia.getUnidade());
    }
    final var dia = diasSemana.get((int) (numero % diasSemana.size()));

    return primeiraSegunda()
        .plusWeeks(numero / diasSemana.size() * intervalo)
        .plusDays(dia.ordinal());
  }

  long numeroAntesDe(LocalDate data) {
    final var base = diasSemana.isEmpty() ? inicio : primeiraSegunda();
    final var repeticoes = Math.max(0, frequencia.getUnidade().between(base, data) / intervalo - 1);

    return repeticoes * Math.max(1, diasSemana.size());
  }

  private LocalDate primeiraSegunda() {
    return inicio.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
  }
}
