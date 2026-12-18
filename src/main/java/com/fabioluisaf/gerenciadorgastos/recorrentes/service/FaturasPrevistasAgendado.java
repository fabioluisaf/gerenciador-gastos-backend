package com.fabioluisaf.gerenciadorgastos.recorrentes.service;

import com.fabioluisaf.gerenciadorgastos.contas.acesso.ContextoConta;
import com.fabioluisaf.gerenciadorgastos.contas.model.Usuario;
import com.fabioluisaf.gerenciadorgastos.contas.repository.UsuarioRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class FaturasPrevistasAgendado {

  private final UsuarioRepository usuarioRepository;
  private final RecorrenteService recorrenteService;
  private final ContextoConta contexto;

  @Scheduled(initialDelayString = "PT30S", fixedDelayString = "PT6H")
  public void criar() {
    usuarioRepository.findAll().stream()
        .map(Usuario::getId)
        .forEach(contaId -> contexto.executarComo(contaId, () -> criarDaContaAtual(contaId)));
  }

  private void criarDaContaAtual(UUID contaId) {
    try {
      recorrenteService.criarFaturasPrevistas();
    } catch (RuntimeException excecao) {
      log.error("Falha ao criar as faturas previstas da conta {}", contaId, excecao);
    }
  }
}
