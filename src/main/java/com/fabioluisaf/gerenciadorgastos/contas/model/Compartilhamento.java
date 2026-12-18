package com.fabioluisaf.gerenciadorgastos.contas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "compartilhamentos")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Compartilhamento {

  @EmbeddedId private Chave chave;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @MapsId("donoId")
  @JoinColumn(name = "dono_id")
  private Usuario dono;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @MapsId("convidadoId")
  @JoinColumn(name = "convidado_id")
  private Usuario convidado;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private Permissao permissao;

  @Column(name = "criado_em", nullable = false, updatable = false)
  private Instant criadoEm;

  public Compartilhamento(Usuario dono, Usuario convidado, Permissao permissao, Instant criadoEm) {
    this.chave = new Chave(dono.getId(), convidado.getId());
    this.dono = dono;
    this.convidado = convidado;
    this.criadoEm = criadoEm;
    alterarPermissao(permissao);
  }

  public void alterarPermissao(Permissao permissao) {
    if (permissao == null || permissao == Permissao.DONO) {
      throw new IllegalArgumentException("Permissão de compartilhamento inválida");
    }
    this.permissao = permissao;
  }

  @Override
  public boolean equals(Object objeto) {
    if (this == objeto) {
      return true;
    }
    if (!(objeto instanceof Compartilhamento outro)) {
      return false;
    }

    return chave != null && chave.equals(outro.chave);
  }

  @Override
  public int hashCode() {
    return Compartilhamento.class.hashCode();
  }

  @Embeddable
  @Getter
  @EqualsAndHashCode
  @NoArgsConstructor(access = AccessLevel.PROTECTED)
  @AllArgsConstructor
  public static class Chave implements Serializable {

    @Column(name = "dono_id")
    private UUID donoId;

    @Column(name = "convidado_id")
    private UUID convidadoId;
  }
}
