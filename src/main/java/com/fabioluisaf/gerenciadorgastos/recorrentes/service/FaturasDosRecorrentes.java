package com.fabioluisaf.gerenciadorgastos.recorrentes.service;

import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.TipoMetodoPagamento;
import com.fabioluisaf.gerenciadorgastos.gastos.service.FaturaService;
import com.fabioluisaf.gerenciadorgastos.gastos.service.VencimentosPrevistos.PeriodoDoCartao;
import java.time.Clock;
import java.time.LocalDate;
import java.time.Month;
import java.time.Year;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class FaturasDosRecorrentes {

  private static final int ANOS_A_FRENTE = 1;

  private final FaturaService faturaService;
  private final Clock relogio;

  public LocalDate primeiroDia() {
    return Year.now(relogio).atDay(1);
  }

  public LocalDate ultimoDia() {
    return Year.now(relogio).plusYears(ANOS_A_FRENTE).atMonth(Month.DECEMBER).atEndOfMonth();
  }

  @Transactional
  public void criar(Stream<OcorrenciaPendente> pendentes) {
    pendentes
        .filter(pendente ->
            pendente.recorrente().getMetodoPagamento().getTipo() == TipoMetodoPagamento.CREDITO)
        .map(this::periodoDaFatura)
        .distinct()
        .forEach(
            periodo -> faturaService.obterOuCriar(periodo.metodoPagamentoId(), periodo.periodo()));
  }

  private PeriodoDoCartao periodoDaFatura(OcorrenciaPendente pendente) {
    final var metodo = pendente.recorrente().getMetodoPagamento();

    return new PeriodoDoCartao(
        metodo.getId(), faturaService.sugerirPeriodo(metodo, pendente.data()).orElseThrow());
  }
}
