package com.fabioluisaf.gerenciadorgastos.gastos.exception;

import com.fabioluisaf.starter.erro.NegocioException;
import org.springframework.http.HttpStatus;

public class ParcelaOperacaoInvalidaException extends NegocioException {

  public ParcelaOperacaoInvalidaException() {
    super(HttpStatus.CONFLICT, "PARCELA_DEVE_SER_ALTERADA_PELA_COMPRA");
  }
}
