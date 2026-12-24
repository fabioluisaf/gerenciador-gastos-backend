package com.fabioluisaf.gerenciadorgastos.gastos.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

public interface CompraParceladaBody {

  LocalDate data();

  String nome();

  BigDecimal valorTotal();

  Integer quantidadeParcelas();

  String categoria();

  UUID metodoPagamentoId();

  YearMonth faturaPeriodo();

  String descricao();

  List<BigDecimal> valoresParcelas();

  boolean estaRealizada();
}
