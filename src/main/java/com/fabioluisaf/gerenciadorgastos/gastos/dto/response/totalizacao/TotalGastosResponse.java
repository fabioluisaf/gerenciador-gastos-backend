package com.fabioluisaf.gerenciadorgastos.gastos.dto.response.totalizacao;

import java.math.BigDecimal;

public record TotalGastosResponse(BigDecimal realizado, BigDecimal planejado) {

  public TotalGastosResponse somarPlanejado(BigDecimal valor) {
    return new TotalGastosResponse(realizado, planejado.add(valor));
  }
}
