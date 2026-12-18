package com.fabioluisaf.gerenciadorgastos.recorrentes.exception;

import org.springframework.http.HttpStatus;

import com.fabioluisaf.starter.erro.NegocioException;

public class OcorrenciaResolvidaException extends NegocioException {

	public OcorrenciaResolvidaException(String codigo) {
		super(HttpStatus.CONFLICT, codigo);
	}
}
