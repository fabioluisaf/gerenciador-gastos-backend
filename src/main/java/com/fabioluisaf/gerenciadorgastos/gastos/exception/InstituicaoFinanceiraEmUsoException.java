package com.fabioluisaf.gerenciadorgastos.gastos.exception;

import org.springframework.http.HttpStatus;

import com.fabioluisaf.starter.erro.NegocioException;

public class InstituicaoFinanceiraEmUsoException extends NegocioException {

	public InstituicaoFinanceiraEmUsoException() {
		super(HttpStatus.CONFLICT, "INSTITUICAO_FINANCEIRA_EM_USO");
	}
}
