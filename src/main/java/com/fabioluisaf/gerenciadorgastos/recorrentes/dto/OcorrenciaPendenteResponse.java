package com.fabioluisaf.gerenciadorgastos.recorrentes.dto;

import com.fabioluisaf.gerenciadorgastos.recorrentes.service.OcorrenciaPendente;
import com.fabioluisaf.gerenciadorgastos.shared.serialization.DataSerializer;
import java.time.LocalDate;
import java.util.UUID;
import tools.jackson.databind.annotation.JsonSerialize;

public record OcorrenciaPendenteResponse(
    UUID recorrenteId, @JsonSerialize(using = DataSerializer.class) LocalDate data) {

  public static OcorrenciaPendenteResponse from(OcorrenciaPendente ocorrencia) {
    return new OcorrenciaPendenteResponse(ocorrencia.recorrente().getId(), ocorrencia.data());
  }
}
