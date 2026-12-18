package com.fabioluisaf.gerenciadorgastos.recorrentes.dto;

import com.fabioluisaf.gerenciadorgastos.recorrentes.model.Frequencia;
import com.fabioluisaf.gerenciadorgastos.shared.serialization.DataSerializer;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import tools.jackson.databind.annotation.JsonSerialize;

public record PrevisaoMensalResponse(
    String periodo,
    BigDecimal realizado,
    BigDecimal parcelas,
    BigDecimal planejado,
    BigDecimal recorrente,
    BigDecimal total,
    boolean estimado,
    List<ItemRecorrente> recorrentes,
    List<ItemPlanejado> planejados) {

  public record ItemPlanejado(
      String nome,
      String descricao,
      @JsonSerialize(using = DataSerializer.class) LocalDate data,
      BigDecimal valor) {}

  public record ItemRecorrente(
      String nome,
      String descricao,
      @JsonSerialize(using = DataSerializer.class) LocalDate data,
      BigDecimal valor,
      boolean valorEstimado,
      Frequencia frequencia) {}
}
