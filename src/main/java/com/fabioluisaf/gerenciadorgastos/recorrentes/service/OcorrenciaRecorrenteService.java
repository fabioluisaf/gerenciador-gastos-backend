package com.fabioluisaf.gerenciadorgastos.recorrentes.service;

import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.criacao.CriarGastoBody;
import com.fabioluisaf.gerenciadorgastos.gastos.model.Gasto;
import com.fabioluisaf.gerenciadorgastos.gastos.service.GastoService;
import com.fabioluisaf.gerenciadorgastos.recorrentes.dto.LancarOcorrenciaBody;
import com.fabioluisaf.gerenciadorgastos.recorrentes.exception.OcorrenciaResolvidaException;
import com.fabioluisaf.gerenciadorgastos.recorrentes.exception.RecorrenteInvalidoException;
import com.fabioluisaf.gerenciadorgastos.recorrentes.model.GastoRecorrente;
import com.fabioluisaf.gerenciadorgastos.recorrentes.model.OcorrenciaRecorrente;
import com.fabioluisaf.gerenciadorgastos.recorrentes.repository.GastoRecorrenteRepository;
import com.fabioluisaf.gerenciadorgastos.recorrentes.repository.OcorrenciaRecorrenteRepository;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class OcorrenciaRecorrenteService {

  private final GastoRecorrenteRepository recorrenteRepository;
  private final OcorrenciaRecorrenteRepository ocorrenciaRepository;
  private final GastoService gastoService;

  public Gasto lancar(UUID recorrenteId, LocalDate data, LancarOcorrenciaBody request) {
    final var ocorrencia = bloquearPendente(recorrenteId, data);
    final var gasto = criarGasto(ocorrencia.getRecorrente(), request.valor(), request.data());
    ocorrencia.lancar(gasto);
    ocorrenciaRepository.save(ocorrencia);

    return gasto;
  }

  public void pular(UUID recorrenteId, LocalDate data) {
    final var ocorrencia = bloquearPendente(recorrenteId, data);
    ocorrencia.pular();
    ocorrenciaRepository.save(ocorrencia);
  }

  public void desfazerPulo(UUID recorrenteId, LocalDate data) {
    final var recorrente = bloquear(recorrenteId);
    final var ocorrencia =
        ocorrenciaRepository
            .findByRecorrenteIdAndData(recorrenteId, data)
            .orElseThrow(EntityNotFoundException::new);
    if (!ocorrencia.isPulada()) {
      throw new OcorrenciaResolvidaException("OCORRENCIA_JA_LANCADA");
    }
    if (!recorrente.aconteceEm(data)) {
      throw new RecorrenteInvalidoException("DATA_FORA_DA_RECORRENCIA");
    }

    ocorrenciaRepository.delete(ocorrencia);
  }

  public void vincular(UUID recorrenteId, LocalDate data, UUID gastoId) {
    final var recorrente = bloquear(recorrenteId);
    final var gasto = gastoService.buscarPorId(gastoId);

    if (!gasto.isRealizado() || gasto.getCompraParcelada() != null) {
      throw new RecorrenteInvalidoException("GASTO_NAO_PODE_SER_VINCULADO");
    }
    if (ocorrenciaRepository.existsByGastoId(gastoId)) {
      throw new OcorrenciaResolvidaException("GASTO_JA_VINCULADO");
    }

    final var ocorrencia = buscarNaoResolvida(recorrente, data);
    ocorrencia.lancar(gasto);
    ocorrenciaRepository.save(ocorrencia);
  }

  private Gasto criarGasto(GastoRecorrente recorrente, BigDecimal valor, LocalDate data) {
    return gastoService.criar(
        new CriarGastoBody(
            data,
            recorrente.getNome(),
            valor,
            recorrente.getCategoria(),
            recorrente.getMetodoPagamento().getId(),
            null,
            recorrente.getDescricao(),
            true,
            recorrente.getGrupoPlanejamento(),
            null));
  }

  private OcorrenciaRecorrente bloquearPendente(UUID recorrenteId, LocalDate data) {
    final var recorrente = bloquear(recorrenteId);
    if (!recorrente.aconteceEm(data)) {
      throw new RecorrenteInvalidoException("DATA_FORA_DA_RECORRENCIA");
    }

    return buscarNaoResolvida(recorrente, data);
  }

  private OcorrenciaRecorrente buscarNaoResolvida(GastoRecorrente recorrente, LocalDate data) {
    final var ocorrencia =
        ocorrenciaRepository
            .findByRecorrenteIdAndData(recorrente.getId(), data)
            .orElseGet(() -> new OcorrenciaRecorrente(recorrente, data));
    if (ocorrencia.isResolvida()) {
      throw new OcorrenciaResolvidaException("OCORRENCIA_JA_RESOLVIDA");
    }

    return ocorrencia;
  }

  private GastoRecorrente bloquear(UUID id) {
    return recorrenteRepository.buscarBloqueando(id).orElseThrow(EntityNotFoundException::new);
  }
}
