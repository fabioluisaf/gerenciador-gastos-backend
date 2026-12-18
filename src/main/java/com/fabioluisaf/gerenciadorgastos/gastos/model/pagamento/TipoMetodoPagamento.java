package com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento;

import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Locale;

public enum TipoMetodoPagamento {
  CREDITO,
  DEBITO,
  PIX,
  BOLETO,
  DOC,
  TED;

  @JsonCreator
  public static TipoMetodoPagamento from(String valor) {
    return valueOf(valor.toUpperCase(Locale.ROOT));
  }
}
