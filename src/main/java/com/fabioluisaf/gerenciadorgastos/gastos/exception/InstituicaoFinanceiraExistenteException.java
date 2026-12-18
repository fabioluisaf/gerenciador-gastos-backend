package com.fabioluisaf.gerenciadorgastos.gastos.exception;

import org.springframework.http.HttpStatus;

import com.fabioluisaf.starter.erro.NegocioException;

public class InstituicaoFinanceiraExistenteException extends NegocioException {

	public InstituicaoFinanceiraExistenteException() {
		super(HttpStatus.CONFLICT, "INSTITUICAO_FINANCEIRA_JA_EXISTE");
	}
}
