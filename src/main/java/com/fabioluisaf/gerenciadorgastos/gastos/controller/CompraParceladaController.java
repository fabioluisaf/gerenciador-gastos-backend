package com.fabioluisaf.gerenciadorgastos.gastos.controller;

import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.atualizacao.AtualizarCompraParceladaBody;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.criacao.CriarCompraParceladaBody;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.response.detalhe.CompraParceladaResponse;
import com.fabioluisaf.gerenciadorgastos.gastos.service.CompraParceladaService;
import com.fabioluisaf.starter.resposta.ApiResponse;
import com.fabioluisaf.starter.resposta.ApiResponsePresenter;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/compras-parceladas")
@RequiredArgsConstructor
public class CompraParceladaController {

  private final CompraParceladaService service;
  private final ApiResponsePresenter presenter;

  @PostMapping
  public ResponseEntity<ApiResponse<CompraParceladaResponse>> criar(
      @Valid @RequestBody CriarCompraParceladaBody request) {

    final var compra = service.criar(request);

    return presenter.apresentarCriado(compra.getId(), CompraParceladaResponse.from(compra));
  }

  @GetMapping("/{id}")
  public ApiResponse<CompraParceladaResponse> buscarPorId(@PathVariable UUID id) {
    return presenter.apresentar(CompraParceladaResponse.from(service.buscarPorId(id)));
  }

  @PutMapping("/{id}")
  public ApiResponse<CompraParceladaResponse> atualizar(
      @PathVariable UUID id, @Valid @RequestBody AtualizarCompraParceladaBody request) {

    return presenter.apresentar(CompraParceladaResponse.from(service.atualizar(id, request)));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> excluir(@PathVariable UUID id) {
    service.excluir(id);
    return ResponseEntity.noContent().build();
  }
}
