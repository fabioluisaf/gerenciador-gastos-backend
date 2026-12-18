package com.fabioluisaf.gerenciadorgastos.gastos.dto.response.comum;

import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.Fatura;
import java.time.LocalDate;
import java.util.UUID;

public record InformacoesFaturaResponse(
    UUID id, LocalDate dataFechamento, LocalDate dataVencimento) {

  public static InformacoesFaturaResponse from(Fatura fatura) {
    return new InformacoesFaturaResponse(
        fatura.getId(), fatura.getDataFechamento(), fatura.getDataVencimento());
  }
}
