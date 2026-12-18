package com.fabioluisaf.gerenciadorgastos.contas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import com.fabioluisaf.gerenciadorgastos.contas.identidade.DadosLegadosProperties;

class IdentidadeTest {

	@Test
	void donoDosDadosLegadosIgnoraMaiusculasEEspacos() {
		assertEquals("ana@exemplo.com", new DadosLegadosProperties(" Ana@Exemplo.com ").donoDadosLegados());
		assertNull(new DadosLegadosProperties(" ").donoDadosLegados());
		assertNull(new DadosLegadosProperties(null).donoDadosLegados());
	}
}
