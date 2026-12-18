package com.fabioluisaf.gerenciadorgastos.gastos.dto.response.comum;

import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.MetodoPagamento;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.TipoMetodoPagamento;
import java.util.UUID;

public record MetodoPagamentoResponse(
    UUID id,
    TipoMetodoPagamento tipo,
    InstituicaoFinanceiraResponse instituicaoFinanceira,
    String nome,
    Integer diaFechamento,
    Integer diaVencimento) {

  public static MetodoPagamentoResponse from(MetodoPagamento entidade) {
    return new MetodoPagamentoResponse(
        entidade.getId(),
        entidade.getTipo(),
        InstituicaoFinanceiraResponse.from(entidade.getInstituicaoFinanceira()),
        entidade.getNome(),
        entidade.getDiaFechamento(),
        entidade.getDiaVencimento());
  }
}
