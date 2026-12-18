package com.fabioluisaf.gerenciadorgastos.gastos.service;

import com.fabioluisaf.gerenciadorgastos.gastos.dto.response.listagem.FaturaResumidaResponse;
import com.fabioluisaf.gerenciadorgastos.gastos.exception.PagamentoInvalidoException;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.Fatura;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.MetodoPagamento;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.TipoMetodoPagamento;
import com.fabioluisaf.gerenciadorgastos.gastos.repository.FaturaRepository;
import com.fabioluisaf.gerenciadorgastos.gastos.service.VencimentosPrevistos.PeriodoDoCartao;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FaturaService {

  private final FaturaRepository faturaRepository;
  private final MetodoPagamentoService metodoPagamentoService;

  public Page<FaturaResumidaResponse> listarPorMetodoPagamento(
      UUID metodoPagamentoId, Pageable pageable) {
    metodoPagamentoService.buscarEntidadePorId(metodoPagamentoId);
    return faturaRepository.listarResumosPorMetodoPagamentoId(metodoPagamentoId, pageable);
  }

  @Transactional
  public Fatura obterOuCriar(UUID metodoPagamentoId, YearMonth periodo) {
    final var metodo =
        metodoPagamentoService.buscarCreditoPorId(
            metodoPagamentoId, "FATURA_PERMITIDA_APENAS_PARA_CREDITO");

    if (periodo == null) {
      throw new PagamentoInvalidoException("PERIODO_FATURA_OBRIGATORIO");
    }

    final var inicio = periodo.atDay(1);
    final var fim = periodo.atEndOfMonth();

    var fatura =
        faturaRepository.findByMetodoPagamentoIdAndDataFechamentoBetween(
            metodoPagamentoId, inicio, fim);

    if (fatura.isPresent()) {
      return fatura.get();
    }

    metodoPagamentoService.bloquearParaCriacaoFatura(metodoPagamentoId);
    fatura =
        faturaRepository.findByMetodoPagamentoIdAndDataFechamentoBetween(
            metodoPagamentoId, inicio, fim);

    if (fatura.isPresent()) {
      return fatura.get();
    }

    return criar(metodo, diaNoPeriodo(periodo, metodo.getDiaFechamento()));
  }

  public Optional<YearMonth> sugerirPeriodo(MetodoPagamento metodo, LocalDate dataCompra) {
    if (metodo.getTipo() != TipoMetodoPagamento.CREDITO || dataCompra == null) {
      return Optional.empty();
    }

    return Optional.of(periodoDaCompra(metodo, dataCompra));
  }

  public VencimentosPrevistos calcularVencimentos() {
    return new VencimentosPrevistos(
        faturaRepository.findAll().stream()
            .collect(
                Collectors.toMap(
                    fatura ->
                        new PeriodoDoCartao(
                            fatura.getMetodoPagamento().getId(),
                            YearMonth.from(fatura.getDataFechamento())),
                    Fatura::getDataVencimento)));
  }

  static YearMonth periodoDaCompra(MetodoPagamento metodo, LocalDate dataCompra) {
    final var periodo = YearMonth.from(dataCompra);
    final var fechamentoDoMes = diaNoPeriodo(periodo, metodo.getDiaFechamento());

    return dataCompra.isBefore(fechamentoDoMes) ? periodo : periodo.plusMonths(1);
  }

  static LocalDate vencimentoDoPeriodo(MetodoPagamento metodo, YearMonth periodo) {
    return dataVencimento(
        diaNoPeriodo(periodo, metodo.getDiaFechamento()), metodo.getDiaVencimento());
  }

  public YearMonth resolverPeriodo(
      MetodoPagamento metodo, LocalDate dataCompra, YearMonth periodoSelecionado) {
    if (periodoSelecionado != null) {
      return periodoSelecionado;
    }

    return sugerirPeriodo(metodo, dataCompra)
        .orElseThrow(() -> new PagamentoInvalidoException("FATURA_OBRIGATORIA_SEM_DATA_DA_COMPRA"));
  }

  private Fatura criar(MetodoPagamento metodo, LocalDate dataFechamento) {
    final var fatura =
        new Fatura(
            metodo, dataFechamento, dataVencimento(dataFechamento, metodo.getDiaVencimento()));

    return faturaRepository.save(fatura);
  }

  private static LocalDate diaNoPeriodo(YearMonth periodo, int dia) {
    return periodo.atDay(Math.min(dia, periodo.lengthOfMonth()));
  }

  private static LocalDate dataVencimento(LocalDate fechamento, int diaVencimento) {
    final var periodo = YearMonth.from(fechamento);
    final var vencimento = diaNoPeriodo(periodo, diaVencimento);

    return vencimento.isAfter(fechamento)
        ? vencimento
        : diaNoPeriodo(periodo.plusMonths(1), diaVencimento);
  }
}
