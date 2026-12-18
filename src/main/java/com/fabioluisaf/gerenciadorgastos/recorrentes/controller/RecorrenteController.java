package com.fabioluisaf.gerenciadorgastos.recorrentes.controller;

import com.fabioluisaf.gerenciadorgastos.gastos.dto.response.listagem.GastoResumidoResponse;
import com.fabioluisaf.gerenciadorgastos.recorrentes.dto.CriarRecorrentesBody;
import com.fabioluisaf.gerenciadorgastos.recorrentes.dto.LancarOcorrenciaBody;
import com.fabioluisaf.gerenciadorgastos.recorrentes.dto.OcorrenciaPendenteResponse;
import com.fabioluisaf.gerenciadorgastos.recorrentes.dto.OcorrenciaResolvidaResponse;
import com.fabioluisaf.gerenciadorgastos.recorrentes.dto.RecorrenteResponse;
import com.fabioluisaf.gerenciadorgastos.recorrentes.dto.SalvarRecorrenteBody;
import com.fabioluisaf.gerenciadorgastos.recorrentes.dto.SugestaoResponse;
import com.fabioluisaf.gerenciadorgastos.recorrentes.dto.VincularOcorrenciaBody;
import com.fabioluisaf.gerenciadorgastos.recorrentes.model.GastoRecorrente;
import com.fabioluisaf.gerenciadorgastos.recorrentes.service.OcorrenciaRecorrenteService;
import com.fabioluisaf.gerenciadorgastos.recorrentes.service.RecorrenteService;
import com.fabioluisaf.gerenciadorgastos.recorrentes.service.SugestaoRecorrenteService;
import com.fabioluisaf.starter.resposta.ApiResponse;
import com.fabioluisaf.starter.resposta.ApiResponsePresenter;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/recorrentes")
@RequiredArgsConstructor
public class RecorrenteController {

  private final RecorrenteService service;
  private final OcorrenciaRecorrenteService ocorrenciaService;
  private final SugestaoRecorrenteService sugestaoService;
  private final ApiResponsePresenter presenter;

  @GetMapping
  public ApiResponse<List<RecorrenteResponse>> listar() {
    return presenter.apresentar(service.listar());
  }

  @GetMapping("/{id}")
  public ApiResponse<RecorrenteResponse> buscarPorId(@PathVariable UUID id) {
    return presenter.apresentar(service.detalhar(id));
  }

  @PostMapping
  public ResponseEntity<ApiResponse<RecorrenteResponse>> criar(
      @Valid @RequestBody SalvarRecorrenteBody request) {
    final var id = service.criar(request).getId();

    return presenter.apresentarCriado(id, service.detalhar(id));
  }

  @PostMapping("/lote")
  public ResponseEntity<ApiResponse<List<UUID>>> criarTodos(
      @Valid @RequestBody CriarRecorrentesBody request) {
    final var ids = service.criarTodos(request).stream().map(GastoRecorrente::getId).toList();

    return ResponseEntity.status(HttpStatus.CREATED).body(presenter.apresentar(ids));
  }

  @PutMapping("/{id}")
  public ApiResponse<RecorrenteResponse> atualizar(
      @PathVariable UUID id, @Valid @RequestBody SalvarRecorrenteBody request) {

    service.atualizar(id, request);

    return presenter.apresentar(service.detalhar(id));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> excluir(@PathVariable UUID id) {
    service.excluir(id);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/sugestoes")
  public ApiResponse<List<SugestaoResponse>> sugerir() {
    return presenter.apresentar(sugestaoService.sugerir());
  }

  @GetMapping("/pendentes")
  public ApiResponse<List<OcorrenciaPendenteResponse>> listarPendentes(
      @RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate inicio,
      @RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate fim) {

    return presenter.apresentar(
        service.consultarPendentes(inicio, fim).stream()
            .map(OcorrenciaPendenteResponse::from)
            .toList());
  }

  @GetMapping("/{id}/ocorrencias")
  public ApiResponse<List<OcorrenciaResolvidaResponse>> listarResolvidas(@PathVariable UUID id) {
    return presenter.apresentar(
        service.listarResolvidas(id).stream().map(OcorrenciaResolvidaResponse::from).toList());
  }

  @PostMapping("/{id}/ocorrencias/{data}/lancamento")
  public ResponseEntity<ApiResponse<GastoResumidoResponse>> lancar(
      @PathVariable UUID id,
      @PathVariable @DateTimeFormat(iso = ISO.DATE) LocalDate data,
      @Valid @RequestBody LancarOcorrenciaBody request) {

    final var gasto = GastoResumidoResponse.from(ocorrenciaService.lancar(id, data, request));

    return ResponseEntity.status(HttpStatus.CREATED).body(presenter.apresentar(gasto));
  }

  @PutMapping("/{id}/ocorrencias/{data}/vinculo")
  public ResponseEntity<Void> vincular(
      @PathVariable UUID id,
      @PathVariable @DateTimeFormat(iso = ISO.DATE) LocalDate data,
      @Valid @RequestBody VincularOcorrenciaBody request) {

    ocorrenciaService.vincular(id, data, request.gastoId());
    return ResponseEntity.noContent().build();
  }

  @PutMapping("/{id}/ocorrencias/{data}/pulo")
  public ResponseEntity<Void> pular(
      @PathVariable UUID id, @PathVariable @DateTimeFormat(iso = ISO.DATE) LocalDate data) {

    ocorrenciaService.pular(id, data);
    return ResponseEntity.noContent().build();
  }

  @DeleteMapping("/{id}/ocorrencias/{data}/pulo")
  public ResponseEntity<Void> desfazerPulo(
      @PathVariable UUID id, @PathVariable @DateTimeFormat(iso = ISO.DATE) LocalDate data) {

    ocorrenciaService.desfazerPulo(id, data);
    return ResponseEntity.noContent().build();
  }
}
