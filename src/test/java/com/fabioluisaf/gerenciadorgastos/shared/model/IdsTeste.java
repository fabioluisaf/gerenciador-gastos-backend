package com.fabioluisaf.gerenciadorgastos.shared.model;

import com.fabioluisaf.starter.persistencia.EntidadeBase;
import java.util.UUID;
import org.springframework.test.util.ReflectionTestUtils;

public final class IdsTeste {

  private IdsTeste() {}

  public static void definir(EntidadeBase entidade, UUID id) {
    ReflectionTestUtils.setField(entidade, "id", id);
  }
}
