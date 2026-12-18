package com.fabioluisaf.gerenciadorgastos.recorrentes.service;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toMap;

import com.fabioluisaf.gerenciadorgastos.gastos.service.GrupoPlanejadoService;
import com.fabioluisaf.gerenciadorgastos.gastos.service.MetodoPagamentoService;
import com.fabioluisaf.gerenciadorgastos.recorrentes.dto.CriarRecorrentesBody;
import com.fabioluisaf.gerenciadorgastos.recorrentes.dto.RecorrenteResponse;
import com.fabioluisaf.gerenciadorgastos.recorrentes.dto.SalvarRecorrenteBody;
import com.fabioluisaf.gerenciadorgastos.recorrentes.exception.RecorrenteInvalidoException;
import com.fabioluisaf.gerenciadorgastos.recorrentes.model.DadosRecorrente;
import com.fabioluisaf.gerenciadorgastos.recorrentes.model.GastoRecorrente;
import com.fabioluisaf.gerenciadorgastos.recorrentes.model.OcorrenciaRecorrente;
import com.fabioluisaf.gerenciadorgastos.recorrentes.model.SituacaoRecorrente;
import com.fabioluisaf.gerenciadorgastos.recorrentes.repository.GastoRecorrenteRepository;
import com.fabioluisaf.gerenciadorgastos.recorrentes.repository.OcorrenciaRecorrenteRepository;
import com.fabioluisaf.gerenciadorgastos.shared.texto.Textos;
import jakarta.persistence.EntityNotFoundException;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecorrenteService {

  private static final int ANOS_MAXIMOS_CONSULTA = 10;

  private final GastoRecorrenteRepository recorrenteRepository;
  private final OcorrenciaRecorrenteRepository ocorrenciaRepository;
  private final MetodoPagamentoService metodoPagamentoService;
  private final GrupoPlanejadoService grupoPlanejadoService;
  private final FaturasDosRecorrentes faturasDosRecorrentes;
  private final Clock relogio;

  public List<RecorrenteResponse> listar() {
    final var hoje = LocalDate.now(relogio);
    final var ocorrencias =
        ocorrenciaRepository.listarTodas().stream()
            .collect(groupingBy(ocorrencia -> ocorrencia.getRecorrente().getId()));

    return recorrenteRepository.findAllByOrderByNome().stream()
        .map(recorrente ->
            RecorrenteResponse.from(
                recorrente,
                SituacaoRecorrente.de(
                    recorrente, ocorrencias.getOrDefault(recorrente.getId(), List.of()), hoje)))
        .toList();
  }

  public RecorrenteResponse detalhar(UUID id) {
    final var recorrente = buscarPorId(id);

    return RecorrenteResponse.from(
        recorrente,
        SituacaoRecorrente.de(
            recorrente, ocorrenciaRepository.listarPorRecorrente(id), LocalDate.now(relogio)));
  }

  public List<OcorrenciaRecorrente> listarResolvidas(UUID id) {
    buscarPorId(id);
    return ocorrenciaRepository.listarPorRecorrente(id).stream()
        .filter(OcorrenciaRecorrente::isResolvida)
        .toList();
  }

  public List<OcorrenciaPendente> consultarPendentes(LocalDate inicio, LocalDate fim) {
    if (fim.isBefore(inicio) || fim.isAfter(inicio.plusYears(ANOS_MAXIMOS_CONSULTA))) {
      throw new RecorrenteInvalidoException("INTERVALO_INVALIDO");
    }

    return listarPendentes(inicio, fim);
  }

  public List<OcorrenciaPendente> listarPendentes(LocalDate inicio, LocalDate fim) {
    final var ocorrencias =
        ocorrenciaRepository.listarTodas().stream()
            .collect(groupingBy(ocorrencia -> ocorrencia.getRecorrente().getId()));

    return recorrenteRepository.findAllByOrderByNome().stream()
        .flatMap(recorrente ->
            listarPendentes(
                recorrente, ocorrencias.getOrDefault(recorrente.getId(), List.of()), inicio, fim))
        .sorted(Comparator.comparing(OcorrenciaPendente::data))
        .toList();
  }

  @Transactional
  public void criarFaturasPrevistas() {
    faturasDosRecorrentes.criar(
        listarPendentes(faturasDosRecorrentes.primeiroDia(), faturasDosRecorrentes.ultimoDia())
            .stream());
  }

  @Transactional
  public GastoRecorrente criar(SalvarRecorrenteBody request) {
    final var hoje = LocalDate.now(relogio);
    final var recorrente = new GastoRecorrente();
    recorrente.definirAgenda(
        request.agenda(), request.inicio().isAfter(hoje) ? request.inicio() : hoje);

    return salvar(recorrente, request);
  }

  @Transactional
  public List<GastoRecorrente> criarTodos(CriarRecorrentesBody request) {
    final var criados = request.recorrentes().stream().map(this::criar).toList();
    if (request.grupoParaExcluirId() != null) {
      grupoPlanejadoService.excluir(request.grupoParaExcluirId());
    }

    return criados;
  }

  @Transactional
  public GastoRecorrente atualizar(UUID id, SalvarRecorrenteBody request) {
    final var hoje = LocalDate.now(relogio);
    final var recorrente =
        recorrenteRepository.buscarBloqueando(id).orElseThrow(EntityNotFoundException::new);

    if (!recorrente.getAgenda().equals(request.agenda())) {
      if (request.inicio().isBefore(hoje)) {
        throw new RecorrenteInvalidoException("PROXIMA_DATA_NO_PASSADO");
      }
      recorrente.definirAgenda(request.agenda(), request.inicio());
    }

    return salvar(recorrente, request);
  }

  @Transactional
  public void excluir(UUID id) {
    recorrenteRepository.delete(buscarPorId(id));
  }

  private static Stream<OcorrenciaPendente> listarPendentes(
      GastoRecorrente recorrente,
      List<OcorrenciaRecorrente> ocorrencias,
      LocalDate inicio,
      LocalDate fim) {

    final var resolvidaPorData =
        ocorrencias.stream()
            .collect(toMap(OcorrenciaRecorrente::getData, OcorrenciaRecorrente::isResolvida));

    return recorrente.datasEntre(inicio, fim).stream()
        .filter(data -> !resolvidaPorData.getOrDefault(data, false))
        .map(data -> new OcorrenciaPendente(recorrente, data));
  }

  private GastoRecorrente salvar(GastoRecorrente recorrente, SalvarRecorrenteBody request) {
    recorrente.alterar(
        new DadosRecorrente(
            request.nome().strip(),
            request.valor(),
            request.valorEstimado(),
            request.categoria().strip(),
            request.descricao(),
            Textos.semVazio(request.grupoPlanejamento()),
            request.fim(),
            metodoPagamentoService.buscarEntidadePorId(request.metodoPagamentoId())));

    final var salvo = recorrenteRepository.saveAndFlush(recorrente);
    faturasDosRecorrentes.criar(
        listarPendentes(
            salvo,
            ocorrenciaRepository.listarPorRecorrente(salvo.getId()),
            faturasDosRecorrentes.primeiroDia(),
            faturasDosRecorrentes.ultimoDia()));

    return salvo;
  }

  private GastoRecorrente buscarPorId(UUID id) {
    return recorrenteRepository.findById(id).orElseThrow(EntityNotFoundException::new);
  }
}
