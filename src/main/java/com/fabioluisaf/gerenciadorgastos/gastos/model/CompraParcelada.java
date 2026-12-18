package com.fabioluisaf.gerenciadorgastos.gastos.model;

import com.fabioluisaf.gerenciadorgastos.contas.model.EntidadeDaConta;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Formula;

@Entity
@Table(name = "compras_parceladas")
@Getter
@NoArgsConstructor
public class CompraParcelada extends EntidadeDaConta {

  @Column(name = "valor_total", nullable = false, precision = 19, scale = 2)
  private BigDecimal valorTotal;

  @Formula("(select count(*) from gastos g where g.compra_parcelada_id = id)")
  private Long quantidadeParcelas;

  @OneToMany(mappedBy = "compraParcelada", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Gasto> parcelas = new ArrayList<>();

  public CompraParcelada(BigDecimal valorTotal) {
    this.valorTotal = valorTotal;
  }

  public void alterarValorTotal(BigDecimal valorTotal) {
    this.valorTotal = valorTotal;
  }
}
