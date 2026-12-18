package com.fabioluisaf.gerenciadorgastos.recorrentes.dto;

import com.fabioluisaf.gerenciadorgastos.recorrentes.model.Agenda;
import com.fabioluisaf.gerenciadorgastos.recorrentes.model.DiaSemana;
import com.fabioluisaf.gerenciadorgastos.recorrentes.model.Frequencia;
import com.fabioluisaf.gerenciadorgastos.shared.serialization.DataDeserializer;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import tools.jackson.databind.annotation.JsonDeserialize;

public record SalvarRecorrenteBody(
    @NotBlank @Size(max = 255) String nome,
    @NotNull @Positive @Digits(integer = 17, fraction = 2) BigDecimal valor,
    @NotNull Boolean valorEstimado,
    @NotBlank @Size(max = 255) String categoria,
    @NotNull UUID metodoPagamentoId,
    @Size(max = 255) String descricao,
    @NotNull Frequencia frequencia,
    @NotNull @Positive @Max(99) Integer intervalo,
    @Size(max = 7) List<@NotNull DiaSemana> diasSemana,
    @NotNull @JsonDeserialize(using = DataDeserializer.class) LocalDate inicio,
    @JsonDeserialize(using = DataDeserializer.class) LocalDate fim,
    @Size(max = 255) String grupoPlanejamento) {

  @AssertTrue(message = "FIM_ANTES_DO_INICIO")
  public boolean isFimValido() {
    return inicio == null || fim == null || !fim.isBefore(inicio);
  }

  public Agenda agenda() {
    return new Agenda(frequencia, intervalo, diasSemana, inicio);
  }
}
