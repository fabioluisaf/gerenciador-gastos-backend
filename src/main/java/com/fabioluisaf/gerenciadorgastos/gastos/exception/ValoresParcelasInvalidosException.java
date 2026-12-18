package com.fabioluisaf.gerenciadorgastos.gastos.exception;

import com.fabioluisaf.starter.erro.NegocioException;
import org.springframework.http.HttpStatus;

public class ValoresParcelasInvalidosException extends NegocioException {

  public ValoresParcelasInvalidosException(String codigo) {
    super(HttpStatus.BAD_REQUEST, codigo);
  }
}
