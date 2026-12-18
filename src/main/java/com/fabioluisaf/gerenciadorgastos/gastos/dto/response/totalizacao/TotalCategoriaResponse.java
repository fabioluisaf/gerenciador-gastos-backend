package com.fabioluisaf.gerenciadorgastos.gastos.dto.response.totalizacao;

import java.math.BigDecimal;

public record TotalCategoriaResponse(String categoria, BigDecimal realizado, BigDecimal planejado) {

  public static TotalCategoriaResponse soPlanejado(String categoria, BigDecimal planejado) {
    return new TotalCategoriaResponse(categoria, BigDecimal.ZERO, planejado);
  }

  public TotalCategoriaResponse somarPlanejado(BigDecimal valor) {
    return new TotalCategoriaResponse(categoria, realizado, planejado.add(valor));
  }
}
