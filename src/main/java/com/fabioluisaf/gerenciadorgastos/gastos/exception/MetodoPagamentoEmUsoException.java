package com.fabioluisaf.gerenciadorgastos.gastos.exception;

import com.fabioluisaf.starter.erro.NegocioException;
import org.springframework.http.HttpStatus;

public class MetodoPagamentoEmUsoException extends NegocioException {

  public MetodoPagamentoEmUsoException() {
    super(HttpStatus.CONFLICT, "METODO_PAGAMENTO_EM_USO");
  }
}
