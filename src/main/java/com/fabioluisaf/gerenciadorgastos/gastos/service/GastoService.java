package com.fabioluisaf.gerenciadorgastos.gastos.service;

import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.GastoBody;
import com.fabioluisaf.gerenciadorgastos.gastos.exception.PagamentoInvalidoException;
import com.fabioluisaf.gerenciadorgastos.gastos.exception.ParcelaOperacaoInvalidaException;
import com.fabioluisaf.gerenciadorgastos.gastos.model.Gasto;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.TipoMetodoPagamento;
import com.fabioluisaf.gerenciadorgastos.gastos.repository.GastoRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GastoService {

  private final GastoRepository gastoRepository;
  private final MetodoPagamentoService metodoPagamentoService;
  private final FaturaService faturaService;

  @Transactional
  public Gasto criar(GastoBody request) {
    final var entidade = request.toEntity();

    aplicarMetodoPagamentoEFatura(entidade, request);

    return gastoRepository.save(entidade);
  }

  public Gasto buscarPorId(UUID id) {
    return gastoRepository.findById(id).orElseThrow(EntityNotFoundException::new);
  }

  public Gasto buscarAvulsoPorId(UUID id) {
    final var gasto = buscarPorId(id);

    if (gasto.ehParcela()) {
      throw new ParcelaOperacaoInvalidaException();
    }

    return gasto;
  }

  @Transactional
  public Gasto atualizar(UUID id, GastoBody request) {
    final var entidade = buscarAvulsoPorId(id);

    aplicarMetodoPagamentoEFatura(entidade, request);
    entidade.alterar(request.dados());

    return gastoRepository.save(entidade);
  }

  @Transactional
  public void excluir(UUID id) {
    gastoRepository.delete(buscarAvulsoPorId(id));
  }

  private void aplicarMetodoPagamentoEFatura(Gasto gasto, GastoBody request) {
    final var metodo = metodoPagamentoService.buscarEntidadePorId(request.metodoPagamentoId());

    final var ehCredito = metodo.getTipo() == TipoMetodoPagamento.CREDITO;

    if (!ehCredito && request.faturaPeriodo() != null) {
      throw new PagamentoInvalidoException("FATURA_PERMITIDA_APENAS_PARA_CREDITO");
    }

    if (ehCredito && request.mesPlanejado() != null) {
      throw new PagamentoInvalidoException("MES_PLANEJADO_APENAS_FORA_DO_CREDITO");
    }

    gasto.planejarNoMes(request.data() == null ? request.mesPlanejado() : null);

    if (!ehCredito) {
      gasto.pagarCom(metodo, null);

      return;
    }

    final var periodo =
        faturaService.resolverPeriodo(metodo, request.data(), request.faturaPeriodo());
    gasto.pagarCom(metodo, faturaService.obterOuCriar(request.metodoPagamentoId(), periodo));
  }
}
