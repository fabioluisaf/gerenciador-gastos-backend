package com.fabioluisaf.gerenciadorgastos.recorrentes.dto;

import com.fabioluisaf.gerenciadorgastos.recorrentes.model.Frequencia;
import com.fabioluisaf.gerenciadorgastos.shared.serialization.DataSerializer;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import tools.jackson.databind.annotation.JsonSerialize;

public record SugestaoResponse(
    String nome,
    BigDecimal valor,
    boolean valorEstimado,
    String categoria,
    UUID metodoPagamentoId,
    Frequencia frequencia,
    @JsonSerialize(using = DataSerializer.class) LocalDate proximaData,
    int vezes) {}
