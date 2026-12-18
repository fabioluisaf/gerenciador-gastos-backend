package com.fabioluisaf.gerenciadorgastos.gastos.model;

import com.fabioluisaf.gerenciadorgastos.contas.model.EntidadeDaConta;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;

@Entity
@Table(name = "grupos_planejados")
@Getter
@NoArgsConstructor
public class GrupoPlanejado extends EntidadeDaConta {

  @Column(nullable = false)
  private String nome;

  @ElementCollection
  @CollectionTable(
      name = "itens_grupos_planejados",
      joinColumns = @JoinColumn(name = "grupo_planejado_id"))
  @OrderColumn(name = "posicao")
  @BatchSize(size = 100)
  private List<ItemGrupoPlanejado> itens = new ArrayList<>();

  public void renomear(String nome) {
    this.nome = nome;
  }

  public void substituirItens(List<ItemGrupoPlanejado> novosItens) {
    itens.clear();
    itens.addAll(novosItens);
  }

  public BigDecimal getValorTotal() {
    var total = BigDecimal.ZERO;

    for (final var item : itens) {
      total = total.add(Objects.requireNonNull(item.getValor()));
    }

    return total;
  }
}
