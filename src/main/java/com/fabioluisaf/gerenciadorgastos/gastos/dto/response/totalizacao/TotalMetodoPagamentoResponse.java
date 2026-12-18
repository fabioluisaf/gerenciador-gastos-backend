package com.fabioluisaf.gerenciadorgastos.gastos.dto.response.totalizacao;

import com.fabioluisaf.gerenciadorgastos.gastos.dto.response.comum.InstituicaoFinanceiraResponse;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.MetodoPagamento;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.TipoMetodoPagamento;
import java.math.BigDecimal;
import java.util.UUID;

public record TotalMetodoPagamentoResponse(
    UUID metodoPagamentoId,
    InstituicaoFinanceiraResponse instituicaoFinanceira,
    TipoMetodoPagamento tipo,
    String nome,
    BigDecimal realizado,
    BigDecimal planejado) {

  public TotalMetodoPagamentoResponse(
      UUID metodoPagamentoId,
      UUID instituicaoId,
      String instituicaoNome,
      boolean instituicaoPossuiIcone,
      String instituicaoCor,
      TipoMetodoPagamento tipo,
      String nome,
      BigDecimal realizado,
      BigDecimal planejado) {

    this(
        metodoPagamentoId,
        new InstituicaoFinanceiraResponse(
            instituicaoId, instituicaoNome, instituicaoPossuiIcone, instituicaoCor),
        tipo,
        nome,
        realizado,
        planejado);
  }

  public static TotalMetodoPagamentoResponse soPlanejado(
      MetodoPagamento metodo, BigDecimal planejado) {
    return new TotalMetodoPagamentoResponse(
        metodo.getId(),
        InstituicaoFinanceiraResponse.from(metodo.getInstituicaoFinanceira()),
        metodo.getTipo(),
        metodo.getNome(),
        BigDecimal.ZERO,
        planejado);
  }

  public TotalMetodoPagamentoResponse somarPlanejado(BigDecimal valor) {
    return new TotalMetodoPagamentoResponse(
        metodoPagamentoId, instituicaoFinanceira, tipo, nome, realizado, planejado.add(valor));
  }
}
