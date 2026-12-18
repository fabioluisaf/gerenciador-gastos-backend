package com.fabioluisaf.gerenciadorgastos.contas;

import java.util.UUID;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;

public record ContaFixaTenantResolver(UUID contaId)
    implements CurrentTenantIdentifierResolver<Object> {

  public static final UUID CONTA_TESTE = UUID.fromString("11111111-1111-1111-1111-111111111111");

  public ContaFixaTenantResolver() {
    this(CONTA_TESTE);
  }

  @Override
  public Object resolveCurrentTenantIdentifier() {
    return contaId;
  }

  @Override
  public boolean validateExistingCurrentSessions() {
    return false;
  }
}
