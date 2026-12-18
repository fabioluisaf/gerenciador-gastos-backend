package com.fabioluisaf.gerenciadorgastos.recorrentes.exception;

import com.fabioluisaf.starter.erro.NegocioException;
import org.springframework.http.HttpStatus;

public class OcorrenciaResolvidaException extends NegocioException {

  public OcorrenciaResolvidaException(String codigo) {
    super(HttpStatus.CONFLICT, codigo);
  }
}
