package com.fabioluisaf.gerenciadorgastos.contas.dto;

import com.fabioluisaf.gerenciadorgastos.contas.model.Permissao;
import jakarta.validation.constraints.NotNull;

public record CompartilharBody(@NotNull Permissao permissao) {}
