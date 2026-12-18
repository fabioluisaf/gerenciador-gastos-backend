package com.fabioluisaf.gerenciadorgastos.gastos.repository;

import com.fabioluisaf.gerenciadorgastos.gastos.dto.response.listagem.PeriodoComGastosResponse;
import java.util.List;

public interface PeriodosGastosRepository {

  List<PeriodoComGastosResponse> listarPeriodosRealizados(FiltroGastos filtro);

  List<PeriodoComGastosResponse> listarPeriodosPlanejados(FiltroGastos filtro);
}
