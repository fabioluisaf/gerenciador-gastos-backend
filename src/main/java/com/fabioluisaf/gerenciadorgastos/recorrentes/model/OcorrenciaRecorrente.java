package com.fabioluisaf.gerenciadorgastos.recorrentes.model;

import com.fabioluisaf.gerenciadorgastos.contas.model.EntidadeDaConta;
import com.fabioluisaf.gerenciadorgastos.gastos.model.Gasto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(
    name = "ocorrencias_recorrentes",
    uniqueConstraints = @UniqueConstraint(columnNames = {"gasto_recorrente_id", "data"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OcorrenciaRecorrente extends EntidadeDaConta {

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "gasto_recorrente_id", nullable = false)
  @OnDelete(action = OnDeleteAction.CASCADE)
  private GastoRecorrente recorrente;

  @Column(nullable = false)
  private LocalDate data;

  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "gasto_id", unique = true)
  @OnDelete(action = OnDeleteAction.SET_NULL)
  private Gasto gasto;

  @Column(nullable = false)
  private boolean pulada;

  public OcorrenciaRecorrente(GastoRecorrente recorrente, LocalDate data) {
    this.recorrente = recorrente;
    this.data = data;
  }

  public void lancar(Gasto gasto) {
    this.gasto = gasto;
    gasto.marcarRecorrente();
  }

  public void pular() {
    this.pulada = true;
  }

  public boolean isResolvida() {
    return pulada || gasto != null;
  }
}
