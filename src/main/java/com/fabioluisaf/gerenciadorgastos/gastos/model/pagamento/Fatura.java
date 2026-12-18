package com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento;

import com.fabioluisaf.gerenciadorgastos.contas.model.EntidadeDaConta;
import com.fabioluisaf.gerenciadorgastos.gastos.model.Gasto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "faturas")
@Getter
@NoArgsConstructor
public class Fatura extends EntidadeDaConta {

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "metodo_pagamento_id", nullable = false)
  private MetodoPagamento metodoPagamento;

  @Column(name = "data_fechamento", nullable = false)
  private LocalDate dataFechamento;

  @Column(name = "data_vencimento", nullable = false)
  private LocalDate dataVencimento;

  @Enumerated(EnumType.STRING)
  @Column(name = "tipo_metodo_pagamento", nullable = false)
  private TipoMetodoPagamento tipoMetodoPagamento;

  @OneToMany(mappedBy = "fatura")
  private List<Gasto> gastos = new ArrayList<>();

  public Fatura(
      MetodoPagamento metodoPagamento, LocalDate dataFechamento, LocalDate dataVencimento) {
    this.metodoPagamento = metodoPagamento;
    this.dataFechamento = dataFechamento;
    this.dataVencimento = dataVencimento;
  }

  @PrePersist
  void definirTipoMetodoPagamento() {
    tipoMetodoPagamento = TipoMetodoPagamento.CREDITO;
  }
}
