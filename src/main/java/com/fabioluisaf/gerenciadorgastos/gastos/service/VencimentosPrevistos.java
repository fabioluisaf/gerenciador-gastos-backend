package com.fabioluisaf.gerenciadorgastos.gastos.service;

import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.MetodoPagamento;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.TipoMetodoPagamento;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Map;
import java.util.UUID;

public record VencimentosPrevistos(Map<PeriodoDoCartao, LocalDate> existentes) {

  public record PeriodoDoCartao(UUID metodoPagamentoId, YearMonth periodo) {}

  public LocalDate dataReferencia(MetodoPagamento metodo, LocalDate data) {
    if (metodo.getTipo() != TipoMetodoPagamento.CREDITO) {
      return data;
    }
    final var periodo = FaturaService.periodoDaCompra(metodo, data);
    final var existente = existentes.get(new PeriodoDoCartao(metodo.getId(), periodo));

    return existente != null ? existente : FaturaService.vencimentoDoPeriodo(metodo, periodo);
  }
}
