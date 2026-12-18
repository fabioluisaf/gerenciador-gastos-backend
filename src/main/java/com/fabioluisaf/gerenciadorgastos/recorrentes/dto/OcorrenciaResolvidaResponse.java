package com.fabioluisaf.gerenciadorgastos.recorrentes.dto;

import com.fabioluisaf.gerenciadorgastos.recorrentes.model.OcorrenciaRecorrente;
import com.fabioluisaf.gerenciadorgastos.shared.serialization.DataSerializer;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import tools.jackson.databind.annotation.JsonSerialize;

public record OcorrenciaResolvidaResponse(
    @JsonSerialize(using = DataSerializer.class) LocalDate data,
    UUID gastoId,
    BigDecimal valor,
    boolean automatica) {

  public static OcorrenciaResolvidaResponse from(OcorrenciaRecorrente ocorrencia) {
    final var gasto = ocorrencia.getGasto();

    return gasto == null
        ? new OcorrenciaResolvidaResponse(ocorrencia.getData(), null, null, false)
        : new OcorrenciaResolvidaResponse(
            ocorrencia.getData(),
            gasto.getId(),
            gasto.getValor(),
            gasto.isLancadoAutomaticamente());
  }
}
