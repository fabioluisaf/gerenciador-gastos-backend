package com.fabioluisaf.gerenciadorgastos.gastos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.consulta.BuscarGastosPorIntervaloUrlParams;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.consulta.FiltrarGastosUrlParams;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.consulta.FiltrarPeriodosUrlParams;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.consulta.FiltrarTotaisUrlParams;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.response.comum.InstituicaoFinanceiraResponse;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.response.listagem.PeriodoComGastosResponse;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.response.totalizacao.TotalCategoriaResponse;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.response.totalizacao.TotalGastosResponse;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.response.totalizacao.TotalMetodoPagamentoResponse;
import com.fabioluisaf.gerenciadorgastos.gastos.model.Gasto;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.InstituicoesTeste;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.MetodoPagamento;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.TipoMetodoPagamento;
import com.fabioluisaf.gerenciadorgastos.gastos.repository.FiltroGastos;
import com.fabioluisaf.gerenciadorgastos.gastos.repository.GastoRepository;
import com.fabioluisaf.gerenciadorgastos.shared.model.IdsTeste;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

class GastoConsultaServiceTest {

  private GastoRepository repository;
  private FaturaService faturaService;
  private PlanejadosPrevistos planejadosPrevistos;
  private GastoConsultaService service;
  private UUID metodoPagamentoId;

  @BeforeEach
  void configurar() {
    repository = mock(GastoRepository.class);
    faturaService = mock(FaturaService.class);
    planejadosPrevistos = mock(PlanejadosPrevistos.class);
    service = new GastoConsultaService(repository, planejadosPrevistos);
    metodoPagamentoId = UUID.randomUUID();
  }

  @Test
  void listaPeriodosAplicandoOsFiltrosDeMetodoECategoria() {
    final var periodos =
        List.of(
            new PeriodoComGastosResponse(2025, 12, 31), new PeriodoComGastosResponse(2024, 2, 4));
    final var filtro =
        FiltroGastos.porMetodosECategorias(List.of(metodoPagamentoId), List.of("Casa", "Lazer"));
    when(repository.listarPeriodosRealizados(filtro)).thenReturn(periodos);

    assertSame(
        periodos,
        service.listarPeriodosRealizados(
            new FiltrarPeriodosUrlParams(
                List.of(metodoPagamentoId), List.of("Lazer", "Casa", "Casa"), null)));
    verify(repository).listarPeriodosRealizados(filtro);
  }

  @Test
  @SuppressWarnings("unchecked")
  void listaRealizadosEPlanejadosPelaEspecificacaoComAPaginacaoRecebida() {
    final var pageable = PageRequest.of(1, 10);
    final var realizados = new PageImpl<Gasto>(List.of(), pageable, 12);
    final var planejados = new PageImpl<Gasto>(List.of(), pageable, 3);
    final var filtros =
        new FiltrarGastosUrlParams(
            LocalDate.of(2026, 11, 1),
            null,
            List.of(metodoPagamentoId),
            List.of("Casa"),
            null,
            null);
    when(repository.findAll(any(Specification.class), eq(pageable)))
        .thenReturn(realizados, planejados);

    assertSame(realizados, service.listarRealizados(filtros, pageable));
    assertSame(planejados, service.listarPlanejados(filtros, pageable));
    verify(repository, times(2)).findAll(any(Specification.class), eq(pageable));
  }

  @Test
  void somaOsRecorrentesPrevistosAosPlanejadosEPaginaDepoisDaSoma() {
    final var request =
        new BuscarGastosPorIntervaloUrlParams(
            LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));
    final var sort = Sort.by("categoria");
    final var todos = Pageable.unpaged(sort);
    final var pix = metodo(metodoPagamentoId, "Pix Caixa");
    final var nubank = metodo(UUID.randomUUID(), "Pix Nubank");
    when(repository.totalizarPorCategoria(request.inicio(), request.fim(), todos))
        .thenReturn(
            new PageImpl<>(
                List.of(
                    new TotalCategoriaResponse(
                        "Casa", new BigDecimal("10.50"), new BigDecimal("20.75")))));
    when(repository.totalizarPorMetodoPagamento(request.inicio(), request.fim(), todos))
        .thenReturn(
            new PageImpl<>(
                List.of(
                    new TotalMetodoPagamentoResponse(
                        metodoPagamentoId,
                        InstituicaoFinanceiraResponse.from(InstituicoesTeste.caixa()),
                        TipoMetodoPagamento.PIX,
                        "Pix Caixa",
                        new BigDecimal("10.50"),
                        new BigDecimal("20.75")))));
    when(planejadosPrevistos.listar(request.inicio(), request.fim()))
        .thenReturn(
            List.of(
                new PlanejadoPrevisto(pix, "Casa", "Internet", new BigDecimal("100")),
                new PlanejadoPrevisto(nubank, "Lazer", "Patins", new BigDecimal("30"))));

    final var categorias = service.totalizarPorCategoria(request, PageRequest.of(0, 1, sort));
    final var metodos = service.totalizarPorMetodoPagamento(request, PageRequest.of(1, 1, sort));

    assertEquals(
        List.of(
            new TotalCategoriaResponse("Casa", new BigDecimal("10.50"), new BigDecimal("120.75"))),
        categorias.getContent());
    assertEquals(2, categorias.getTotalElements());
    assertEquals(
        List.of(
            new TotalMetodoPagamentoResponse(
                nubank.getId(),
                InstituicaoFinanceiraResponse.from(InstituicoesTeste.caixa()),
                TipoMetodoPagamento.PIX,
                "Pix Nubank",
                BigDecimal.ZERO,
                new BigDecimal("30"))),
        metodos.getContent());
    assertEquals(2, metodos.getTotalElements());
    verifyNoInteractions(faturaService);
  }

  @Test
  void totalFiltradoSoSomaOsRecorrentesQueOFiltroAbrange() {
    final var filtros =
        new FiltrarTotaisUrlParams(
            LocalDate.of(2026, 12, 1),
            LocalDate.of(2026, 12, 31),
            List.of(metodoPagamentoId),
            null,
            "patins");
    final var filtro =
        FiltroGastos.de(filtros.inicio(), filtros.fim(), List.of(metodoPagamentoId), null, null)
            .comNome("patins");
    final var pix = metodo(metodoPagamentoId, "Pix Caixa");
    when(repository.totalizar(filtro))
        .thenReturn(new TotalGastosResponse(new BigDecimal("60"), new BigDecimal("90")));
    when(planejadosPrevistos.listar(filtros.inicio(), filtros.fim()))
        .thenReturn(
            List.of(
                new PlanejadoPrevisto(pix, "Lazer", "Pátins de quarta", new BigDecimal("30")),
                new PlanejadoPrevisto(pix, "Casa", "Internet", new BigDecimal("100")),
                new PlanejadoPrevisto(
                    metodo(UUID.randomUUID(), "Pix Nubank"),
                    "Lazer",
                    "Patins",
                    new BigDecimal("60"))));

    assertEquals(
        new TotalGastosResponse(new BigDecimal("60"), new BigDecimal("120")),
        service.totalizar(filtros));
  }

  private static MetodoPagamento metodo(UUID id, String nome) {
    final var metodo = MetodoPagamento.criar(TipoMetodoPagamento.PIX, null, null);
    IdsTeste.definir(metodo, id);
    metodo.setNome(nome);
    metodo.setInstituicaoFinanceira(InstituicoesTeste.caixa());

    return metodo;
  }
}
