package com.fabioluisaf.gerenciadorgastos.recorrentes.service;

import java.time.LocalDate;
import java.time.YearMonth;

public record RecorrentePrevisto(OcorrenciaPendente pendente, LocalDate dataReferencia) {

  public YearMonth periodo() {
    return YearMonth.from(dataReferencia);
  }
}
