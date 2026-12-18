package com.fabioluisaf.gerenciadorgastos.gastos.service;

import java.time.LocalDate;
import java.util.List;

public interface PlanejadosPrevistos {

  List<PlanejadoPrevisto> listar(LocalDate inicio, LocalDate fim);
}
