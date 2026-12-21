package com.fabioluisaf.gerenciadorgastos.gastos.dto.response.detalhe;

import com.fabioluisaf.gerenciadorgastos.gastos.dto.response.comum.InformacoesFaturaResponse;
import com.fabioluisaf.gerenciadorgastos.gastos.dto.response.comum.MetodoPagamentoResponse;
import com.fabioluisaf.gerenciadorgastos.gastos.model.Gasto;
import com.fabioluisaf.gerenciadorgastos.shared.serialization.DataSerializer;
import com.fabioluisaf.gerenciadorgastos.shared.serialization.PeriodoSerializer;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;
import tools.jackson.databind.annotation.JsonSerialize;

public record GastoResponse(
    UUID id,
    @JsonSerialize(using = DataSerializer.class) LocalDate data,
    String nome,
    BigDecimal valor,
    String categoria,
    MetodoPagamentoResponse metodoPagamento,
    @JsonInclude(JsonInclude.Include.NON_NULL) InformacoesFaturaResponse fatura,
    String descricao,
    boolean realizado,
    String grupoPlanejamento,
    @JsonInclude(JsonInclude.Include.NON_NULL) InformacoesParcelaResponse parcela,
    @JsonInclude(JsonInclude.Include.NON_NULL) @JsonSerialize(using = PeriodoSerializer.class)
        YearMonth mesPlanejado) {

  public static GastoResponse from(Gasto entidade) {
    final var compra = entidade.getCompraParcelada();
    final var parcela =
        compra == null
            ? null
            : new InformacoesParcelaResponse(
                entidade.getNumeroParcela(), compra.getQuantidadeParcelas(), compra.getId());

    return new GastoResponse(
        entidade.getId(),
        entidade.getData(),
        entidade.getNome(),
        entidade.getValor(),
        entidade.getCategoria(),
        MetodoPagamentoResponse.from(entidade.getMetodoPagamento()),
        entidade.getFatura() == null ? null : InformacoesFaturaResponse.from(entidade.getFatura()),
        entidade.getDescricao(),
        entidade.isRealizado(),
        entidade.getGrupoPlanejamento(),
        parcela,
        entidade.getMesPlanejado());
  }
}
