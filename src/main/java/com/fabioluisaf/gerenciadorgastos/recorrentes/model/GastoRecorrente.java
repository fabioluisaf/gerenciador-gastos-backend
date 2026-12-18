package com.fabioluisaf.gerenciadorgastos.recorrentes.model;

import com.fabioluisaf.gerenciadorgastos.contas.model.EntidadeDaConta;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.MetodoPagamento;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "gastos_recorrentes")
@Getter
@NoArgsConstructor
public class GastoRecorrente extends EntidadeDaConta {

  @Column(nullable = false)
  private String nome;

  @Column(nullable = false, precision = 19, scale = 2)
  private BigDecimal valor;

  @Column(name = "valor_estimado", nullable = false)
  private boolean valorEstimado;

  @Column(nullable = false)
  private String categoria;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "metodo_pagamento_id", nullable = false)
  private MetodoPagamento metodoPagamento;

  @Column(columnDefinition = "text")
  private String descricao;

  @Column(name = "grupo_planejamento")
  private String grupoPlanejamento;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private Frequencia frequencia;

  @Column(nullable = false)
  private int intervalo;

  @Convert(converter = DiasSemanaConverter.class)
  @Column(name = "dias_semana", length = 60)
  @Getter(AccessLevel.NONE)
  private List<DiaSemana> diasSemana = List.of();

  @Column(nullable = false)
  private LocalDate inicio;

  @Column private LocalDate fim;

  @Column(name = "acompanhar_desde", nullable = false)
  private LocalDate acompanharDesde;

  public Agenda getAgenda() {
    return new Agenda(frequencia, intervalo, diasSemana, inicio);
  }

  public void alterar(DadosRecorrente dados) {
    nome = dados.nome();
    valor = dados.valor();
    valorEstimado = dados.valorEstimado();
    categoria = dados.categoria();
    descricao = dados.descricao();
    grupoPlanejamento = dados.grupoPlanejamento();
    fim = dados.fim();
    metodoPagamento = dados.metodoPagamento();
  }

  public void definirAgenda(Agenda agenda, LocalDate acompanharDesde) {
    this.frequencia = agenda.frequencia();
    this.intervalo = agenda.intervalo();
    this.diasSemana = agenda.diasSemana();
    this.inicio = agenda.inicio();
    this.acompanharDesde = acompanharDesde;
  }

  public boolean aconteceEm(LocalDate data) {
    return !datasEntre(data, data).isEmpty();
  }

  public List<LocalDate> datasEntre(LocalDate de, LocalDate ate) {
    final var agenda = getAgenda();
    final var primeira = maisRecente(de, acompanharDesde);
    final var ultima = fim != null && fim.isBefore(ate) ? fim : ate;
    final var datas = new ArrayList<LocalDate>();

    for (var numero = agenda.numeroAntesDe(primeira);
        !agenda.data(numero).isAfter(ultima);
        numero++) {
      final var data = agenda.data(numero);
      if (!data.isBefore(primeira)) {
        datas.add(data);
      }
    }

    return datas;
  }

  public Optional<LocalDate> proximaData(LocalDate hoje, Set<LocalDate> resolvidas) {
    final var agenda = getAgenda();
    final var primeira = maisRecente(hoje, acompanharDesde);

    for (var numero = agenda.numeroAntesDe(primeira);
        fim == null || !agenda.data(numero).isAfter(fim);
        numero++) {
      final var data = agenda.data(numero);
      if (!data.isBefore(primeira) && !resolvidas.contains(data)) {
        return Optional.of(data);
      }
    }

    return Optional.empty();
  }

  private static LocalDate maisRecente(LocalDate uma, LocalDate outra) {
    return uma.isAfter(outra) ? uma : outra;
  }
}
