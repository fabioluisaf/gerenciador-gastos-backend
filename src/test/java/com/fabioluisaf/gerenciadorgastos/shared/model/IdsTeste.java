package com.fabioluisaf.gerenciadorgastos.shared.model;

import java.util.UUID;

import org.springframework.test.util.ReflectionTestUtils;

import com.fabioluisaf.starter.persistencia.EntidadeBase;

public final class IdsTeste {

	private IdsTeste() {
	}

	public static void definir(EntidadeBase entidade, UUID id) {
		ReflectionTestUtils.setField(entidade, "id", id);
	}
}
