package com.fabioluisaf.gerenciadorgastos.contas.acesso;

import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

@Component
public class ContextoConta {

  public static final String ATRIBUTO = ContextoConta.class.getName() + ".CONTA_ATUAL";

  private final ThreadLocal<ContaAtual> contaForaDeRequisicao = new ThreadLocal<>();

  public void executarComo(UUID contaId, Runnable acao) {
    final var anterior = contaForaDeRequisicao.get();
    contaForaDeRequisicao.set(ContaAtual.propria(contaId));

    try {
      acao.run();
    } finally {
      if (anterior == null) {
        contaForaDeRequisicao.remove();
      } else {
        contaForaDeRequisicao.set(anterior);
      }
    }
  }

  public Optional<ContaAtual> atual() {
    final var fixada = contaForaDeRequisicao.get();

    if (fixada != null) {
      return Optional.of(fixada);
    }

    final var atributos = RequestContextHolder.getRequestAttributes();

    if (atributos == null) {
      return Optional.empty();
    }

    return Optional.ofNullable(
        (ContaAtual) atributos.getAttribute(ATRIBUTO, RequestAttributes.SCOPE_REQUEST));
  }

  public ContaAtual exigir() {
    return atual()
        .orElseThrow(() -> new IllegalStateException("Requisição sem conta identificada"));
  }
}
