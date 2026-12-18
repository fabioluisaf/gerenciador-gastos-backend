package com.fabioluisaf.gerenciadorgastos.contas.service;

import com.fabioluisaf.gerenciadorgastos.contas.identidade.DadosLegadosProperties;
import com.fabioluisaf.gerenciadorgastos.contas.model.Usuario;
import com.fabioluisaf.gerenciadorgastos.contas.repository.UsuarioRepository;
import com.fabioluisaf.starter.identidade.IdentidadeExterna;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class UsuarioService {

  private final UsuarioRepository repository;
  private final DadosLegadosProperties dadosLegados;
  private final TransactionTemplate transacao;
  private final Clock relogio;

  public Usuario identificar(IdentidadeExterna identidade) {
    try {
      return Objects.requireNonNull(transacao.execute(_ -> buscarOuCriar(identidade)));
    } catch (DataIntegrityViolationException _) {
      return repository
          .findByProvedorAndSujeito(identidade.provedor(), identidade.sujeito())
          .orElseThrow();
    }
  }

  public Usuario buscarPorId(UUID id) {
    return repository.findById(id).orElseThrow();
  }

  private Usuario buscarOuCriar(IdentidadeExterna identidade) {
    return repository
        .findByProvedorAndSujeito(identidade.provedor(), identidade.sujeito())
        .map(usuario -> atualizarNome(usuario, identidade.nome()))
        .or(() -> reivindicarDadosLegados(identidade))
        .orElseGet(() ->
            repository.saveAndFlush(
                new Usuario(
                    identidade.provedor(),
                    identidade.sujeito(),
                    identidade.nome(),
                    Instant.now(relogio))));
  }

  private Usuario atualizarNome(Usuario usuario, String nome) {
    if (!usuario.getNome().equals(nome)) {
      usuario.setNome(nome);
    }

    return usuario;
  }

  private Optional<Usuario> reivindicarDadosLegados(IdentidadeExterna identidade) {
    if (!identidade.sujeito().equals(dadosLegados.donoDadosLegados())) {
      return Optional.empty();
    }

    return repository
        .findFirstByProvedor(Usuario.PROVEDOR_LEGADO)
        .map(legado -> {
          legado.vincular(identidade.provedor(), identidade.sujeito());
          legado.setNome(identidade.nome());
          log.info(
              "Dados anteriores à separação por usuário vinculados ao usuário {}", legado.getId());

          return repository.saveAndFlush(legado);
        });
  }
}
