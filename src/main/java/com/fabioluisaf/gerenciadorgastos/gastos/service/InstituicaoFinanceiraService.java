package com.fabioluisaf.gerenciadorgastos.gastos.service;

import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.atualizacao.AtualizarInstituicaoFinanceiraBody;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.criacao.CriarInstituicaoFinanceiraBody;
import com.fabioluisaf.gerenciadorgastos.gastos.exception.IconeInvalidoException;
import com.fabioluisaf.gerenciadorgastos.gastos.exception.InstituicaoFinanceiraEmUsoException;
import com.fabioluisaf.gerenciadorgastos.gastos.exception.InstituicaoFinanceiraExistenteException;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.InstituicaoFinanceira;
import com.fabioluisaf.gerenciadorgastos.gastos.repository.InstituicaoFinanceiraRepository;
import com.fabioluisaf.gerenciadorgastos.gastos.repository.MetodoPagamentoRepository;
import com.fabioluisaf.starter.imagem.TipoImagem;
import jakarta.persistence.EntityNotFoundException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InstituicaoFinanceiraService {

  private final InstituicaoFinanceiraRepository instituicaoFinanceiraRepository;
  private final MetodoPagamentoRepository metodoPagamentoRepository;

  public Page<InstituicaoFinanceira> listar(Pageable pageable) {
    return instituicaoFinanceiraRepository.findAll(pageable);
  }

  public InstituicaoFinanceira buscarPorId(UUID id) {
    return instituicaoFinanceiraRepository.findById(id).orElseThrow(EntityNotFoundException::new);
  }

  @Transactional
  public InstituicaoFinanceira criar(CriarInstituicaoFinanceiraBody request) {
    final var nome = request.nome().strip();
    if (instituicaoFinanceiraRepository.existsByNomeIgnoreCase(nome)) {
      throw new InstituicaoFinanceiraExistenteException();
    }

    final var instituicao = new InstituicaoFinanceira(nome, normalizarCor(request.cor()));
    aplicarIcone(instituicao, request.icone());

    return instituicaoFinanceiraRepository.save(instituicao);
  }

  @Transactional
  public InstituicaoFinanceira atualizar(UUID id, AtualizarInstituicaoFinanceiraBody request) {
    final var instituicao = buscarPorId(id);
    final var nome = request.nome().strip();
    if (instituicaoFinanceiraRepository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
      throw new InstituicaoFinanceiraExistenteException();
    }

    instituicao.alterar(nome, normalizarCor(request.cor()));
    aplicarIcone(instituicao, request.icone());

    return instituicaoFinanceiraRepository.save(instituicao);
  }

  @Transactional
  public void excluir(UUID id) {
    final var instituicao = buscarPorId(id);
    if (metodoPagamentoRepository.existsByInstituicaoFinanceiraId(id)) {
      throw new InstituicaoFinanceiraEmUsoException();
    }

    instituicaoFinanceiraRepository.delete(instituicao);
  }

  private static String normalizarCor(String cor) {
    return cor == null || cor.isBlank() ? null : cor.toUpperCase(Locale.ROOT);
  }

  private void aplicarIcone(InstituicaoFinanceira instituicao, MultipartFile arquivo) {
    if (arquivo == null || arquivo.isEmpty()) {
      return;
    }
    if (arquivo.getSize() > InstituicaoFinanceira.TAMANHO_MAXIMO_ICONE) {
      throw new IconeInvalidoException("ICONE_MUITO_GRANDE");
    }

    final byte[] conteudo;
    try {
      conteudo = arquivo.getBytes();
    } catch (IOException excecao) {
      throw new UncheckedIOException(excecao);
    }

    final var tipo =
        TipoImagem.detectar(conteudo)
            .orElseThrow(() -> new IconeInvalidoException("FORMATO_ICONE_INVALIDO"));

    instituicao.atualizarIcone(conteudo, tipo.getMimeType());
  }
}
