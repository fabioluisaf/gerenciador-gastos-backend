package com.fabioluisaf.gerenciadorgastos.recorrentes.controller;

import com.fabioluisaf.gerenciadorgastos.recorrentes.dto.PrevisaoDetalhadaResponse;
import com.fabioluisaf.gerenciadorgastos.recorrentes.dto.PrevisaoMensalResponse;
import com.fabioluisaf.gerenciadorgastos.recorrentes.service.PrevisaoService;
import com.fabioluisaf.starter.resposta.ApiResponse;
import com.fabioluisaf.starter.resposta.ApiResponsePresenter;
import java.time.YearMonth;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/previsao")
@RequiredArgsConstructor
public class PrevisaoController {

  private final PrevisaoService service;
  private final ApiResponsePresenter presenter;

  @GetMapping
  public ApiResponse<List<PrevisaoMensalResponse>> prever(
      @RequestParam(required = false) YearMonth inicio,
      @RequestParam(defaultValue = "12") int meses) {
    return presenter.apresentar(service.prever(inicio, meses));
  }

  @GetMapping("/{periodo}")
  public ApiResponse<PrevisaoDetalhadaResponse> detalhar(@PathVariable YearMonth periodo) {
    return presenter.apresentar(PrevisaoDetalhadaResponse.from(service.detalhar(periodo)));
  }
}
