package com.fabioluisaf.gerenciadorgastos.gastos.dto.response.detalhe;

import com.fabioluisaf.gerenciadorgastos.gastos.model.ItemGrupoPlanejado;
import java.math.BigDecimal;

public record ItemGrupoPlanejadoResponse(
    String nome, BigDecimal valor, String categoria, String descricao) {
  public static ItemGrupoPlanejadoResponse from(ItemGrupoPlanejado item) {
    return new ItemGrupoPlanejadoResponse(
        item.getNome(), item.getValor(), item.getCategoria(), item.getDescricao());
  }
}
