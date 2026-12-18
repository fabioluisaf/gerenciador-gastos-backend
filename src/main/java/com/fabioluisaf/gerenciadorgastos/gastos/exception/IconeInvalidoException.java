package com.fabioluisaf.gerenciadorgastos.gastos.exception;

import org.springframework.http.HttpStatus;

import com.fabioluisaf.starter.erro.NegocioException;

public class IconeInvalidoException extends NegocioException {

	public IconeInvalidoException(String codigo) {
		super(HttpStatus.BAD_REQUEST, codigo);
	}
}
