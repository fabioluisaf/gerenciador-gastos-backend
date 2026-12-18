package com.fabioluisaf.gerenciadorgastos.recorrentes.service;

import com.fabioluisaf.gerenciadorgastos.gastos.service.FaturaService;
import com.fabioluisaf.gerenciadorgastos.gastos.service.PlanejadoPrevisto;
import com.fabioluisaf.gerenciadorgastos.gastos.service.PlanejadosPrevistos;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecorrentesPrevistos implements PlanejadosPrevistos {

  private static final int MESES_ATE_O_VENCIMENTO = 3;

  private final RecorrenteService recorrenteService;
  private final FaturaService faturaService;

  public List<RecorrentePrevisto> listarPorReferencia(LocalDate inicio, LocalDate fim) {
    final var vencimentos = faturaService.calcularVencimentos();

    return recorrenteService
        .listarPendentes(inicio.minusMonths(MESES_ATE_O_VENCIMENTO).withDayOfMonth(1), fim)
        .stream()
        .map(pendente ->
            new RecorrentePrevisto(
                pendente,
                vencimentos.dataReferencia(
                    pendente.recorrente().getMetodoPagamento(), pendente.data())))
        .filter(previsto ->
            !previsto.dataReferencia().isBefore(inicio) && !previsto.dataReferencia().isAfter(fim))
        .toList();
  }

  @Override
  public List<PlanejadoPrevisto> listar(LocalDate inicio, LocalDate fim) {
    return listarPorReferencia(inicio, fim).stream()
        .map(RecorrentePrevisto::pendente)
        .map(OcorrenciaPendente::recorrente)
        .map(recorrente ->
            new PlanejadoPrevisto(
                recorrente.getMetodoPagamento(),
                recorrente.getCategoria(),
                recorrente.getNome(),
                recorrente.getValor()))
        .toList();
  }
}
