package com.fabioluisaf.gerenciadorgastos.gastos.exception;

import com.fabioluisaf.starter.erro.NegocioException;
import org.springframework.http.HttpStatus;

public class IconeInvalidoException extends NegocioException {

  public IconeInvalidoException(String codigo) {
    super(HttpStatus.BAD_REQUEST, codigo);
  }
}
