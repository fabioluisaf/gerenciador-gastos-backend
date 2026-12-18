package com.fabioluisaf.gerenciadorgastos.recorrentes.dto;

import com.fabioluisaf.gerenciadorgastos.shared.serialization.DataDeserializer;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;
import tools.jackson.databind.annotation.JsonDeserialize;

public record LancarOcorrenciaBody(
    @NotNull @Positive @Digits(integer = 17, fraction = 2) BigDecimal valor,
    @NotNull @JsonDeserialize(using = DataDeserializer.class) LocalDate data) {}
