package com.fabioluisaf.gerenciadorgastos.shared.texto;

public final class Textos {

  private Textos() {}

  public static String semVazio(String texto) {
    return texto == null || texto.isBlank() ? null : texto.strip();
  }
}
