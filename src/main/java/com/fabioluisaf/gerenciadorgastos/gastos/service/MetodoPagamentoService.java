package com.fabioluisaf.gerenciadorgastos.gastos.service;

import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.atualizacao.AtualizarMetodoPagamentoBody;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.criacao.CriarMetodoPagamentoBody;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.response.totalizacao.UsoMetodoPagamentoResponse;
import com.fabioluisaf.gerenciadorgastos.gastos.exception.MetodoPagamentoEmUsoException;
import com.fabioluisaf.gerenciadorgastos.gastos.exception.PagamentoInvalidoException;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.MetodoPagamento;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.metodos.Credito;
import com.fabioluisaf.gerenciadorgastos.gastos.repository.FaturaRepository;
import com.fabioluisaf.gerenciadorgastos.gastos.repository.GastoRepository;
import com.fabioluisaf.gerenciadorgastos.gastos.repository.MetodoPagamentoRepository;
import com.fabioluisaf.gerenciadorgastos.recorrentes.repository.GastoRecorrenteRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MetodoPagamentoService {

  private final MetodoPagamentoRepository metodoPagamentoRepository;
  private final GastoRepository gastoRepository;
  private final FaturaRepository faturaRepository;
  private final GastoRecorrenteRepository recorrenteRepository;
  private final InstituicaoFinanceiraService instituicaoFinanceiraService;

  public Page<MetodoPagamento> listar(Pageable pageable) {
    return metodoPagamentoRepository.findAll(pageable);
  }

  public List<UsoMetodoPagamentoResponse> contarUso() {
    return gastoRepository.contarGastosPorMetodoPagamento();
  }

  @Transactional
  public MetodoPagamento criar(CriarMetodoPagamentoBody request) {
    final var metodo =
        MetodoPagamento.criar(request.tipo(), request.diaFechamento(), request.diaVencimento());
    aplicarDados(metodo, request.instituicaoFinanceiraId(), request.nome());

    return metodoPagamentoRepository.save(metodo);
  }

  @Transactional
  public MetodoPagamento atualizar(UUID id, AtualizarMetodoPagamentoBody request) {
    final var metodo = buscarEntidadePorId(id);

    metodo.atualizarDiaFechamento(request.diaFechamento());
    metodo.atualizarDiaVencimento(request.diaVencimento());
    aplicarDados(metodo, request.instituicaoFinanceiraId(), request.nome());

    return metodoPagamentoRepository.save(metodo);
  }

  @Transactional
  public void excluir(UUID id) {
    final var metodo = buscarEntidadePorId(id);
    if (gastoRepository.existsByMetodoPagamentoId(id)
        || faturaRepository.existsByMetodoPagamentoId(id)
        || recorrenteRepository.existsByMetodoPagamentoId(id)) {
      throw new MetodoPagamentoEmUsoException();
    }

    metodoPagamentoRepository.delete(metodo);
  }

  private void aplicarDados(MetodoPagamento metodo, UUID instituicaoFinanceiraId, String nome) {

    metodo.setInstituicaoFinanceira(
        instituicaoFinanceiraService.buscarPorId(instituicaoFinanceiraId));
    metodo.setNome(nome);
  }

  public MetodoPagamento buscarEntidadePorId(UUID id) {
    return metodoPagamentoRepository.findById(id).orElseThrow(EntityNotFoundException::new);
  }

  @Transactional
  public void bloquearParaCriacaoFatura(UUID id) {
    metodoPagamentoRepository.findByIdForUpdate(id).orElseThrow(EntityNotFoundException::new);
  }

  public Credito buscarCreditoPorId(UUID id, String codigoErro) {
    final var metodo = buscarEntidadePorId(id);

    if (!(Hibernate.unproxy(metodo) instanceof Credito credito)) {
      throw new PagamentoInvalidoException(codigoErro);
    }

    return credito;
  }
}
