package com.fabioluisaf.gerenciadorgastos.contas.acesso;

import com.fabioluisaf.gerenciadorgastos.contas.exception.AcessoContaNegadoException;
import com.fabioluisaf.gerenciadorgastos.contas.service.CompartilhamentoService;
import com.fabioluisaf.gerenciadorgastos.contas.service.UsuarioService;
import com.fabioluisaf.starter.identidade.IdentidadeExterna;
import com.fabioluisaf.starter.identidade.IdentidadeProperties;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AcessoContaService {

  private static final Set<String> METODOS_DE_LEITURA = Set.of("GET", "HEAD", "OPTIONS");
  private static final List<String> ROTAS_PESSOAIS = List.of("/me", "/compartilhamentos");

  private final IdentidadeProperties properties;
  private final UsuarioService usuarioService;
  private final CompartilhamentoService compartilhamentoService;

  public ContaAtual resolver(
      IdentidadeExterna identidade, String contaSolicitada, String caminho, String metodo) {
    if (!properties.permite(identidade.sujeito())) {
      throw new AcessoContaNegadoException(HttpStatus.FORBIDDEN, "ACESSO_NEGADO");
    }

    final var usuarioId = usuarioService.identificar(identidade).getId();

    if (contaSolicitada == null || contaSolicitada.isBlank() || ehRotaPessoal(caminho)) {
      return ContaAtual.propria(usuarioId);
    }

    final var contaId = contaId(contaSolicitada);
    final var permissao =
        compartilhamentoService
            .permissao(usuarioId, contaId)
            .orElseThrow(() ->
                new AcessoContaNegadoException(HttpStatus.FORBIDDEN, "CONTA_NAO_COMPARTILHADA"));

    if (!permissao.podeEditar() && !METODOS_DE_LEITURA.contains(metodo)) {
      throw new AcessoContaNegadoException(HttpStatus.FORBIDDEN, "CONTA_SOMENTE_LEITURA");
    }

    return new ContaAtual(usuarioId, contaId, permissao);
  }

  private static boolean ehRotaPessoal(String caminho) {
    return ROTAS_PESSOAIS.stream()
        .anyMatch(rota -> caminho.equals(rota) || caminho.startsWith(rota + "/"));
  }

  private static UUID contaId(String contaSolicitada) {
    try {
      return UUID.fromString(contaSolicitada.trim());
    } catch (IllegalArgumentException _) {
      throw new AcessoContaNegadoException(HttpStatus.BAD_REQUEST, "CONTA_INVALIDA");
    }
  }
}
