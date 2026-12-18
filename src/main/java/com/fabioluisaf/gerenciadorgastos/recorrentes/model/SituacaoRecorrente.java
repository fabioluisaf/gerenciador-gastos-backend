package com.fabioluisaf.gerenciadorgastos.recorrentes.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public record SituacaoRecorrente(LocalDate proximaData, int pendentes, Aumento aumento) {

  public record Aumento(BigDecimal valorAnterior, BigDecimal valorAtual, LocalDate data) {}

  public static SituacaoRecorrente de(
      GastoRecorrente recorrente, List<OcorrenciaRecorrente> maisRecentesPrimeiro, LocalDate hoje) {

    final var resolvidas =
        maisRecentesPrimeiro.stream()
            .filter(OcorrenciaRecorrente::isResolvida)
            .map(OcorrenciaRecorrente::getData)
            .collect(Collectors.toSet());
    final var pendentes =
        recorrente.datasEntre(recorrente.getAcompanharDesde(), hoje).stream()
            .filter(data -> !resolvidas.contains(data))
            .count();

    return new SituacaoRecorrente(
        recorrente.proximaData(hoje, resolvidas).orElse(null),
        (int) pendentes,
        aumento(maisRecentesPrimeiro));
  }

  private static Aumento aumento(List<OcorrenciaRecorrente> maisRecentesPrimeiro) {
    final var lancadas =
        maisRecentesPrimeiro.stream()
            .filter(ocorrencia -> ocorrencia.getGasto() != null)
            .limit(2)
            .toList();

    if (lancadas.size() < 2) {
      return null;
    }

    final var atual = lancadas.get(0);
    final var anterior = lancadas.get(1).getGasto().getValor();

    return atual.getGasto().getValor().compareTo(anterior) > 0
        ? new Aumento(anterior, atual.getGasto().getValor(), atual.getData())
        : null;
  }
}
