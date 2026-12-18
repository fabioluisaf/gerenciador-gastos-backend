package com.fabioluisaf.gerenciadorgastos.contas.acesso;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ContaTenantResolver implements CurrentTenantIdentifierResolver<UUID> {

  public static final UUID NENHUMA_CONTA = new UUID(0, 0);

  private final ContextoConta contexto;

  @Override
  public UUID resolveCurrentTenantIdentifier() {
    return contexto.atual().map(ContaAtual::contaId).orElse(NENHUMA_CONTA);
  }

  @Override
  public boolean validateExistingCurrentSessions() {
    return false;
  }
}
