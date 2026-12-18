package com.fabioluisaf.gerenciadorgastos.gastos.exception;

import com.fabioluisaf.starter.erro.NegocioException;
import org.springframework.http.HttpStatus;

public class InstituicaoFinanceiraEmUsoException extends NegocioException {

  public InstituicaoFinanceiraEmUsoException() {
    super(HttpStatus.CONFLICT, "INSTITUICAO_FINANCEIRA_EM_USO");
  }
}
