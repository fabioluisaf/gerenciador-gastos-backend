package com.fabioluisaf.gerenciadorgastos.contas.service;

import com.fabioluisaf.gerenciadorgastos.contas.exception.CompartilhamentoInvalidoException;
import com.fabioluisaf.gerenciadorgastos.contas.model.Compartilhamento;
import com.fabioluisaf.gerenciadorgastos.contas.model.Permissao;
import com.fabioluisaf.gerenciadorgastos.contas.repository.CompartilhamentoRepository;
import com.fabioluisaf.gerenciadorgastos.contas.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CompartilhamentoService {

  private final CompartilhamentoRepository repository;
  private final UsuarioRepository usuarioRepository;
  private final Clock relogio;

  @Transactional(readOnly = true)
  public Optional<Permissao> permissao(UUID usuarioId, UUID contaId) {
    if (usuarioId.equals(contaId)) {
      return Optional.of(Permissao.DONO);
    }

    return repository
        .findById(new Compartilhamento.Chave(contaId, usuarioId))
        .map(Compartilhamento::getPermissao);
  }

  @Transactional(readOnly = true)
  public List<Compartilhamento> listarConcedidos(UUID donoId) {
    return repository.findByDonoIdOrderByConvidadoNome(donoId);
  }

  @Transactional(readOnly = true)
  public List<Compartilhamento> listarRecebidos(UUID convidadoId) {
    return repository.findByConvidadoIdOrderByDonoNome(convidadoId);
  }

  @Transactional
  public Compartilhamento compartilhar(UUID donoId, UUID convidadoId, Permissao permissao) {
    if (donoId.equals(convidadoId)) {
      throw new CompartilhamentoInvalidoException("NAO_E_POSSIVEL_COMPARTILHAR_COM_VOCE_MESMO");
    }
    if (permissao == null || permissao == Permissao.DONO) {
      throw new CompartilhamentoInvalidoException("PERMISSAO_INVALIDA");
    }
    final var convidado =
        usuarioRepository.findById(convidadoId).orElseThrow(EntityNotFoundException::new);
    final var chave = new Compartilhamento.Chave(donoId, convidadoId);

    return repository
        .findById(chave)
        .map(existente -> {
          existente.alterarPermissao(permissao);
          return existente;
        })
        .orElseGet(() ->
            repository.save(
                new Compartilhamento(
                    usuarioRepository.getReferenceById(donoId),
                    convidado,
                    permissao,
                    Instant.now(relogio))));
  }

  @Transactional
  public void remover(UUID donoId, UUID convidadoId) {
    repository.deleteById(new Compartilhamento.Chave(donoId, convidadoId));
  }
}
