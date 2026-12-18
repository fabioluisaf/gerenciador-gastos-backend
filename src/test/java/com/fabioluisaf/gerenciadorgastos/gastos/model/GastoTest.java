package com.fabioluisaf.gerenciadorgastos.gastos.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.fabioluisaf.gerenciadorgastos.shared.model.IdsTeste;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class GastoTest {

  @Test
  void entidadesSaoIguaisSomenteQuandoCompartilhamId() {
    final var id = UUID.randomUUID();
    final var primeiro = new Gasto();
    final var segundo = new Gasto();
    assertNotEquals(primeiro, segundo);
    assertNotEquals(null, primeiro);
    final var hash = primeiro.hashCode();
    IdsTeste.definir(primeiro, id);
    assertEquals(hash, primeiro.hashCode());
    IdsTeste.definir(segundo, id);
    assertEquals(primeiro, segundo);
    assertEquals(primeiro.hashCode(), segundo.hashCode());
    IdsTeste.definir(segundo, UUID.randomUUID());
    assertNotEquals(primeiro, segundo);
  }
}
