package com.fabioluisaf.gerenciadorgastos.gastos.service;

import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.atualizacao.AtualizarCompraParceladaBody;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.criacao.CriarCompraParceladaBody;
import com.fabioluisaf.gerenciadorgastos.gastos.model.CompraParcelada;
import com.fabioluisaf.gerenciadorgastos.gastos.repository.CompraParceladaRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CompraParceladaService {

  private final CompraParceladaRepository compraParceladaRepository;
  private final MetodoPagamentoService metodoPagamentoService;
  private final ParcelamentoComponent parcelamentoComponent;
  private final FaturaService faturaService;
  private final GastoService gastoService;

  @Transactional
  public CompraParcelada criar(@NotNull @Valid CriarCompraParceladaBody request) {
    parcelamentoComponent.validarValores(
        request.valorTotal(), request.quantidadeParcelas(), request.valoresParcelas());

    final var compra = request.toEntity();
    final var metodo =
        metodoPagamentoService.buscarCreditoPorId(
            request.metodoPagamentoId(), "COMPRA_PARCELADA_EXIGE_CREDITO");
    final var periodoInicial =
        faturaService.resolverPeriodo(metodo, request.data(), request.faturaPeriodo());
    final var faturas =
        parcelamentoComponent.obterFaturas(metodo, periodoInicial, request.quantidadeParcelas());

    if (request.gastoId() != null) {
      final var gasto = gastoService.buscarAvulsoPorId(request.gastoId());

      gasto.tornarParcela(compra, 1);
      compra.getParcelas().add(gasto);
    }

    parcelamentoComponent.gerarParcelas(compra, request.quantidadeParcelas());
    compra.getParcelas().forEach(parcela -> parcela.marcarRealizado(request.estaRealizada()));
    parcelamentoComponent.aplicarValores(compra, request.valoresParcelas());
    parcelamentoComponent.aplicarDados(
        compra,
        request.data(),
        request.nome(),
        request.categoria(),
        metodo,
        faturas,
        request.descricao());

    return compraParceladaRepository.save(compra);
  }

  @Transactional
  public CompraParcelada atualizar(
      @NotNull UUID id, @NotNull @Valid AtualizarCompraParceladaBody request) {
    parcelamentoComponent.validarValores(
        request.valorTotal(), request.quantidadeParcelas(), request.valoresParcelas());
    final var metodo =
        metodoPagamentoService.buscarCreditoPorId(
            request.metodoPagamentoId(), "COMPRA_PARCELADA_EXIGE_CREDITO");
    final var periodoInicial =
        faturaService.resolverPeriodo(metodo, request.data(), request.faturaPeriodo());

    final var compra = buscarPorId(id);
    final var parcelas = compra.getParcelas();
    final var recriar =
        compra.getValorTotal().compareTo(request.valorTotal()) != 0
            || parcelas.size() != request.quantidadeParcelas();
    final var faturas =
        parcelamentoComponent.obterFaturas(metodo, periodoInicial, request.quantidadeParcelas());

    if (recriar) {
      parcelas.clear();
      compraParceladaRepository.flush();

      compra.alterarValorTotal(request.valorTotal());
      parcelamentoComponent.gerarParcelas(compra, request.quantidadeParcelas());
    } else if (request.valoresParcelas() == null) {
      parcelamentoComponent.recalcularValores(compra);
    }

    parcelamentoComponent.aplicarDados(
        compra,
        request.data(),
        request.nome(),
        request.categoria(),
        metodo,
        faturas,
        request.descricao());

    parcelamentoComponent.aplicarValores(compra, request.valoresParcelas());

    parcelas.forEach(parcela -> parcela.marcarRealizado(request.realizado()));

    return compraParceladaRepository.saveAndFlush(compra);
  }

  @Transactional
  public void excluir(UUID id) {
    compraParceladaRepository.delete(buscarPorId(id));
  }

  public CompraParcelada buscarPorId(UUID id) {
    return compraParceladaRepository.findById(id).orElseThrow(EntityNotFoundException::new);
  }
}
