package com.fabioluisaf.gerenciadorgastos.contas.dto;

import com.fabioluisaf.gerenciadorgastos.contas.model.Compartilhamento;
import com.fabioluisaf.gerenciadorgastos.contas.model.Permissao;
import java.util.UUID;

public record CompartilhamentoResponse(UUID usuarioId, String nome, Permissao permissao) {

  public static CompartilhamentoResponse from(Compartilhamento compartilhamento) {
    final var convidado = compartilhamento.getConvidado();

    return new CompartilhamentoResponse(
        convidado.getId(), convidado.getNome(), compartilhamento.getPermissao());
  }
}
