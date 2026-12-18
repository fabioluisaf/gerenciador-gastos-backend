package com.fabioluisaf.gerenciadorgastos.gastos.exception;

import org.springframework.http.HttpStatus;

import com.fabioluisaf.starter.erro.NegocioException;

public class ParcelaOperacaoInvalidaException extends NegocioException {

	public ParcelaOperacaoInvalidaException() {
		super(HttpStatus.CONFLICT, "PARCELA_DEVE_SER_ALTERADA_PELA_COMPRA");
	}
}
