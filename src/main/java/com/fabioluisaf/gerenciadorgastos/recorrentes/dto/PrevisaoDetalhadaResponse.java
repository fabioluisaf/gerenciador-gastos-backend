package com.fabioluisaf.gerenciadorgastos.recorrentes.dto;

import com.fabioluisaf.gerenciadorgastos.gastos.dto.response.listagem.GastoResumidoResponse;
import com.fabioluisaf.gerenciadorgastos.recorrentes.service.PrevisaoDetalhada;
import java.util.List;

public record PrevisaoDetalhadaResponse(
    List<GastoResumidoResponse> gastos, List<OcorrenciaPendenteResponse> recorrentes) {

  public static PrevisaoDetalhadaResponse from(PrevisaoDetalhada previsao) {
    return new PrevisaoDetalhadaResponse(
        previsao.gastos().stream().map(GastoResumidoResponse::from).toList(),
        previsao.recorrentes().stream().map(OcorrenciaPendenteResponse::from).toList());
  }
}
