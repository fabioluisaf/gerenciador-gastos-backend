package com.fabioluisaf.gerenciadorgastos.gastos.controller;

import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.atualizacao.AtualizarMetodoPagamentoBody;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.criacao.CriarMetodoPagamentoBody;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.response.comum.MetodoPagamentoResponse;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.response.totalizacao.UsoMetodoPagamentoResponse;
import com.fabioluisaf.gerenciadorgastos.gastos.service.MetodoPagamentoService;
import com.fabioluisaf.starter.resposta.ApiResponse;
import com.fabioluisaf.starter.resposta.ApiResponsePresenter;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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
@RequestMapping("/metodos-pagamento")
@RequiredArgsConstructor
public class MetodoPagamentoController {

  private final MetodoPagamentoService service;
  private final ApiResponsePresenter presenter;

  @PostMapping
  public ResponseEntity<ApiResponse<MetodoPagamentoResponse>> criar(
      @Valid @RequestBody CriarMetodoPagamentoBody request) {

    final var metodo = service.criar(request);

    return presenter.apresentarCriado(metodo.getId(), MetodoPagamentoResponse.from(metodo));
  }

  @GetMapping
  public ApiResponse<List<MetodoPagamentoResponse>> listar(
      @PageableDefault(sort = {"tipo", "instituicaoFinanceira.nome", "nome"}) Pageable pageable) {

    final var metodos = service.listar(pageable).map(MetodoPagamentoResponse::from);
    return presenter.apresentarPagina(metodos);
  }

  @GetMapping("/uso")
  public ApiResponse<List<UsoMetodoPagamentoResponse>> listarUso() {
    return presenter.apresentar(service.contarUso());
  }

  @PutMapping("/{id}")
  public ApiResponse<MetodoPagamentoResponse> atualizar(
      @PathVariable UUID id, @Valid @RequestBody AtualizarMetodoPagamentoBody request) {

    return presenter.apresentar(MetodoPagamentoResponse.from(service.atualizar(id, request)));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> excluir(@PathVariable UUID id) {
    service.excluir(id);
    return ResponseEntity.noContent().build();
  }
}
