package com.fabioluisaf.gerenciadorgastos.contas.model;

public enum Permissao {
  DONO,
  EDICAO,
  LEITURA;

  public boolean podeEditar() {
    return this != LEITURA;
  }
}
