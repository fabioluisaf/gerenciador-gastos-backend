package com.fabioluisaf.gerenciadorgastos.recorrentes.service;

import java.time.LocalDate;

import com.fabioluisaf.gerenciadorgastos.recorrentes.model.GastoRecorrente;

public record OcorrenciaPendente(GastoRecorrente recorrente, LocalDate data) {
}
