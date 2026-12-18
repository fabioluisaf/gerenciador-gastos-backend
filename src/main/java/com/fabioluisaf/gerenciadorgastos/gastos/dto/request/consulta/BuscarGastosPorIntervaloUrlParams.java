package com.fabioluisaf.gerenciadorgastos.gastos.dto.request.consulta;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record BuscarGastosPorIntervaloUrlParams(@NotNull LocalDate inicio, @NotNull LocalDate fim) {

  @AssertTrue(message = "INTERVALO_INVALIDO")
  public boolean isIntervaloValido() {
    return inicio == null || fim == null || !inicio.isAfter(fim);
  }
}
