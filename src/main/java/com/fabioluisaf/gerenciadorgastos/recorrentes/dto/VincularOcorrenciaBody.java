package com.fabioluisaf.gerenciadorgastos.recorrentes.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record VincularOcorrenciaBody(@NotNull UUID gastoId) {}
