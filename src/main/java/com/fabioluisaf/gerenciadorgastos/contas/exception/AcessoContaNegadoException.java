package com.fabioluisaf.gerenciadorgastos.contas.exception;

import com.fabioluisaf.starter.erro.NegocioException;
import org.springframework.http.HttpStatus;

public class AcessoContaNegadoException extends NegocioException {

  public AcessoContaNegadoException(HttpStatus status, String codigo) {
    super(status, codigo);
  }
}
