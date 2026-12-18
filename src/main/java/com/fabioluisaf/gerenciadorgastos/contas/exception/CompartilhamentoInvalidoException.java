package com.fabioluisaf.gerenciadorgastos.contas.exception;

import org.springframework.http.HttpStatus;

import com.fabioluisaf.starter.erro.NegocioException;

public class CompartilhamentoInvalidoException extends NegocioException {

	public CompartilhamentoInvalidoException(String codigo) {
		super(HttpStatus.BAD_REQUEST, codigo);
	}
}
