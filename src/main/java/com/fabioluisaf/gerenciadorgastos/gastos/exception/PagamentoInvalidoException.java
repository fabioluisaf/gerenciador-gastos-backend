package com.fabioluisaf.gerenciadorgastos.gastos.exception;

import org.springframework.http.HttpStatus;

import com.fabioluisaf.starter.erro.NegocioException;

public class PagamentoInvalidoException extends NegocioException {

	public PagamentoInvalidoException(String codigo) {
		super(HttpStatus.BAD_REQUEST, codigo);
	}
}
