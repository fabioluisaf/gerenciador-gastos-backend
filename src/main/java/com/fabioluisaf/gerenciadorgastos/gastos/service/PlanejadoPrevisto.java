package com.fabioluisaf.gerenciadorgastos.gastos.service;

import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.MetodoPagamento;
import java.math.BigDecimal;

public record PlanejadoPrevisto(
    MetodoPagamento metodoPagamento, String categoria, String nome, BigDecimal valor) {}
