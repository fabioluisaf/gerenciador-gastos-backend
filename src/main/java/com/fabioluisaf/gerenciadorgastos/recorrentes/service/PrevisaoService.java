package com.fabioluisaf.gerenciadorgastos.recorrentes.service;

import com.fabioluisaf.gerenciadorgastos.gastos.model.Gasto;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.TipoMetodoPagamento;
import com.fabioluisaf.gerenciadorgastos.gastos.repository.GastoRepository;
import com.fabioluisaf.gerenciadorgastos.recorrentes.dto.PrevisaoMensalResponse;
import com.fabioluisaf.gerenciadorgastos.recorrentes.dto.PrevisaoMensalResponse.ItemPlanejado;
import com.fabioluisaf.gerenciadorgastos.recorrentes.dto.PrevisaoMensalResponse.ItemRecorrente;
import com.fabioluisaf.gerenciadorgastos.recorrentes.exception.RecorrenteInvalidoException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PrevisaoService {

  private static final int MESES_MAXIMOS = 24;
  private static final int MESES_MAXIMOS_DESDE_O_INICIO = 240;

  private final GastoRepository gastoRepository;
  private final RecorrentesPrevistos recorrentesPrevistos;
  private final Clock relogio;

  public List<PrevisaoMensalResponse> prever(YearMonth inicio, int meses) {
    final var maximo = inicio == null ? MESES_MAXIMOS : MESES_MAXIMOS_DESDE_O_INICIO;

    if (meses < 1 || meses > maximo) {
      throw new RecorrenteInvalidoException("INTERVALO_INVALIDO");
    }

    final var primeiro = inicio == null ? YearMonth.now(relogio) : inicio;
    final var ultimo = primeiro.plusMonths(meses - 1L);
    final var gastos = gastoRepository.listarNoIntervalo(primeiro.atDay(1), ultimo.atEndOfMonth());
    final var recorrentes =
        recorrentesPrevistos.listarPorReferencia(primeiro.atDay(1), ultimo.atEndOfMonth());

    return IntStream.range(0, meses)
        .mapToObj(primeiro::plusMonths)
        .map(periodo -> resumir(periodo, gastos, recorrentes))
        .toList();
  }

  public PrevisaoDetalhada detalhar(YearMonth periodo) {
    final var atual = YearMonth.now(relogio);
    if (periodo.isBefore(atual) || !periodo.isBefore(atual.plusMonths(MESES_MAXIMOS))) {
      throw new RecorrenteInvalidoException("INTERVALO_INVALIDO");
    }

    return new PrevisaoDetalhada(
        gastoRepository.listarNoIntervalo(periodo.atDay(1), periodo.atEndOfMonth()),
        recorrentesPrevistos.listarPorReferencia(periodo.atDay(1), periodo.atEndOfMonth()).stream()
            .map(RecorrentePrevisto::pendente)
            .toList());
  }

  private static PrevisaoMensalResponse resumir(
      YearMonth periodo, List<Gasto> gastos, List<RecorrentePrevisto> recorrentes) {

    final var doMes =
        gastos.stream()
            .filter(gasto -> YearMonth.from(dataReferencia(gasto)).equals(periodo))
            .toList();
    final Predicate<Gasto> parcela = gasto -> gasto.getCompraParcelada() != null;
    final var parcelas = somar(doMes, parcela);
    final var realizado = somar(doMes, parcela.negate().and(Gasto::isRealizado));
    final var avulsoPlanejado = parcela.negate().and(gasto -> !gasto.isRealizado());
    final var planejado = somar(doMes, avulsoPlanejado);
    final var planejados =
        doMes.stream()
            .filter(avulsoPlanejado)
            .map(gasto ->
                new ItemPlanejado(
                    gasto.getNome(), gasto.getDescricao(), gasto.getData(), gasto.getValor()))
            .sorted(
                Comparator.comparing(
                    ItemPlanejado::data, Comparator.nullsLast(Comparator.naturalOrder())))
            .toList();
    final var itens =
        recorrentes.stream()
            .filter(previsto -> previsto.periodo().equals(periodo))
            .map(PrevisaoService::item)
            .toList();
    final var recorrente =
        itens.stream().map(ItemRecorrente::valor).reduce(BigDecimal.ZERO, BigDecimal::add);

    return new PrevisaoMensalResponse(
        periodo.toString(),
        realizado,
        parcelas,
        planejado,
        recorrente,
        realizado.add(parcelas).add(planejado).add(recorrente),
        itens.stream().anyMatch(ItemRecorrente::valorEstimado),
        itens,
        planejados);
  }

  private static BigDecimal somar(List<Gasto> gastos, Predicate<Gasto> filtro) {
    return gastos.stream()
        .filter(filtro)
        .map(Gasto::getValor)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  private static LocalDate dataReferencia(Gasto gasto) {
    return gasto.getTipoMetodoPagamento() == TipoMetodoPagamento.CREDITO
        ? gasto.getFatura().getDataVencimento()
        : gasto.getData() != null ? gasto.getData() : gasto.getMesPlanejado().atDay(1);
  }

  private static ItemRecorrente item(RecorrentePrevisto previsto) {
    final var pendente = previsto.pendente();
    final var recorrente = pendente.recorrente();

    return new ItemRecorrente(
        recorrente.getNome(),
        recorrente.getDescricao(),
        pendente.data(),
        recorrente.getValor(),
        recorrente.isValorEstimado(),
        recorrente.getFrequencia());
  }
}
