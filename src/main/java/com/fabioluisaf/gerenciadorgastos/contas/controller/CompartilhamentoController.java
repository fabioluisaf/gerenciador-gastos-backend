package com.fabioluisaf.gerenciadorgastos.contas.controller;

import com.fabioluisaf.gerenciadorgastos.contas.acesso.ContextoConta;
import com.fabioluisaf.gerenciadorgastos.contas.dto.CompartilhamentoResponse;
import com.fabioluisaf.gerenciadorgastos.contas.dto.CompartilharBody;
import com.fabioluisaf.gerenciadorgastos.contas.service.CompartilhamentoService;
import com.fabioluisaf.starter.resposta.ApiResponse;
import com.fabioluisaf.starter.resposta.ApiResponsePresenter;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/compartilhamentos")
@RequiredArgsConstructor
public class CompartilhamentoController {

  private final ContextoConta contexto;
  private final CompartilhamentoService service;
  private final ApiResponsePresenter presenter;

  @GetMapping
  public ApiResponse<List<CompartilhamentoResponse>> listar() {
    return presenter.apresentar(
        service.listarConcedidos(contexto.exigir().usuarioId()).stream()
            .map(CompartilhamentoResponse::from)
            .toList());
  }

  @PutMapping("/{usuarioId}")
  public ApiResponse<CompartilhamentoResponse> compartilhar(
      @PathVariable UUID usuarioId, @Valid @RequestBody CompartilharBody request) {

    final var compartilhamento =
        service.compartilhar(contexto.exigir().usuarioId(), usuarioId, request.permissao());

    return presenter.apresentar(CompartilhamentoResponse.from(compartilhamento));
  }

  @DeleteMapping("/{usuarioId}")
  public ResponseEntity<Void> remover(@PathVariable UUID usuarioId) {
    service.remover(contexto.exigir().usuarioId(), usuarioId);
    return ResponseEntity.noContent().build();
  }

  @DeleteMapping("/recebidos/{donoId}")
  public ResponseEntity<Void> sair(@PathVariable UUID donoId) {
    service.remover(donoId, contexto.exigir().usuarioId());
    return ResponseEntity.noContent().build();
  }
}
