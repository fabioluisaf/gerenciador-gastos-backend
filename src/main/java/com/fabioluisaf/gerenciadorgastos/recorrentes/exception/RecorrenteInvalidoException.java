package com.fabioluisaf.gerenciadorgastos.recorrentes.exception;

import org.springframework.http.HttpStatus;

import com.fabioluisaf.starter.erro.NegocioException;

public class RecorrenteInvalidoException extends NegocioException {

	public RecorrenteInvalidoException(String codigo) {
		super(HttpStatus.BAD_REQUEST, codigo);
	}
}
