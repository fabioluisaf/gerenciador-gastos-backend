package com.fabioluisaf.gerenciadorgastos.gastos.dto.response.listagem;

import com.fabioluisaf.gerenciadorgastos.gastos.model.Gasto;
import com.fabioluisaf.gerenciadorgastos.shared.serialization.DataSerializer;
import com.fabioluisaf.gerenciadorgastos.shared.serialization.PeriodoSerializer;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;
import tools.jackson.databind.annotation.JsonSerialize;

public record GastoResumidoResponse(
    UUID id,
    @JsonSerialize(using = DataSerializer.class) LocalDate data,
    String nome,
    BigDecimal valor,
    String categoria,
    MetodoPagamentoResumidoResponse metodoPagamento,
    String descricao,
    boolean realizado,
    boolean lancadoAutomaticamente,
    boolean recorrente,
    String grupoPlanejamento,
    @JsonInclude(JsonInclude.Include.NON_NULL) ParcelaResumidaResponse parcela,
    @JsonInclude(JsonInclude.Include.NON_NULL) @JsonSerialize(using = DataSerializer.class)
        LocalDate dataVencimentoFatura,
    @JsonInclude(JsonInclude.Include.NON_NULL) @JsonSerialize(using = PeriodoSerializer.class)
        YearMonth mesPlanejado) {

  public static GastoResumidoResponse from(Gasto entidade) {
    final var compra = entidade.getCompraParcelada();
    final var parcela =
        compra == null
            ? null
            : new ParcelaResumidaResponse(
                entidade.getNumeroParcela(),
                compra.getQuantidadeParcelas(),
                compra.getId(),
                compra.getValorTotal());

    return new GastoResumidoResponse(
        entidade.getId(),
        entidade.getData(),
        entidade.getNome(),
        entidade.getValor(),
        entidade.getCategoria(),
        MetodoPagamentoResumidoResponse.from(entidade.getMetodoPagamento()),
        entidade.getDescricao(),
        entidade.isRealizado(),
        entidade.isLancadoAutomaticamente(),
        entidade.isRecorrente(),
        entidade.getGrupoPlanejamento(),
        parcela,
        entidade.getFatura() == null ? null : entidade.getFatura().getDataVencimento(),
        entidade.getMesPlanejado());
  }
}
