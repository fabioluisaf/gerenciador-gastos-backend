package com.fabioluisaf.gerenciadorgastos.recorrentes.dto;

import com.fabioluisaf.gerenciadorgastos.gastos.dto.response.listagem.MetodoPagamentoResumidoResponse;
import com.fabioluisaf.gerenciadorgastos.recorrentes.model.DiaSemana;
import com.fabioluisaf.gerenciadorgastos.recorrentes.model.Frequencia;
import com.fabioluisaf.gerenciadorgastos.recorrentes.model.GastoRecorrente;
import com.fabioluisaf.gerenciadorgastos.recorrentes.model.SituacaoRecorrente;
import com.fabioluisaf.gerenciadorgastos.shared.serialization.DataSerializer;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import tools.jackson.databind.annotation.JsonSerialize;

public record RecorrenteResponse(
    UUID id,
    String nome,
    BigDecimal valor,
    boolean valorEstimado,
    String categoria,
    UUID metodoPagamentoId,
    MetodoPagamentoResumidoResponse metodoPagamento,
    String descricao,
    Frequencia frequencia,
    int intervalo,
    List<DiaSemana> diasSemana,
    @JsonSerialize(using = DataSerializer.class) LocalDate inicio,
    @JsonSerialize(using = DataSerializer.class) LocalDate fim,
    @JsonSerialize(using = DataSerializer.class) LocalDate proximaData,
    int pendentes,
    AumentoResponse aumento,
    String grupoPlanejamento) {

  public static RecorrenteResponse from(GastoRecorrente entidade, SituacaoRecorrente situacao) {
    return new RecorrenteResponse(
        entidade.getId(),
        entidade.getNome(),
        entidade.getValor(),
        entidade.isValorEstimado(),
        entidade.getCategoria(),
        entidade.getMetodoPagamento().getId(),
        MetodoPagamentoResumidoResponse.from(entidade.getMetodoPagamento()),
        entidade.getDescricao(),
        entidade.getFrequencia(),
        entidade.getIntervalo(),
        entidade.getAgenda().diasSemana(),
        entidade.getInicio(),
        entidade.getFim(),
        situacao.proximaData(),
        situacao.pendentes(),
        aumento(situacao.aumento()),
        entidade.getGrupoPlanejamento());
  }

  private static AumentoResponse aumento(SituacaoRecorrente.Aumento aumento) {
    return aumento == null
        ? null
        : new AumentoResponse(aumento.valorAnterior(), aumento.valorAtual(), aumento.data());
  }
}
