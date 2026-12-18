package com.fabioluisaf.gerenciadorgastos.gastos.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DadosGasto(
    LocalDate data,
    String nome,
    BigDecimal valor,
    String categoria,
    String descricao,
    boolean realizado,
    String grupoPlanejamento) {}
