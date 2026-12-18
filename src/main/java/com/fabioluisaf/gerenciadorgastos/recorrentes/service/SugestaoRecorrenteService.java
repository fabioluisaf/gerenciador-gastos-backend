package com.fabioluisaf.gerenciadorgastos.recorrentes.service;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toSet;

import com.fabioluisaf.gerenciadorgastos.gastos.model.Gasto;
import com.fabioluisaf.gerenciadorgastos.gastos.repository.FiltroGastos;
import com.fabioluisaf.gerenciadorgastos.gastos.repository.GastoRepository;
import com.fabioluisaf.gerenciadorgastos.recorrentes.dto.SugestaoResponse;
import com.fabioluisaf.gerenciadorgastos.recorrentes.model.Frequencia;
import com.fabioluisaf.gerenciadorgastos.recorrentes.repository.GastoRecorrenteRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SugestaoRecorrenteService {

  private static final int ANOS_DE_HISTORICO = 3;
  private static final int MESES_ANALISADOS = 6;
  private static final int MESES_MINIMOS = 5;
  private static final int SEMANAS_ANALISADAS = 12;
  private static final int SEMANAS_MINIMAS = 8;
  private static final int DIAS_MINIMOS_NO_ANO = 350;
  private static final int DIAS_MAXIMOS_NO_ANO = 380;
  private static final BigDecimal VARIACAO_DE_VALOR_FIXO = new BigDecimal("0.02");
  private static final BigDecimal VARIACAO_ACEITA = new BigDecimal("0.60");

  private final GastoRepository gastoRepository;
  private final GastoRecorrenteRepository recorrenteRepository;
  private final Clock relogio;

  public List<SugestaoResponse> sugerir() {
    final var hoje = LocalDate.now(relogio);
    final var cadastrados =
        recorrenteRepository.findAllByOrderByNome().stream()
            .map(recorrente -> FiltroGastos.normalizarNome(recorrente.getNome()))
            .collect(toSet());

    return gastoRepository
        .listarAvulsosRealizados(hoje.minusYears(ANOS_DE_HISTORICO), hoje)
        .stream()
        .collect(groupingBy(gasto -> FiltroGastos.normalizarNome(gasto.getNome())))
        .entrySet()
        .stream()
        .filter(grupo -> !cadastrados.contains(grupo.getKey()))
        .flatMap(grupo -> sugerir(grupo.getValue(), hoje).stream())
        .sorted(
            Comparator.comparing(SugestaoResponse::frequencia)
                .thenComparing(SugestaoResponse::nome))
        .toList();
  }

  static Optional<SugestaoResponse> sugerir(List<Gasto> gastos, LocalDate hoje) {
    final var ordenados = gastos.stream().sorted(Comparator.comparing(Gasto::getData)).toList();

    return semanal(ordenados, hoje)
        .or(() -> mensal(ordenados, hoje))
        .or(() -> anual(ordenados, hoje));
  }

  private static Optional<SugestaoResponse> semanal(List<Gasto> gastos, LocalDate hoje) {
    final var recentes = desde(gastos, hoje.minusWeeks(SEMANAS_ANALISADAS));
    final var intervalosSemanais =
        intervalos(recentes).stream().filter(dias -> dias >= 6 && dias <= 8).count();

    return recentes.size() >= SEMANAS_MINIMAS
            && recentes.size() <= SEMANAS_ANALISADAS + 1
            && intervalosSemanais * 4 >= (recentes.size() - 1) * 3L
        ? montar(recentes, Frequencia.SEMANAL, hoje)
        : Optional.empty();
  }

  private static Optional<SugestaoResponse> mensal(List<Gasto> gastos, LocalDate hoje) {
    final var mesAtual = YearMonth.from(hoje);
    final var recentes = desde(gastos, mesAtual.minusMonths(MESES_ANALISADOS).atDay(1));
    final var completos =
        recentes.stream().filter(gasto -> gasto.getData().isBefore(mesAtual.atDay(1))).toList();
    final var meses =
        completos.stream().map(gasto -> YearMonth.from(gasto.getData())).distinct().count();

    return meses >= MESES_MINIMOS && completos.size() <= meses + 1
        ? montar(recentes, Frequencia.MENSAL, hoje)
        : Optional.empty();
  }

  private static Optional<SugestaoResponse> anual(List<Gasto> gastos, LocalDate hoje) {
    final var intervalos = intervalos(gastos);
    final var recente = !gastos.getLast().getData().isBefore(hoje.minusDays(DIAS_MAXIMOS_NO_ANO));

    return recente
            && !intervalos.isEmpty()
            && intervalos.stream()
                .allMatch(dias -> dias >= DIAS_MINIMOS_NO_ANO && dias <= DIAS_MAXIMOS_NO_ANO)
        ? montar(gastos, Frequencia.ANUAL, hoje)
        : Optional.empty();
  }

  private static Optional<SugestaoResponse> montar(
      List<Gasto> gastos, Frequencia frequencia, LocalDate hoje) {
    final var valores = gastos.stream().map(Gasto::getValor).sorted().toList();
    final var mediana = valores.get(valores.size() / 2);
    final var ultimo = gastos.getLast();
    if (valores.getFirst().signum() <= 0) {
      return Optional.empty();
    }
    final var variacao =
        valores.getLast().subtract(valores.getFirst()).divide(mediana, 4, RoundingMode.HALF_UP);
    if (variacao.compareTo(VARIACAO_ACEITA) > 0) {
      return Optional.empty();
    }
    final var estimado = variacao.compareTo(VARIACAO_DE_VALOR_FIXO) > 0;

    return Optional.of(
        new SugestaoResponse(
            ultimo.getNome(),
            estimado ? mediana : ultimo.getValor(),
            estimado,
            ultimo.getCategoria(),
            ultimo.getMetodoPagamento().getId(),
            frequencia,
            proximaData(ultimo.getData(), frequencia, hoje),
            gastos.size()));
  }

  private static LocalDate proximaData(LocalDate ultima, Frequencia frequencia, LocalDate hoje) {
    for (var numero = 1L; ; numero++) {
      final var data = ultima.plus(numero, frequencia.getUnidade());
      if (data.isAfter(hoje)) {
        return data;
      }
    }
  }

  private static List<Gasto> desde(List<Gasto> gastos, LocalDate inicio) {
    return gastos.stream().filter(gasto -> !gasto.getData().isBefore(inicio)).toList();
  }

  private static List<Long> intervalos(List<Gasto> gastos) {
    return IntStream.range(1, gastos.size())
        .mapToObj(indice ->
            ChronoUnit.DAYS.between(gastos.get(indice - 1).getData(), gastos.get(indice).getData()))
        .toList();
  }
}
