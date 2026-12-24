package com.fabioluisaf.gerenciadorgastos.recorrentes;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fabioluisaf.gerenciadorgastos.recorrentes.service.FaturasPrevistasAgendado;
import com.fabioluisaf.starter.identidade.TailscaleProvedorIdentidade;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(
    properties = {
      "spring.datasource.url=jdbc:h2:mem:recorrentes;DB_CLOSE_DELAY=-1",
      "spring.datasource.username=sa",
      "spring.datasource.password=",
      "spring.flyway.enabled=false",
      "spring.jpa.hibernate.ddl-auto=create-drop",
      "api.identidade.provedor=tailscale",
      "api.agendamento.ativo=false"
    })
@AutoConfigureMockMvc
class RecorrentesIntegracaoTest {

  @TestConfiguration
  static class Configuracao {

    @Bean
    @Primary
    RelogioAjustavel relogioAjustavel() {
      return new RelogioAjustavel();
    }
  }

  @Autowired private MockMvc mvc;

  @Autowired private ObjectMapper mapper;

  @Autowired private RelogioAjustavel relogio;

  @Autowired private FaturasPrevistasAgendado faturasPrevistas;

  private String login;
  private String pix;
  private String credito;

  @BeforeEach
  void configurar() throws Exception {
    relogio.irPara("2026-11-30");
    login = UUID.randomUUID() + "@exemplo.com";
    final var instituicao =
        id(mvc.perform(como(multipart("/instituicoes-financeiras")).param("nome", "Banco")));
    pix =
        criarMetodo(
            """
            {"tipo":"PIX","instituicaoFinanceiraId":"%s","nome":"Pix"}\
            """
                .formatted(instituicao));
    credito =
        criarMetodo(
            """
            {"tipo":"CREDITO","instituicaoFinanceiraId":"%s","nome":"Cartão","diaFechamento":14,"diaVencimento":20}
            """
                .formatted(instituicao));
  }

  @Test
  void nenhumRecorrenteELancadoSozinhoMesmoComOPedidoAntigoDeAutomatico() throws Exception {
    final var corpo =
        corpo("Internet", "99.90", false, "MENSAL", "05/01/2026", pix)
            .replace("\"fim\":null", "\"fim\":null,\"lancamentoAutomatico\":true");
    final var id =
        id(
            mvc.perform(
                como(post("/recorrentes")).contentType(MediaType.APPLICATION_JSON).content(corpo)));
    recorrente(id)
        .andExpect(jsonPath("$.dados.proximaData").value("05/12/2026"))
        .andExpect(jsonPath("$.dados.lancamentoAutomatico").doesNotExist());

    relogio.irPara("2027-02-10");
    faturasPrevistas.criar();

    gastos().andExpect(jsonPath("$.dados", hasSize(0)));
    recorrente(id)
        .andExpect(jsonPath("$.dados.pendentes").value(3))
        .andExpect(jsonPath("$.dados.proximaData").value("05/03/2027"));
    pendentes("2026-12-01", "2027-02-10")
        .andExpect(jsonPath("$.dados[*].data", contains("05/12/2026", "05/01/2027", "05/02/2027")))
        .andExpect(jsonPath("$.dados[0].lancamentoAutomatico").doesNotExist());
  }

  @Test
  void semanalFicaPendenteNosDiasEscolhidosELevaOGrupoParaOGasto() throws Exception {
    final var corpo =
        """
        {"nome":"CPTM","valor":5.40,"valorEstimado":false,"categoria":"Transporte","metodoPagamentoId":"%s",
         "descricao":"Trem ida","frequencia":"SEMANAL","intervalo":3,"diasSemana":["SEXTA","SEGUNDA"],
         "inicio":"%s","fim":null,"grupoPlanejamento":" Trabalho "}\
        """;
    final var id =
        id(
            mvc.perform(
                como(post("/recorrentes"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(corpo.formatted(pix, "14/12/2026"))));
    recorrente(id)
        .andExpect(jsonPath("$.dados.diasSemana", contains("SEGUNDA", "SEXTA")))
        .andExpect(jsonPath("$.dados.grupoPlanejamento").value("Trabalho"));

    relogio.irPara("2027-01-05");
    pendentes("2026-12-01", "2027-01-05")
        .andExpect(jsonPath("$.dados[*].data", contains("14/12/2026", "18/12/2026", "04/01/2027")));
    for (final var data : new String[] {"2026-12-14", "2026-12-18", "2027-01-04"}) {
      lancar(id, data, "5.40", "04/01/2027").andExpect(status().isCreated());
    }

    gastos().andExpect(jsonPath("$.dados[0].grupoPlanejamento").value("Trabalho"));
    mvc.perform(
            como(put("/recorrentes/" + id))
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    corpo
                        .formatted(pix, "14/12/2026")
                        .replace("\"SEXTA\",\"SEGUNDA\"", "\"SEGUNDA\",\"SEXTA\"")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dados.proximaData").value("08/01/2027"));
    mvc.perform(
            como(put("/recorrentes/" + id))
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    corpo
                        .formatted(pix, "14/12/2026")
                        .replace("\"SEXTA\",\"SEGUNDA\"", "\"SEXTA\"")))
        .andExpect(status().isBadRequest());
  }

  @Test
  void guardaOGrupoDoGastoPlanejado() throws Exception {
    final var corpo =
        """
        {"data":"20/12/2026","nome":"Presente","valor":50,"categoria":"Casa","metodoPagamentoId":"%s",
         "realizado":false,"grupoPlanejamento":%s}\
        """;
    final var id =
        id(
            mvc.perform(
                como(post("/gastos"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(corpo.formatted(pix, "\"Natal\""))));
    mvc.perform(como(get("/gastos/planejados")))
        .andExpect(jsonPath("$.dados[0].grupoPlanejamento").value("Natal"));

    mvc.perform(
            como(put("/gastos/" + id))
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpo.formatted(pix, "\" \"")))
        .andExpect(status().isOk());
    mvc.perform(como(get("/gastos/" + id)))
        .andExpect(jsonPath("$.dados.grupoPlanejamento").isEmpty());
  }

  @Test
  void naoMisturaAsContasNasPendencias() throws Exception {
    criar("Internet", "99.90", false, "MENSAL", "05/12/2026", pix);
    final var ana = login;
    configurar();
    criar("Academia", "120", false, "MENSAL", "06/12/2026", pix);

    relogio.irPara("2026-12-07");

    pendentes("2026-12-01", "2026-12-07")
        .andExpect(jsonPath("$.dados[*].data", contains("06/12/2026")));
    login = ana;
    pendentes("2026-12-01", "2026-12-07")
        .andExpect(jsonPath("$.dados[*].data", contains("05/12/2026")));
  }

  @Test
  void apagarOLancamentoDeixaADataPendenteDeNovo() throws Exception {
    final var id = criar("Internet", "99.90", false, "MENSAL", "30/11/2026", pix);
    lancar(id, "2026-11-30", "99.90", "30/11/2026").andExpect(status().isCreated());
    apagarPrimeiroGasto();

    gastos().andExpect(jsonPath("$.dados", hasSize(0)));
    resolvidas(id).andExpect(jsonPath("$.dados", hasSize(0)));
    recorrente(id)
        .andExpect(jsonPath("$.dados.pendentes").value(1))
        .andExpect(jsonPath("$.dados.proximaData").value("30/11/2026"));
    pendentes("2026-11-01", "2026-12-31")
        .andExpect(jsonPath("$.dados[*].data", contains("30/11/2026", "30/12/2026")));
    mvc.perform(como(delete("/recorrentes/" + id + "/ocorrencias/2026-11-30/pulo")))
        .andExpect(status().isConflict());

    lancar(id, "2026-11-30", "105", "30/11/2026").andExpect(status().isCreated());
    resolvidas(id).andExpect(jsonPath("$.dados[0].valor").value(105.0));
    lancar(id, "2026-11-30", "105", "30/11/2026").andExpect(status().isConflict());

    apagarPrimeiroGasto();
    vincular(id, "2026-11-30", criarGasto("Internet", "29/11/2026", true))
        .andExpect(status().isNoContent());
    recorrente(id).andExpect(jsonPath("$.dados.pendentes").value(0));
  }

  @Test
  void marcaComoRecorrenteOGastoLancadoOuVinculado() throws Exception {
    final var id = criar("Internet", "99.90", false, "MENSAL", "30/11/2026", pix);
    criarGasto("Mercado", "30/11/2026", true);
    gastos().andExpect(jsonPath("$.dados[*].recorrente", contains(false)));

    lancar(id, "2026-11-30", "99.90", "29/11/2026")
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.dados.recorrente").value(true));
    vincular(id, "2026-12-30", criarGasto("Internet", "28/11/2026", true))
        .andExpect(status().isNoContent());
    gastos().andExpect(jsonPath("$.dados[*].recorrente", contains(false, true, true)));

    mvc.perform(como(delete("/recorrentes/" + id))).andExpect(status().isNoContent());
    gastos().andExpect(jsonPath("$.dados[*].recorrente", contains(false, false, false)));
  }

  @Test
  void soPulaADataQuandoPedidoEOPuloPodeSerDesfeito() throws Exception {
    final var id = criar("Internet", "99.90", false, "MENSAL", "30/11/2026", pix);
    mvc.perform(como(put("/recorrentes/" + id + "/ocorrencias/2026-11-30/pulo")))
        .andExpect(status().isNoContent());

    gastos().andExpect(jsonPath("$.dados", hasSize(0)));
    recorrente(id).andExpect(jsonPath("$.dados.pendentes").value(0));
    resolvidas(id)
        .andExpect(jsonPath("$.dados", hasSize(1)))
        .andExpect(jsonPath("$.dados[0].data").value("30/11/2026"))
        .andExpect(jsonPath("$.dados[0].gastoId").isEmpty());

    mvc.perform(como(delete("/recorrentes/" + id + "/ocorrencias/2026-11-30/pulo")))
        .andExpect(status().isNoContent());
    gastos().andExpect(jsonPath("$.dados", hasSize(0)));
    recorrente(id).andExpect(jsonPath("$.dados.pendentes").value(1));
  }

  @Test
  void estimadoFicaPendenteAteConfirmarOValorOuPular() throws Exception {
    final var id = criar("Luz", "180", true, "MENSAL", "10/12/2026", credito);

    relogio.irPara("2027-01-11");
    gastos().andExpect(jsonPath("$.dados", hasSize(0)));
    recorrente(id).andExpect(jsonPath("$.dados.pendentes").value(2));
    pendentes("2026-12-01", "2027-02-28")
        .andExpect(jsonPath("$.dados[*].data", contains("10/12/2026", "10/01/2027", "10/02/2027")));

    lancar(id, "2026-12-10", "175.40", "10/12/2026")
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.dados.valor").value(175.40))
        .andExpect(jsonPath("$.dados.lancadoAutomaticamente").value(false))
        .andExpect(jsonPath("$.dados.dataVencimentoFatura").value("20/12/2026"));
    lancar(id, "2026-12-10", "175.40", "10/12/2026").andExpect(status().isConflict());
    lancar(id, "2026-12-11", "175.40", "11/12/2026").andExpect(status().isBadRequest());
    mvc.perform(como(put("/recorrentes/" + id + "/ocorrencias/2027-01-10/pulo")))
        .andExpect(status().isNoContent());

    recorrente(id)
        .andExpect(jsonPath("$.dados.pendentes").value(0))
        .andExpect(jsonPath("$.dados.proximaData").value("10/02/2027"));
    mvc.perform(como(delete("/recorrentes/" + id + "/ocorrencias/2026-12-10/pulo")))
        .andExpect(status().isConflict());
  }

  @Test
  void avisaQuandoOValorSobe() throws Exception {
    final var id = criar("Streaming", "40", true, "MENSAL", "30/11/2026", pix);
    lancar(id, "2026-11-30", "39.90", "30/11/2026").andExpect(status().isCreated());
    recorrente(id).andExpect(jsonPath("$.dados.aumento").isEmpty());

    lancar(id, "2026-12-30", "44.90", "30/12/2026").andExpect(status().isCreated());

    recorrente(id)
        .andExpect(jsonPath("$.dados.aumento.valorAnterior").value(39.90))
        .andExpect(jsonPath("$.dados.aumento.valorAtual").value(44.90))
        .andExpect(jsonPath("$.dados.aumento.data").value("30/12/2026"));
  }

  @Test
  void parcelarOGastoLancadoMantemOVinculoComORecorrente() throws Exception {
    final var id = criar("Curso", "300", false, "MENSAL", "30/11/2026", credito);
    final var gasto =
        id(lancar(id, "2026-11-30", "300", "30/11/2026").andExpect(status().isCreated()));
    final var corpo =
        """
        {"data":"30/11/2026","nome":"Curso","valorTotal":300,"quantidadeParcelas":3,
         "categoria":"Casa","metodoPagamentoId":"%s","realizado":true,"gastoId":"%s"}
        """
            .formatted(credito, gasto);

    mvc.perform(
            como(post("/compras-parceladas"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpo))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.dados.parcelas", hasSize(3)));

    gastos()
        .andExpect(jsonPath("$.dados[*].id", contains(gasto)))
        .andExpect(jsonPath("$.dados[*].recorrente", contains(true)));
    recorrente(id).andExpect(jsonPath("$.dados.pendentes").value(0));
    mvc.perform(
            como(post("/compras-parceladas"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpo))
        .andExpect(status().is4xxClientError());
    gastos().andExpect(jsonPath("$.dados", hasSize(1)));
  }

  @Test
  void vinculaUmGastoExistenteSemDuplicar() throws Exception {
    final var id = criar("Academia", "120", false, "MENSAL", "05/12/2026", pix);
    final var gasto = criarGasto("Academia", "01/12/2026", true);
    final var planejado = criarGasto("Academia", "02/12/2026", false);

    vincular(id, "2026-12-05", planejado).andExpect(status().isBadRequest());
    vincular(id, "2026-12-05", gasto).andExpect(status().isNoContent());
    vincular(id, "2027-01-05", gasto).andExpect(status().isConflict());
    vincular(id, "2025-06-05", criarGasto("Academia", "05/06/2025", true))
        .andExpect(status().isNoContent());

    relogio.irPara("2026-12-06");
    recorrente(id)
        .andExpect(jsonPath("$.dados.pendentes").value(0))
        .andExpect(jsonPath("$.dados.proximaData").value("05/01/2027"));
  }

  @Test
  void recusaConsultarPendentesComIntervaloInvertidoOuMaiorQueDezAnos() throws Exception {
    pendentes("2026-12-31", "2026-12-01")
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.dados.mensagem").value("INTERVALO_INVALIDO"));
    pendentes("2026-01-01", "2036-01-02")
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.dados.mensagem").value("INTERVALO_INVALIDO"));
    pendentes("2026-01-01", "2036-01-01").andExpect(status().isOk());
  }

  @Test
  void mudarAAgendaNaoRepeteADataResolvidaEExcluirMantemOsGastos() throws Exception {
    final var id = criar("Internet", "99.90", false, "MENSAL", "30/11/2026", pix);
    lancar(id, "2026-11-30", "99.90", "30/11/2026").andExpect(status().isCreated());

    atualizar(id, "109.90", "29/11/2026")
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.dados.mensagem").value("PROXIMA_DATA_NO_PASSADO"));
    atualizar(id, "109.90", "05/01/2027")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dados.proximaData").value("05/01/2027"));
    relogio.irPara("2027-01-05");
    recorrente(id).andExpect(jsonPath("$.dados.pendentes").value(1));
    lancar(id, "2027-01-05", "109.90", "05/01/2027").andExpect(status().isCreated());
    gastos().andExpect(jsonPath("$.dados[*].valor", contains(109.90, 99.90)));

    mvc.perform(como(delete("/metodos-pagamento/" + pix))).andExpect(status().isConflict());
    mvc.perform(como(delete("/recorrentes/" + id))).andExpect(status().isNoContent());
    gastos().andExpect(jsonPath("$.dados", hasSize(2)));
  }

  @Test
  void previsaoSomaSemRepetirEColocaOCreditoNoVencimento() throws Exception {
    final var internet = criar("Internet", "100", false, "MENSAL", "30/11/2026", pix);
    lancar(internet, "2026-11-30", "100", "30/11/2026").andExpect(status().isCreated());
    criar("Streaming", "40", true, "MENSAL", "15/12/2026", credito);
    criar("Seguro", "1200", false, "ANUAL", "10/01/2027", pix);
    criarGasto("Presente", "20/12/2026", false);
    mvc.perform(
            como(post("/compras-parceladas"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"nome":"Geladeira","categoria":"Casa","metodoPagamentoId":"%s","data":"20/11/2026","realizado":true,
                     "valorTotal":300,"quantidadeParcelas":3}\
                    """
                        .formatted(credito)))
        .andExpect(status().isCreated());

    mvc.perform(como(get("/previsao")).param("meses", "3"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dados[*].periodo", contains("2026-11", "2026-12", "2027-01")))
        .andExpect(jsonPath("$.dados[0].realizado").value(100.0))
        .andExpect(jsonPath("$.dados[0].recorrente").value(0))
        .andExpect(jsonPath("$.dados[1].parcelas").value(100.0))
        .andExpect(jsonPath("$.dados[1].planejado").value(50.0))
        .andExpect(jsonPath("$.dados[1].recorrente").value(100.0))
        .andExpect(jsonPath("$.dados[1].total").value(250.0))
        .andExpect(jsonPath("$.dados[1].planejados[*].nome", contains("Presente")))
        .andExpect(jsonPath("$.dados[1].estimado").value(false))
        .andExpect(jsonPath("$.dados[2].recorrente").value(1340.0))
        .andExpect(jsonPath("$.dados[2].estimado").value(true));
    mvc.perform(como(get("/previsao")).param("meses", "0")).andExpect(status().isBadRequest());
    mvc.perform(como(get("/previsao")).param("inicio", "2026-10").param("meses", "2"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dados[*].periodo", contains("2026-10", "2026-11")))
        .andExpect(jsonPath("$.dados[0].total").value(0))
        .andExpect(jsonPath("$.dados[1].realizado").value(100.0));
    mvc.perform(como(get("/previsao")).param("meses", "25")).andExpect(status().isBadRequest());
    mvc.perform(como(get("/previsao")).param("inicio", "2010-01").param("meses", "240"))
        .andExpect(status().isOk());
    mvc.perform(como(get("/previsao")).param("inicio", "2010-01").param("meses", "241"))
        .andExpect(status().isBadRequest());

    mvc.perform(como(get("/previsao/2026-11")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dados.gastos[*].nome", contains("Internet")))
        .andExpect(jsonPath("$.dados.recorrentes", hasSize(0)));
    mvc.perform(como(get("/previsao/2027-01")))
        .andExpect(jsonPath("$.dados.gastos", hasSize(1)))
        .andExpect(jsonPath("$.dados.gastos[0].nome").value("Geladeira"))
        .andExpect(jsonPath("$.dados.gastos[0].valor").value(100.0))
        .andExpect(jsonPath("$.dados.gastos[0].parcela.numero").value(2))
        .andExpect(jsonPath("$.dados.gastos[0].metodoPagamento.tipo").value("CREDITO"))
        .andExpect(
            jsonPath(
                "$.dados.recorrentes[*].data", contains("15/12/2026", "10/01/2027", "30/01/2027")));
    for (final var invalido : new String[] {"2026-10", "2028-11", "janeiro"}) {
      mvc.perform(como(get("/previsao/" + invalido))).andExpect(status().isBadRequest());
    }
  }

  @Test
  void faturaSeparaOLancadoDoPlanejadoIncluindoAsParcelas() throws Exception {
    final var compra =
        """
        {"nome":"%s","categoria":"Casa","metodoPagamentoId":"%s","data":"20/11/2026","realizado":%s,
         "valorTotal":300,"quantidadeParcelas":3}\
        """;
    for (final var corpo :
        new String[] {
          compra.formatted("Geladeira", credito, true), compra.formatted("Cadeira", credito, false)
        }) {
      mvc.perform(
              como(post("/compras-parceladas"))
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(corpo))
          .andExpect(status().isCreated());
    }
    mvc.perform(
            como(post("/gastos"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"nome":"Presente","valor":50,"categoria":"Casa","metodoPagamentoId":"%s","realizado":false,
                     "faturaPeriodo":"2027-03"}\
                    """
                        .formatted(credito)))
        .andExpect(status().isCreated());

    mvc.perform(como(get("/faturas/cartao/" + credito)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dados[*].valorTotal", contains(100.0, 100.0, 100.0, 0)))
        .andExpect(jsonPath("$.dados[*].valorPlanejado", contains(100.0, 100.0, 100.0, 50.0)));
  }

  @Test
  void totaisDoMesSomamOsRecorrentesPendentesAosPlanejadosSemRepetirOLancado() throws Exception {
    final var internet = criar("Internet", "100", false, "MENSAL", "05/12/2026", pix);
    criar("Streaming", "40", false, "MENSAL", "10/12/2026", credito);
    criarGasto("Presente", "20/12/2026", false);

    totais("/gastos/totais/categoria")
        .andExpect(jsonPath("$.dados[*].categoria", contains("Casa")))
        .andExpect(jsonPath("$.dados[0].realizado").value(0))
        .andExpect(jsonPath("$.dados[0].planejado").value(190.0));
    totais("/gastos/totais/metodo-pagamento")
        .andExpect(jsonPath("$.dados[*].nome", contains("Pix", "Cartão")))
        .andExpect(jsonPath("$.dados[*].planejado", contains(150.0, 40.0)));
    totais("/gastos/totais", "nome", "stream").andExpect(jsonPath("$.dados.planejado").value(40.0));

    lancar(internet, "2026-12-05", "100", "05/12/2026").andExpect(status().isCreated());

    totais("/gastos/totais")
        .andExpect(jsonPath("$.dados.realizado").value(100.0))
        .andExpect(jsonPath("$.dados.planejado").value(190.0));
  }

  @Test
  void criaAsFaturasDosRecorrentesNoCreditoAteOFimDoAnoSeguinte() throws Exception {
    criar("Streaming", "40", false, "MENSAL", "10/12/2026", credito);
    criar("Internet", "100", false, "MENSAL", "05/12/2026", pix);

    faturas()
        .andExpect(jsonPath("$.dados", hasSize(13)))
        .andExpect(jsonPath("$.dados[0].dataFechamento").value("2026-12-14"))
        .andExpect(jsonPath("$.dados[12].dataFechamento").value("2027-12-14"));

    relogio.irPara("2027-01-15");
    faturasPrevistas.criar();

    faturas()
        .andExpect(jsonPath("$.dados", hasSize(25)))
        .andExpect(jsonPath("$.dados[24].dataFechamento").value("2028-12-14"));
  }

  @Test
  void sugerePeloHistoricoEParaDeSugerirDepoisDeCadastrar() throws Exception {
    for (final var mes : new String[] {"06", "07", "08", "09", "10", "11"}) {
      criarGasto("Spotify", "12/" + mes + "/2026", true);
    }
    mvc.perform(como(get("/recorrentes/sugestoes")))
        .andExpect(jsonPath("$.dados", hasSize(1)))
        .andExpect(jsonPath("$.dados[0].nome").value("Spotify"))
        .andExpect(jsonPath("$.dados[0].proximaData").value("12/12/2026"));

    criar("SPOTIFY", "50", false, "MENSAL", "12/12/2026", pix);
    mvc.perform(como(get("/recorrentes/sugestoes"))).andExpect(jsonPath("$.dados", hasSize(0)));
  }

  @Test
  void transformaUmGrupoEmRecorrentesOuNaoMudaNada() throws Exception {
    final var grupo =
        id(
            mvc.perform(
                como(post("/grupos-planejados"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {"nome":"Contas","itens":[{"nome":"Luz","valor":120.00,"categoria":"Casa","descricao":null}]}\
                        """)));
    final var luz = corpo("Luz", "120", true, "MENSAL", "10/12/2026", pix);

    criarLote(luz + "," + corpo("Agua", "0", true, "MENSAL", "10/12/2026", pix), grupo)
        .andExpect(status().isBadRequest());
    criarLote(luz, UUID.randomUUID().toString()).andExpect(status().isNotFound());
    mvc.perform(como(get("/recorrentes"))).andExpect(jsonPath("$.dados", hasSize(0)));

    criarLote(luz, grupo).andExpect(status().isCreated());
    mvc.perform(como(get("/recorrentes"))).andExpect(jsonPath("$.dados[*].nome", contains("Luz")));
    mvc.perform(como(get("/grupos-planejados"))).andExpect(jsonPath("$.dados", hasSize(0)));
  }

  private ResultActions criarLote(String itens, String grupo) throws Exception {
    return mvc.perform(
        como(post("/recorrentes/lote"))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"recorrentes\":[" + itens + "],\"grupoParaExcluirId\":\"" + grupo + "\"}"));
  }

  private String criar(
      String nome, String valor, boolean estimado, String frequencia, String inicio, String metodo)
      throws Exception {
    return id(
        mvc.perform(
            como(post("/recorrentes"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpo(nome, valor, estimado, frequencia, inicio, metodo))));
  }

  private ResultActions atualizar(String id, String valor, String inicio) throws Exception {
    return mvc.perform(
        como(put("/recorrentes/" + id))
            .contentType(MediaType.APPLICATION_JSON)
            .content(corpo("Internet", valor, false, "MENSAL", inicio, pix)));
  }

  private static String corpo(
      String nome,
      String valor,
      boolean estimado,
      String frequencia,
      String inicio,
      String metodo) {
    return """
    {"nome":"%s","valor":%s,"valorEstimado":%s,"categoria":"Casa","metodoPagamentoId":"%s",
     "descricao":null,"frequencia":"%s","intervalo":1,"inicio":"%s","fim":null}
    """
        .formatted(nome, valor, estimado, metodo, frequencia, inicio);
  }

  private String criarGasto(String nome, String data, boolean realizado) throws Exception {
    return id(
        mvc.perform(
            como(post("/gastos"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"data":"%s","nome":"%s","valor":50,"categoria":"Casa","metodoPagamentoId":"%s","realizado":%s}
                    """
                        .formatted(data, nome, pix, realizado))));
  }

  private String criarMetodo(String corpo) throws Exception {
    return id(
        mvc.perform(
            como(post("/metodos-pagamento"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpo)));
  }

  private ResultActions lancar(String id, String data, String valor, String dataDoGasto)
      throws Exception {
    return mvc.perform(
        como(post("/recorrentes/" + id + "/ocorrencias/" + data + "/lancamento"))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"valor\":" + valor + ",\"data\":\"" + dataDoGasto + "\"}"));
  }

  private ResultActions vincular(String id, String data, String gasto) throws Exception {
    return mvc.perform(
        como(put("/recorrentes/" + id + "/ocorrencias/" + data + "/vinculo"))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"gastoId\":\"" + gasto + "\"}"));
  }

  private ResultActions totais(String caminho, String... filtro) throws Exception {
    final var requisicao =
        como(get(caminho)).param("inicio", "2026-12-01").param("fim", "2026-12-31");
    if (filtro.length == 2) {
      requisicao.param(filtro[0], filtro[1]);
    }

    return mvc.perform(requisicao).andExpect(status().isOk());
  }

  private ResultActions faturas() throws Exception {
    return mvc.perform(como(get("/faturas/cartao/" + credito)).param("size", "50"))
        .andExpect(status().isOk());
  }

  private ResultActions pendentes(String inicio, String fim) throws Exception {
    return mvc.perform(
        como(get("/recorrentes/pendentes")).param("inicio", inicio).param("fim", fim));
  }

  private ResultActions resolvidas(String id) throws Exception {
    return mvc.perform(como(get("/recorrentes/" + id + "/ocorrencias"))).andExpect(status().isOk());
  }

  private void apagarPrimeiroGasto() throws Exception {
    mvc.perform(como(delete("/gastos/" + texto(gastos(), "/dados/0/id"))))
        .andExpect(status().isNoContent());
  }

  private ResultActions recorrente(String id) throws Exception {
    return mvc.perform(como(get("/recorrentes/" + id))).andExpect(status().isOk());
  }

  private ResultActions gastos() throws Exception {
    return mvc.perform(como(get("/gastos"))).andExpect(status().isOk());
  }

  private String id(ResultActions resultado) throws Exception {
    resultado.andExpect(status().isCreated());
    final var id = texto(resultado, "/dados/id");
    assertEquals(36, id.length());

    return id;
  }

  private String texto(ResultActions resultado, String caminho) throws Exception {
    return mapper
        .readTree(resultado.andReturn().getResponse().getContentAsString())
        .at(caminho)
        .asString();
  }

  private <B extends AbstractMockHttpServletRequestBuilder<B>> B como(B requisicao) {
    return requisicao.header(TailscaleProvedorIdentidade.CABECALHO_LOGIN, login);
  }
}
