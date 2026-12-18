package com.fabioluisaf.gerenciadorgastos.gastos.exception;

import com.fabioluisaf.starter.erro.NegocioException;
import org.springframework.http.HttpStatus;

public class InstituicaoFinanceiraExistenteException extends NegocioException {

  public InstituicaoFinanceiraExistenteException() {
    super(HttpStatus.CONFLICT, "INSTITUICAO_FINANCEIRA_JA_EXISTE");
  }
}
