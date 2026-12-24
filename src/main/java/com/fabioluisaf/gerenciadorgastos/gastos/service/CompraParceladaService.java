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
  private final ParcelamentoComponent parcelamentoComponent;
  private final GastoService gastoService;

  @Transactional
  public CompraParcelada criar(@NotNull @Valid CriarCompraParceladaBody request) {
    final var parcelamento = parcelamentoComponent.planejar(request);
    final var compra = request.toEntity();

    if (request.gastoId() != null) {
      final var gasto = gastoService.buscarAvulsoPorId(request.gastoId());

      gasto.tornarParcela(compra, 1);
      compra.getParcelas().add(gasto);
    }

    return compraParceladaRepository.save(parcelamentoComponent.aplicar(compra, parcelamento));
  }

  @Transactional
  public CompraParcelada atualizar(
      @NotNull UUID id, @NotNull @Valid AtualizarCompraParceladaBody request) {
    final var compra = buscarPorId(id);
    final var parcelamento = parcelamentoComponent.planejar(request);
    final var recriar =
        compra.getValorTotal().compareTo(request.valorTotal()) != 0
            || compra.getParcelas().size() != request.quantidadeParcelas();

    if (recriar) {
      compra.getParcelas().clear();
      compraParceladaRepository.flush();
      compra.alterarValorTotal(request.valorTotal());
    }

    return compraParceladaRepository.saveAndFlush(
        parcelamentoComponent.aplicar(compra, parcelamento));
  }

  @Transactional
  public void excluir(UUID id) {
    compraParceladaRepository.delete(buscarPorId(id));
  }

  public CompraParcelada buscarPorId(UUID id) {
    return compraParceladaRepository.findById(id).orElseThrow(EntityNotFoundException::new);
  }
}
