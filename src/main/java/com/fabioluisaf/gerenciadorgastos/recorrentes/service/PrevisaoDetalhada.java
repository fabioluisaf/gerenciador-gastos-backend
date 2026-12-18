package com.fabioluisaf.gerenciadorgastos.recorrentes.service;

import com.fabioluisaf.gerenciadorgastos.gastos.model.Gasto;
import java.util.List;

public record PrevisaoDetalhada(List<Gasto> gastos, List<OcorrenciaPendente> recorrentes) {}
