package com.fabioluisaf.gerenciadorgastos.gastos.model;

import com.fabioluisaf.gerenciadorgastos.contas.model.EntidadeDaConta;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.Fatura;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.MetodoPagamento;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.TipoMetodoPagamento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Formula;

@Entity
@Table(name = "gastos")
@Getter
@NoArgsConstructor
public class Gasto extends EntidadeDaConta {

  @Column private LocalDate data;

  @Column(nullable = false)
  private String nome;

  @Column(nullable = false, precision = 19, scale = 2)
  private BigDecimal valor;

  @Column(nullable = false)
  private String categoria;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "metodo_pagamento_id", nullable = false)
  private MetodoPagamento metodoPagamento;

  @Column(name = "tipo_metodo_pagamento", nullable = false)
  @Enumerated(EnumType.STRING)
  private TipoMetodoPagamento tipoMetodoPagamento;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "fatura_id")
  private Fatura fatura;

  @Column(columnDefinition = "text")
  private String descricao;

  @Column(nullable = false)
  private boolean realizado;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "compra_parcelada_id")
  private CompraParcelada compraParcelada;

  @Column(name = "numero_parcela")
  private Integer numeroParcela;

  @Column(name = "lancado_automaticamente", nullable = false)
  private boolean lancadoAutomaticamente;

  @Column(name = "grupo_planejamento")
  private String grupoPlanejamento;

  @Column(name = "mes_planejado")
  private LocalDate mesPlanejado;

  @Formula("exists (select o.id from ocorrencias_recorrentes o where o.gasto_id = id)")
  private boolean recorrente;

  public Gasto(DadosGasto dados) {
    alterar(dados);
  }

  public static Gasto parcela(CompraParcelada compra, int numero) {
    final var parcela = new Gasto();

    parcela.realizado = true;
    parcela.tornarParcela(compra, numero);

    return parcela;
  }

  public void tornarParcela(CompraParcelada compra, int numero) {
    compraParcelada = compra;
    numeroParcela = numero;
    grupoPlanejamento = null;
    mesPlanejado = null;
  }

  public boolean ehParcela() {
    return compraParcelada != null;
  }

  public void alterar(DadosGasto dados) {
    data = dados.data();
    nome = dados.nome();
    valor = dados.valor();
    categoria = dados.categoria();
    descricao = dados.descricao();
    realizado = dados.realizado();
    grupoPlanejamento = dados.grupoPlanejamento();
  }

  public void aplicarDadosDaCompra(
      LocalDate data,
      String nome,
      String categoria,
      MetodoPagamento metodo,
      Fatura fatura,
      String descricao) {

    this.data = data;
    this.nome = nome;
    this.categoria = categoria;
    this.descricao = descricao;
    pagarCom(metodo, fatura);
  }

  public void pagarCom(MetodoPagamento metodo, Fatura fatura) {
    metodoPagamento = metodo;
    this.fatura = fatura;
  }

  public void planejarNoMes(YearMonth mes) {
    mesPlanejado = mes == null ? null : mes.atDay(1);
  }

  public YearMonth getMesPlanejado() {
    return mesPlanejado == null ? null : YearMonth.from(mesPlanejado);
  }

  public void alterarValor(BigDecimal valor) {
    this.valor = valor;
  }

  public void marcarRecorrente() {
    recorrente = true;
  }

  public void marcarRealizado(boolean realizado) {
    this.realizado = realizado;
  }

  @PrePersist
  @PreUpdate
  void definirTipoMetodoPagamento() {
    tipoMetodoPagamento = metodoPagamento.getTipo();
  }
}
