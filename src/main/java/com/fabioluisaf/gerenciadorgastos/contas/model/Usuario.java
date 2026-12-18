package com.fabioluisaf.gerenciadorgastos.contas.model;

import com.fabioluisaf.starter.persistencia.EntidadeBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "usuarios")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Usuario extends EntidadeBase {

  public static final String PROVEDOR_LEGADO = "legado";

  @Column(nullable = false, length = 50)
  private String provedor;

  @Column(nullable = false)
  private String sujeito;

  @Column(nullable = false)
  @Setter
  private String nome;

  @Column(name = "criado_em", nullable = false, updatable = false)
  private Instant criadoEm;

  public Usuario(String provedor, String sujeito, String nome, Instant criadoEm) {
    this.provedor = provedor;
    this.sujeito = sujeito;
    this.nome = nome;
    this.criadoEm = criadoEm;
  }

  public void vincular(String provedor, String sujeito) {
    this.provedor = provedor;
    this.sujeito = sujeito;
  }
}
