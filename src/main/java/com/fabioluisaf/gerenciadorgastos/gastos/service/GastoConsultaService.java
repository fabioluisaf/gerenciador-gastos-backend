package com.fabioluisaf.gerenciadorgastos.gastos.service;

import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.consulta.BuscarGastosPorIntervaloUrlParams;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.consulta.FiltrarGastosUrlParams;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.consulta.FiltrarPeriodosUrlParams;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.consulta.FiltrarTotaisUrlParams;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.response.listagem.PeriodoComGastosResponse;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.response.totalizacao.TotalCategoriaResponse;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.response.totalizacao.TotalGastosResponse;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.response.totalizacao.TotalMetodoPagamentoResponse;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.response.totalizacao.UsoCategoriaResponse;
import com.fabioluisaf.gerenciadorgastos.gastos.model.Gasto;
import com.fabioluisaf.gerenciadorgastos.gastos.repository.FiltroGastos;
import com.fabioluisaf.gerenciadorgastos.gastos.repository.GastoRepository;
import com.fabioluisaf.gerenciadorgastos.gastos.repository.GastoSpecifications;
import com.fabioluisaf.gerenciadorgastos.shared.paginacao.Paginas;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GastoConsultaService {

  private final GastoRepository gastoRepository;
  private final PlanejadosPrevistos planejadosPrevistos;

  public List<PeriodoComGastosResponse> listarPeriodosRealizados(FiltrarPeriodosUrlParams filtros) {
    return gastoRepository.listarPeriodosRealizados(filtroDePeriodos(filtros));
  }

  public List<PeriodoComGastosResponse> listarPeriodosPlanejados(FiltrarPeriodosUrlParams filtros) {
    return gastoRepository.listarPeriodosPlanejados(filtroDePeriodos(filtros));
  }

  private static FiltroGastos filtroDePeriodos(FiltrarPeriodosUrlParams filtros) {
    return FiltroGastos.porMetodosECategorias(filtros.metodoPagamentoId(), filtros.categoria())
        .comNome(filtros.nome());
  }

  public Page<Gasto> listarRealizados(FiltrarGastosUrlParams filtros, Pageable pageable) {
    return listar(true, filtros, pageable);
  }

  public Page<Gasto> listarPlanejados(FiltrarGastosUrlParams filtros, Pageable pageable) {
    return listar(false, filtros, PageRequest.of(pageable.getPageNumber(), pageable.getPageSize()));
  }

  private Page<Gasto> listar(boolean realizado, FiltrarGastosUrlParams filtros, Pageable pageable) {
    final var filtro =
        FiltroGastos.de(
                filtros.inicio(),
                filtros.fim(),
                filtros.metodoPagamentoId(),
                filtros.categoria(),
                filtros.faturaId())
            .comNome(filtros.nome());
    return gastoRepository.findAll(GastoSpecifications.listagem(realizado, filtro), pageable);
  }

  public Page<TotalCategoriaResponse> totalizarPorCategoria(
      BuscarGastosPorIntervaloUrlParams request, Pageable pageable) {

    final var totais =
        gastoRepository.totalizarPorCategoria(
            request.inicio(), request.fim(), semPaginas(pageable));

    return somarPrevistos(
        totais,
        request,
        pageable,
        TotalCategoriaResponse::categoria,
        previsto -> TotalCategoriaResponse.soPlanejado(previsto.categoria(), previsto.valor()),
        (total, previsto) -> total.somarPlanejado(previsto.planejado()));
  }

  public Page<TotalMetodoPagamentoResponse> totalizarPorMetodoPagamento(
      BuscarGastosPorIntervaloUrlParams request, Pageable pageable) {

    final var totais =
        gastoRepository.totalizarPorMetodoPagamento(
            request.inicio(), request.fim(), semPaginas(pageable));

    return somarPrevistos(
        totais,
        request,
        pageable,
        TotalMetodoPagamentoResponse::metodoPagamentoId,
        previsto ->
            TotalMetodoPagamentoResponse.soPlanejado(previsto.metodoPagamento(), previsto.valor()),
        (total, previsto) -> total.somarPlanejado(previsto.planejado()));
  }

  public TotalGastosResponse totalizar(FiltrarTotaisUrlParams filtros) {
    final var filtro =
        FiltroGastos.de(
                filtros.inicio(),
                filtros.fim(),
                filtros.metodoPagamentoId(),
                filtros.categoria(),
                null)
            .comNome(filtros.nome());
    final var previsto =
        planejadosPrevistos.listar(filtro.inicio(), filtro.fim()).stream()
            .filter(planejado ->
                filtro.abrange(
                    planejado.metodoPagamento().getId(), planejado.categoria(), planejado.nome()))
            .map(PlanejadoPrevisto::valor)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

    return gastoRepository.totalizar(filtro).somarPlanejado(previsto);
  }

  private <T> Page<T> somarPrevistos(
      Page<T> totais,
      BuscarGastosPorIntervaloUrlParams request,
      Pageable pageable,
      Function<T, Object> chave,
      Function<PlanejadoPrevisto, T> paraTotal,
      BinaryOperator<T> somar) {

    final var porChave = new LinkedHashMap<Object, T>();
    totais.forEach(total -> porChave.put(chave.apply(total), total));
    planejadosPrevistos.listar(request.inicio(), request.fim()).stream()
        .map(paraTotal)
        .forEach(total -> porChave.merge(chave.apply(total), total, somar));

    return Paginas.paginar(List.copyOf(porChave.values()), pageable);
  }

  private static Pageable semPaginas(Pageable pageable) {
    return Pageable.unpaged(pageable.getSort());
  }

  public List<UsoCategoriaResponse> listarCategorias() {
    return gastoRepository.contarGastosPorCategoria();
  }
}
