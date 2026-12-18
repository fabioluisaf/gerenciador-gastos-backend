package com.fabioluisaf.gerenciadorgastos.contas.dto;

import com.fabioluisaf.gerenciadorgastos.contas.model.Permissao;
import java.util.UUID;

public record ContaResponse(UUID id, String nome, Permissao permissao) {}
