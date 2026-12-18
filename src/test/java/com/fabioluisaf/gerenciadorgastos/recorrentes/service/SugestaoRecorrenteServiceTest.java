package com.fabioluisaf.gerenciadorgastos.recorrentes.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fabioluisaf.gerenciadorgastos.gastos.model.DadosGasto;
import com.fabioluisaf.gerenciadorgastos.gastos.model.Gasto;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.metodos.Pix;
import com.fabioluisaf.gerenciadorgastos.recorrentes.model.Frequencia;
import com.fabioluisaf.gerenciadorgastos.shared.model.IdsTeste;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class SugestaoRecorrenteServiceTest {

  private static final LocalDate HOJE = LocalDate.of(2026, 11, 30);

  private static Gasto gasto(LocalDate data, String valor) {
    final var metodo = new Pix();
    IdsTeste.definir(metodo, UUID.randomUUID());
    final var gasto =
        new Gasto(
            new DadosGasto(data, "Internet", new BigDecimal(valor), "Casa", null, false, null));
    gasto.pagarCom(metodo, null);

    return gasto;
  }

  private static List<Gasto> mensais(int quantidade, String... valores) {
    return new ArrayList<>(
        IntStream.range(0, quantidade)
            .mapToObj(mes ->
                gasto(LocalDate.of(2026, 10, 5).minusMonths(mes), valores[mes % valores.length]))
            .toList());
  }

  @Test
  void sugereMensalFixoComAProximaDataDepoisDeHoje() {
    final var sugestao = SugestaoRecorrenteService.sugerir(mensais(6, "99.90"), HOJE).orElseThrow();

    assertEquals(Frequencia.MENSAL, sugestao.frequencia());
    assertEquals(new BigDecimal("99.90"), sugestao.valor());
    assertFalse(sugestao.valorEstimado());
    assertEquals(LocalDate.of(2026, 12, 5), sugestao.proximaData());
    assertEquals(6, sugestao.vezes());
  }

  @Test
  void valorQueVariaUmPoucoViraEstimado() {
    final var sugestao =
        SugestaoRecorrenteService.sugerir(mensais(6, "150", "180", "170"), HOJE).orElseThrow();

    assertTrue(sugestao.valorEstimado());
    assertEquals(new BigDecimal("170"), sugestao.valor());
  }

  @Test
  void naoSugerePoucosMesesValoresMuitoDiferentesEstornosNemComprasFrequentes() {
    assertTrue(SugestaoRecorrenteService.sugerir(mensais(4, "99.90"), HOJE).isEmpty());
    assertTrue(SugestaoRecorrenteService.sugerir(mensais(6, "20", "300"), HOJE).isEmpty());
    assertTrue(SugestaoRecorrenteService.sugerir(mensais(6, "-10"), HOJE).isEmpty());

    final var frequentes = mensais(6, "30");
    frequentes.addAll(
        IntStream.range(0, 6)
            .mapToObj(mes -> gasto(LocalDate.of(2026, 10, 9).minusMonths(mes), "30"))
            .toList());
    assertTrue(SugestaoRecorrenteService.sugerir(frequentes, HOJE).isEmpty());
  }

  @Test
  void sugereSemanalEAnual() {
    final var semanais =
        IntStream.range(0, 10)
            .mapToObj(semana -> gasto(HOJE.minusDays(2).minusWeeks(semana), "60"))
            .toList();
    assertEquals(
        Frequencia.SEMANAL,
        SugestaoRecorrenteService.sugerir(semanais, HOJE).orElseThrow().frequencia());

    final var anuais =
        List.of(gasto(LocalDate.of(2026, 1, 20), "1200"), gasto(LocalDate.of(2025, 1, 15), "1150"));
    final var anual = SugestaoRecorrenteService.sugerir(anuais, HOJE).orElseThrow();
    assertEquals(Frequencia.ANUAL, anual.frequencia());
    assertEquals(LocalDate.of(2027, 1, 20), anual.proximaData());

    assertTrue(SugestaoRecorrenteService.sugerir(List.of(gasto(HOJE, "50")), HOJE).isEmpty());
  }
}
