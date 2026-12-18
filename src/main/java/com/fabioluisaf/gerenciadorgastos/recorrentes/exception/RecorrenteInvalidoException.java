package com.fabioluisaf.gerenciadorgastos.recorrentes.exception;

import com.fabioluisaf.starter.erro.NegocioException;
import org.springframework.http.HttpStatus;

public class RecorrenteInvalidoException extends NegocioException {

  public RecorrenteInvalidoException(String codigo) {
    super(HttpStatus.BAD_REQUEST, codigo);
  }
}
