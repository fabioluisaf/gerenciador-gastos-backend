package com.fabioluisaf.gerenciadorgastos.recorrentes.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class GastoRecorrenteTest {

  private static LocalDate dia(String data) {
    return LocalDate.parse(data);
  }

  private static List<LocalDate> dias(String... datas) {
    return List.of(datas).stream().map(LocalDate::parse).toList();
  }

  private static GastoRecorrente recorrente(
      Frequencia frequencia, int intervalo, String inicio, DiaSemana... diasSemana) {

    final var recorrente = new GastoRecorrente();
    recorrente.definirAgenda(
        new Agenda(frequencia, intervalo, List.of(diasSemana), dia(inicio)), dia(inicio));

    return recorrente;
  }

  private static DadosRecorrente dados(LocalDate fim) {
    return new DadosRecorrente(null, null, false, null, null, null, fim, null);
  }

  @Test
  void mensalNoDia31UsaOUltimoDiaDosMesesCurtosSemPerderODia31() {
    final var recorrente = recorrente(Frequencia.MENSAL, 1, "2027-01-31");

    assertEquals(
        dias("2027-01-31", "2027-02-28", "2027-03-31", "2027-04-30"),
        recorrente.datasEntre(dia("2027-01-01"), dia("2027-04-30")));
  }

  @Test
  void respeitaOIntervaloSemanalEMensal() {
    assertEquals(
        dias("2026-12-15", "2026-12-29"),
        recorrente(Frequencia.SEMANAL, 2, "2026-12-01")
            .datasEntre(dia("2026-12-02"), dia("2027-01-01")));
    assertEquals(
        dias("2027-03-10", "2027-06-10"),
        recorrente(Frequencia.MENSAL, 3, "2026-12-10")
            .datasEntre(dia("2027-01-01"), dia("2027-08-31")));
  }

  @Test
  void semanalRepeteNosDiasEscolhidos() {
    final var patins =
        recorrente(
            Frequencia.SEMANAL,
            1,
            "2026-12-03",
            DiaSemana.SABADO,
            DiaSemana.QUARTA,
            DiaSemana.SABADO);

    assertEquals(List.of(DiaSemana.QUARTA, DiaSemana.SABADO), patins.getAgenda().diasSemana());
    assertEquals(
        dias("2026-12-05", "2026-12-09", "2026-12-12", "2026-12-16"),
        patins.datasEntre(dia("2026-11-01"), dia("2026-12-18")));
    assertEquals(Optional.of(dia("2026-12-09")), patins.proximaData(dia("2026-12-06"), Set.of()));
  }

  @Test
  void semanalComIntervaloRepeteTodosOsDiasDaMesmaSemana() {
    final var trem =
        recorrente(
            Frequencia.SEMANAL,
            3,
            "2026-12-14",
            DiaSemana.SEGUNDA,
            DiaSemana.TERCA,
            DiaSemana.QUARTA,
            DiaSemana.QUINTA,
            DiaSemana.SEXTA);

    assertEquals(
        dias(
            "2026-12-14",
            "2026-12-15",
            "2026-12-16",
            "2026-12-17",
            "2026-12-18",
            "2027-01-04",
            "2027-01-05",
            "2027-01-06",
            "2027-01-07",
            "2027-01-08"),
        trem.datasEntre(dia("2026-12-01"), dia("2027-01-24")));
    assertEquals(
        dias("2027-01-07", "2027-01-08", "2027-01-25"),
        trem.datasEntre(dia("2027-01-07"), dia("2027-01-25")));
    assertFalse(trem.aconteceEm(dia("2026-12-21")));
  }

  @Test
  void semanalSemDiasUsaODiaDoInicioEAsOutrasFrequenciasIgnoramOsDias() {
    assertEquals(
        List.of(DiaSemana.TERCA),
        recorrente(Frequencia.SEMANAL, 1, "2026-12-01").getAgenda().diasSemana());
    assertEquals(
        List.of(),
        recorrente(Frequencia.MENSAL, 1, "2026-12-01", DiaSemana.SEXTA).getAgenda().diasSemana());
  }

  @Test
  void anualEm29DeFevereiroCaiNoDia28ForaDoAnoBissexto() {
    assertEquals(
        dias("2028-02-29", "2029-02-28", "2032-02-29"),
        recorrente(Frequencia.ANUAL, 1, "2028-02-29")
            .datasEntre(dia("2028-01-01"), dia("2032-12-31"))
            .stream()
            .filter(data -> data.getYear() != 2030 && data.getYear() != 2031)
            .toList());
  }

  @Test
  void naoVaiAlemDoFimNemVoltaAntesDeComecarAAcompanhar() {
    final var recorrente = new GastoRecorrente();
    recorrente.definirAgenda(
        new Agenda(Frequencia.MENSAL, 1, List.of(), dia("2026-01-05")), dia("2026-11-30"));
    recorrente.alterar(dados(dia("2027-01-05")));

    assertEquals(
        dias("2026-12-05", "2027-01-05"),
        recorrente.datasEntre(dia("2026-01-01"), dia("2027-12-31")));
    assertTrue(recorrente.aconteceEm(dia("2026-12-05")));
    assertFalse(recorrente.aconteceEm(dia("2026-11-05")));
    assertFalse(recorrente.aconteceEm(dia("2026-12-06")));
  }

  @Test
  void proximaDataIgnoraAsResolvidasEAcabaNoFim() {
    final var recorrente = recorrente(Frequencia.MENSAL, 1, "2026-12-05");
    recorrente.alterar(dados(dia("2027-01-31")));

    assertEquals(
        Optional.of(dia("2027-01-05")),
        recorrente.proximaData(dia("2026-12-05"), Set.of(dia("2026-12-05"))));
    assertEquals(Optional.empty(), recorrente.proximaData(dia("2027-01-06"), Set.of()));
  }
}
