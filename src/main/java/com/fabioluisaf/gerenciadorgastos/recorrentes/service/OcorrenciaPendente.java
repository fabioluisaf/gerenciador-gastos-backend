package com.fabioluisaf.gerenciadorgastos.recorrentes.service;

import com.fabioluisaf.gerenciadorgastos.recorrentes.model.GastoRecorrente;
import java.time.LocalDate;

public record OcorrenciaPendente(GastoRecorrente recorrente, LocalDate data) {}
