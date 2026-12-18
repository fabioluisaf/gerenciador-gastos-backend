package com.fabioluisaf.gerenciadorgastos.contas.model;

import java.util.UUID;

import org.hibernate.annotations.TenantId;

import com.fabioluisaf.starter.persistencia.EntidadeBase;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;

@Getter
@MappedSuperclass
@SuppressWarnings("java:S2160")
public abstract class EntidadeDaConta extends EntidadeBase {

	@TenantId
	@Column(name = "dono_id", nullable = false, updatable = false)
	private UUID donoId;
}
