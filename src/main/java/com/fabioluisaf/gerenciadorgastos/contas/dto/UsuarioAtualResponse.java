package com.fabioluisaf.gerenciadorgastos.contas.dto;

import java.util.List;
import java.util.UUID;

public record UsuarioAtualResponse(UUID id, String nome, List<ContaResponse> contas) {}
