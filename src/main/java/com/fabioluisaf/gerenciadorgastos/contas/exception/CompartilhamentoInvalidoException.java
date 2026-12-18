package com.fabioluisaf.gerenciadorgastos.contas.exception;

import com.fabioluisaf.starter.erro.NegocioException;
import org.springframework.http.HttpStatus;

public class CompartilhamentoInvalidoException extends NegocioException {

  public CompartilhamentoInvalidoException(String codigo) {
    super(HttpStatus.BAD_REQUEST, codigo);
  }
}
