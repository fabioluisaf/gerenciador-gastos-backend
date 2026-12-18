package com.fabioluisaf.gerenciadorgastos.contas.controller;

import com.fabioluisaf.gerenciadorgastos.contas.acesso.ContextoConta;
import com.fabioluisaf.gerenciadorgastos.contas.dto.ContaResponse;
import com.fabioluisaf.gerenciadorgastos.contas.dto.UsuarioAtualResponse;
import com.fabioluisaf.gerenciadorgastos.contas.model.Permissao;
import com.fabioluisaf.gerenciadorgastos.contas.service.CompartilhamentoService;
import com.fabioluisaf.gerenciadorgastos.contas.service.UsuarioService;
import com.fabioluisaf.starter.resposta.ApiResponse;
import com.fabioluisaf.starter.resposta.ApiResponsePresenter;
import java.util.ArrayList;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/me")
@RequiredArgsConstructor
public class UsuarioController {

  private final ContextoConta contexto;
  private final UsuarioService usuarioService;
  private final CompartilhamentoService compartilhamentoService;
  private final ApiResponsePresenter presenter;

  @GetMapping
  public ApiResponse<UsuarioAtualResponse> buscar() {
    final var usuario = usuarioService.buscarPorId(contexto.exigir().usuarioId());
    final var contas = new ArrayList<ContaResponse>();

    contas.add(new ContaResponse(usuario.getId(), usuario.getNome(), Permissao.DONO));

    for (final var recebido : compartilhamentoService.listarRecebidos(usuario.getId())) {
      final var dono = recebido.getDono();

      contas.add(new ContaResponse(dono.getId(), dono.getNome(), recebido.getPermissao()));
    }

    return presenter.apresentar(
        new UsuarioAtualResponse(usuario.getId(), usuario.getNome(), contas));
  }
}
