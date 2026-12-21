package com.fabioluisaf.gerenciadorgastos.gastos.dto.request.criacao;

import com.fabioluisaf.gerenciadorgastos.gastos.model.DadosGasto;
import com.fabioluisaf.gerenciadorgastos.gastos.model.Gasto;
import com.fabioluisaf.gerenciadorgastos.shared.serialization.DataDeserializer;
import com.fabioluisaf.gerenciadorgastos.shared.serialization.PeriodoDeserializer;
import com.fabioluisaf.gerenciadorgastos.shared.texto.Textos;
import com.fabioluisaf.gerenciadorgastos.shared.validation.DataObrigatoriaSeRealizado;
import com.fabioluisaf.gerenciadorgastos.shared.validation.RequestGastoComDataERealizacao;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;
import tools.jackson.databind.annotation.JsonDeserialize;

@DataObrigatoriaSeRealizado
public record CriarGastoBody(
    @JsonDeserialize(using = DataDeserializer.class) LocalDate data,
    @NotBlank @Size(max = 255) String nome,
    @NotNull @Digits(integer = 17, fraction = 2) BigDecimal valor,
    @NotBlank String categoria,
    @NotNull UUID metodoPagamentoId,
    @JsonDeserialize(using = PeriodoDeserializer.class) YearMonth faturaPeriodo,
    @Size(max = 255) String descricao,
    @NotNull Boolean realizado,
    @Size(max = 255) String grupoPlanejamento,
    @JsonDeserialize(using = PeriodoDeserializer.class) YearMonth mesPlanejado)
    implements RequestGastoComDataERealizacao {
  @AssertTrue(message = "DATA_OU_FATURA_OBRIGATORIA")
  public boolean isDataOuFaturaInformada() {
    return data != null || faturaPeriodo != null || mesPlanejado != null;
  }

  public Gasto toEntity() {
    return new Gasto(
        new DadosGasto(
            data,
            nome,
            valor,
            categoria,
            descricao,
            realizado,
            Textos.semVazio(grupoPlanejamento)));
  }
}
