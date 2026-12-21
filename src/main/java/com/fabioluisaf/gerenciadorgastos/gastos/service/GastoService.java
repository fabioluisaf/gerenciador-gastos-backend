package com.fabioluisaf.gerenciadorgastos.gastos.service;

import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.atualizacao.AtualizarGastoBody;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.criacao.CriarGastoBody;
import com.fabioluisaf.gerenciadorgastos.gastos.exception.PagamentoInvalidoException;
import com.fabioluisaf.gerenciadorgastos.gastos.exception.ParcelaOperacaoInvalidaException;
import com.fabioluisaf.gerenciadorgastos.gastos.model.DadosGasto;
import com.fabioluisaf.gerenciadorgastos.gastos.model.Gasto;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.TipoMetodoPagamento;
import com.fabioluisaf.gerenciadorgastos.gastos.repository.GastoRepository;
import com.fabioluisaf.gerenciadorgastos.shared.texto.Textos;
import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDate;
import java.time.YearMonth;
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
  public Gasto criar(CriarGastoBody request) {
    final var entidade = request.toEntity();

    aplicarMetodoPagamentoEFatura(
        entidade,
        request.metodoPagamentoId(),
        request.data(),
        request.faturaPeriodo(),
        request.mesPlanejado());

    return gastoRepository.save(entidade);
  }

  public Gasto buscarPorId(UUID id) {
    return gastoRepository.findById(id).orElseThrow(EntityNotFoundException::new);
  }

  @Transactional
  public Gasto atualizar(UUID id, AtualizarGastoBody request) {
    final var entidade = buscarPorId(id);

    validarGastoAvulso(entidade);

    aplicarMetodoPagamentoEFatura(
        entidade,
        request.metodoPagamentoId(),
        request.data(),
        request.faturaPeriodo(),
        request.mesPlanejado());
    entidade.alterar(
        new DadosGasto(
            request.data(),
            request.nome(),
            request.valor(),
            request.categoria(),
            request.descricao(),
            request.realizado(),
            Textos.semVazio(request.grupoPlanejamento())));

    return gastoRepository.save(entidade);
  }

  @Transactional
  public void excluir(UUID id) {
    final var gasto = buscarPorId(id);
    validarGastoAvulso(gasto);
    gastoRepository.delete(gasto);
  }

  private void validarGastoAvulso(Gasto gasto) {
    if (gasto.getCompraParcelada() != null) {
      throw new ParcelaOperacaoInvalidaException();
    }
  }

  private void aplicarMetodoPagamentoEFatura(
      Gasto gasto,
      UUID metodoPagamentoId,
      LocalDate data,
      YearMonth faturaPeriodo,
      YearMonth mesPlanejado) {

    final var metodo = metodoPagamentoService.buscarEntidadePorId(metodoPagamentoId);

    final var ehCredito = metodo.getTipo() == TipoMetodoPagamento.CREDITO;

    if (!ehCredito && faturaPeriodo != null) {
      throw new PagamentoInvalidoException("FATURA_PERMITIDA_APENAS_PARA_CREDITO");
    }

    if (ehCredito && mesPlanejado != null) {
      throw new PagamentoInvalidoException("MES_PLANEJADO_APENAS_FORA_DO_CREDITO");
    }

    gasto.planejarNoMes(data == null ? mesPlanejado : null);

    if (!ehCredito) {
      gasto.pagarCom(metodo, null);

      return;
    }

    final var periodo = faturaService.resolverPeriodo(metodo, data, faturaPeriodo);
    gasto.pagarCom(metodo, faturaService.obterOuCriar(metodoPagamentoId, periodo));
  }
}
