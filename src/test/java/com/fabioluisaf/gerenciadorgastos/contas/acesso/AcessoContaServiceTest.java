package com.fabioluisaf.gerenciadorgastos.contas.acesso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fabioluisaf.gerenciadorgastos.contas.exception.AcessoContaNegadoException;
import com.fabioluisaf.gerenciadorgastos.contas.model.Permissao;
import com.fabioluisaf.gerenciadorgastos.contas.model.Usuario;
import com.fabioluisaf.gerenciadorgastos.contas.service.CompartilhamentoService;
import com.fabioluisaf.gerenciadorgastos.contas.service.UsuarioService;
import com.fabioluisaf.starter.identidade.IdentidadeExterna;
import com.fabioluisaf.starter.identidade.IdentidadeProperties;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class AcessoContaServiceTest {

  private static final IdentidadeExterna ANA =
      new IdentidadeExterna("tailscale", "ana@exemplo.com", "Ana");
  private static final UUID ANA_ID = UUID.randomUUID();
  private static final UUID CONTA_ID = UUID.randomUUID();

  private UsuarioService usuarioService;
  private CompartilhamentoService compartilhamentoService;
  private AcessoContaService service;

  @BeforeEach
  void configurar() {
    usuarioService = mock(UsuarioService.class);
    compartilhamentoService = mock(CompartilhamentoService.class);

    final var usuario = mock(Usuario.class);

    when(usuario.getId()).thenReturn(ANA_ID);
    when(usuarioService.identificar(ANA)).thenReturn(usuario);

    service = criar(List.of());
  }

  private AcessoContaService criar(List<String> permitidos) {
    return new AcessoContaService(
        new IdentidadeProperties(null, permitidos, null), usuarioService, compartilhamentoService);
  }

  @Test
  void usaAPropriaContaSemContaSolicitada() {
    final var conta = service.resolver(ANA, null, "/gastos", "POST");

    assertEquals(ContaAtual.propria(ANA_ID), conta);
    assertEquals(ContaAtual.propria(ANA_ID), service.resolver(ANA, "  ", "/gastos", "POST"));
  }

  @Test
  void rotasPessoaisIgnoramAContaSolicitada() {
    assertEquals(
        ContaAtual.propria(ANA_ID), service.resolver(ANA, CONTA_ID.toString(), "/me", "GET"));
    assertEquals(
        ContaAtual.propria(ANA_ID),
        service.resolver(ANA, CONTA_ID.toString(), "/compartilhamentos/123", "DELETE"));
    verify(compartilhamentoService, never()).permissao(any(), any());
  }

  @Test
  void usaAContaCompartilhadaComAPermissaoRecebida() {
    when(compartilhamentoService.permissao(ANA_ID, CONTA_ID))
        .thenReturn(Optional.of(Permissao.EDICAO));

    final var conta = service.resolver(ANA, " " + CONTA_ID + " ", "/mes", "PUT");

    assertEquals(new ContaAtual(ANA_ID, CONTA_ID, Permissao.EDICAO), conta);
  }

  @Test
  void contaSomenteLeituraAceitaApenasLeituras() {
    when(compartilhamentoService.permissao(ANA_ID, CONTA_ID))
        .thenReturn(Optional.of(Permissao.LEITURA));

    for (final var metodo : List.of("GET", "HEAD", "OPTIONS")) {
      assertEquals(
          Permissao.LEITURA,
          service.resolver(ANA, CONTA_ID.toString(), "/gastos", metodo).permissao());
    }

    assertNegado(
        HttpStatus.FORBIDDEN,
        "CONTA_SOMENTE_LEITURA",
        () -> service.resolver(ANA, CONTA_ID.toString(), "/gastos", "POST"));
  }

  @Test
  void recusaContaNaoCompartilhadaOuInvalida() {
    when(compartilhamentoService.permissao(ANA_ID, CONTA_ID)).thenReturn(Optional.empty());

    assertNegado(
        HttpStatus.FORBIDDEN,
        "CONTA_NAO_COMPARTILHADA",
        () -> service.resolver(ANA, CONTA_ID.toString(), "/gastos", "GET"));
    assertNegado(
        HttpStatus.BAD_REQUEST,
        "CONTA_INVALIDA",
        () -> service.resolver(ANA, "nao-e-uuid", "/gastos", "GET"));
  }

  @Test
  void recusaQuemNaoEstaNaListaDePermitidosSemCriarUsuario() {
    final var restrito = criar(List.of("bia@exemplo.com"));

    assertNegado(
        HttpStatus.FORBIDDEN,
        "ACESSO_NEGADO",
        () -> restrito.resolver(ANA, null, "/gastos", "GET"));
    verify(usuarioService, never()).identificar(any());
  }

  private static void assertNegado(HttpStatus status, String codigo, Runnable acao) {
    final var erro = assertThrows(AcessoContaNegadoException.class, acao::run);

    assertEquals(status, erro.getStatus());
    assertEquals(codigo, erro.getMessage());
  }
}
