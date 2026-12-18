package com.fabioluisaf.gerenciadorgastos.contas.acesso;

import com.fabioluisaf.gerenciadorgastos.contas.exception.AcessoContaNegadoException;
import com.fabioluisaf.starter.identidade.ProvedorIdentidade;
import com.fabioluisaf.starter.resposta.ApiResponsePresenter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class ContaFilter extends OncePerRequestFilter {

  public static final String CABECALHO_CONTA = "X-Conta-Id";

  private final ProvedorIdentidade provedor;
  private final AcessoContaService acessoContaService;
  private final ApiResponsePresenter presenter;
  private final ObjectMapper mapper;

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {

    final var identidade = provedor.identificar(request).orElse(null);

    if (identidade == null) {
      responderErro(request, response, HttpStatus.UNAUTHORIZED, "NAO_AUTENTICADO");
      return;
    }

    final ContaAtual conta;

    try {
      conta =
          acessoContaService.resolver(
              identidade,
              request.getHeader(CABECALHO_CONTA),
              caminho(request),
              request.getMethod());
    } catch (AcessoContaNegadoException e) {
      responderErro(request, response, e.getStatus(), e.getMessage());
      return;
    }

    request.setAttribute(ContextoConta.ATRIBUTO, conta);
    chain.doFilter(request, response);
  }

  private static String caminho(HttpServletRequest request) {
    return request.getRequestURI().substring(request.getContextPath().length());
  }

  private void responderErro(
      HttpServletRequest request, HttpServletResponse response, HttpStatus status, String mensagem)
      throws IOException {

    response.setStatus(status.value());
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    response.setCharacterEncoding("UTF-8");

    mapper.writeValue(
        response.getOutputStream(),
        presenter.apresentarErro(status, mensagem, request.getRequestURI()));
  }
}
