package com.fabioluisaf.gerenciadorgastos.gastos.dto.request.criacao;

import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.CompraParceladaBody;
import com.fabioluisaf.gerenciadorgastos.gastos.model.CompraParcelada;
import com.fabioluisaf.gerenciadorgastos.shared.serialization.DataDeserializer;
import com.fabioluisaf.gerenciadorgastos.shared.serialization.PeriodoDeserializer;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import tools.jackson.databind.annotation.JsonDeserialize;

public record CriarCompraParceladaBody(
    @NotNull @JsonDeserialize(using = DataDeserializer.class) LocalDate data,
    @NotBlank @Size(max = 255) String nome,
    @NotNull @PositiveOrZero @Digits(integer = 17, fraction = 2) BigDecimal valorTotal,
    @NotNull @Positive @Max(1000) Integer quantidadeParcelas,
    @NotBlank String categoria,
    @NotNull UUID metodoPagamentoId,
    @JsonDeserialize(using = PeriodoDeserializer.class) YearMonth faturaPeriodo,
    @Size(max = 255) String descricao,
    List<@NotNull @PositiveOrZero @Digits(integer = 17, fraction = 2) BigDecimal> valoresParcelas,
    Boolean realizado,
    UUID gastoId)
    implements CompraParceladaBody {
  public CriarCompraParceladaBody(
      LocalDate data,
      String nome,
      BigDecimal valorTotal,
      Integer quantidadeParcelas,
      String categoria,
      UUID metodoPagamentoId,
      YearMonth faturaPeriodo,
      String descricao,
      List<BigDecimal> valoresParcelas) {
    this(
        data,
        nome,
        valorTotal,
        quantidadeParcelas,
        categoria,
        metodoPagamentoId,
        faturaPeriodo,
        descricao,
        valoresParcelas,
        null,
        null);
  }

  @Override
  public boolean estaRealizada() {
    return realizado == null || realizado;
  }

  public CompraParcelada toEntity() {
    return new CompraParcelada(valorTotal);
  }
}
