package com.fabioluisaf.gerenciadorgastos.gastos.service;

import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.CompraParceladaBody;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.Fatura;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.MetodoPagamento;
import java.util.List;

public record Parcelamento(
    CompraParceladaBody dados, MetodoPagamento metodo, List<Fatura> faturas) {}
