package com.fabioluisaf.gerenciadorgastos.contas;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fabioluisaf.gerenciadorgastos.contas.acesso.ContaFilter;
import com.fabioluisaf.starter.identidade.TailscaleProvedorIdentidade;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(
    properties = {
      "spring.datasource.url=jdbc:h2:mem:contas_isolamento;DB_CLOSE_DELAY=-1",
      "spring.datasource.username=sa",
      "spring.datasource.password=",
      "spring.flyway.enabled=false",
      "spring.jpa.hibernate.ddl-auto=create-drop",
      "api.identidade.provedor=tailscale"
    })
@AutoConfigureMockMvc
class ContasIsolamentoTest {

  private static final String GRUPO =
      """
      {"nome":"%s","itens":[{"nome":"Luz","valor":120.00,"categoria":"Casa","descricao":null}]}
      """;

  @Autowired private MockMvc mvc;

  @Autowired private ObjectMapper mapper;

  private String ana;
  private String bia;
  private String caio;

  @BeforeEach
  void configurar() {
    ana = "ana-" + UUID.randomUUID() + "@exemplo.com";
    bia = "bia-" + UUID.randomUUID() + "@exemplo.com";
    caio = "caio-" + UUID.randomUUID() + "@exemplo.com";
  }

  @Test
  void recusaRequisicaoSemIdentidade() throws Exception {
    mvc.perform(get("/grupos-planejados"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.dados.mensagem").value("NAO_AUTENTICADO"));
  }

  @Test
  void cadaUsuarioSoVeOsProprios() throws Exception {
    final var anaId = idDoUsuario("ana@exemplo.com");
    final var grupoDaAna = criarGrupo("ana@exemplo.com", null, "Contas da Ana");

    mvc.perform(como("bia@exemplo.com", get("/grupos-planejados")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dados", hasSize(0)));
    mvc.perform(como("bia@exemplo.com", get("/grupos-planejados/" + grupoDaAna)))
        .andExpect(status().isNotFound());
    mvc.perform(
            como("bia@exemplo.com", get("/grupos-planejados/" + grupoDaAna))
                .header(ContaFilter.CABECALHO_CONTA, anaId))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.dados.mensagem").value("CONTA_NAO_COMPARTILHADA"));
  }

  @Test
  void gastosMetodosETotaisNaoSeMisturamEntreContas() throws Exception {
    final var instituicao =
        mvc.perform(
                como("ana@exemplo.com", multipart("/instituicoes-financeiras"))
                    .param("nome", "Banco Comum"))
            .andExpect(status().isCreated())
            .andReturn();
    final var instituicaoId = idDaResposta(instituicao.getResponse().getContentAsString());
    mvc.perform(
            como("bia@exemplo.com", multipart("/instituicoes-financeiras"))
                .param("nome", "Banco Comum"))
        .andExpect(status().isCreated());
    final var metodo =
        mvc.perform(
                como("ana@exemplo.com", post("/metodos-pagamento"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        "{\"tipo\":\"PIX\",\"instituicaoFinanceiraId\":\""
                            + instituicaoId
                            + "\",\"nome\":\"Pix\"}"))
            .andExpect(status().isCreated())
            .andReturn();
    final var metodoId = idDaResposta(metodo.getResponse().getContentAsString());
    final var gasto =
        """
        {"data":"10/11/2026","nome":"Mercado","valor":25.50,"categoria":"Casa",
         "metodoPagamentoId":"%s","realizado":true}
        """
            .formatted(metodoId);
    mvc.perform(
            como("ana@exemplo.com", post("/gastos"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(gasto))
        .andExpect(status().isCreated());

    mvc.perform(
            como("bia@exemplo.com", post("/gastos"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(gasto))
        .andExpect(status().isNotFound());
    mvc.perform(como("bia@exemplo.com", get("/metodos-pagamento")))
        .andExpect(jsonPath("$.dados", hasSize(0)));
    mvc.perform(
            como("bia@exemplo.com", get("/gastos/totais/categoria"))
                .param("inicio", "2026-11-01")
                .param("fim", "2026-11-30"))
        .andExpect(jsonPath("$.dados", hasSize(0)));
    mvc.perform(
            como("ana@exemplo.com", get("/gastos/totais/categoria"))
                .param("inicio", "2026-11-01")
                .param("fim", "2026-11-30"))
        .andExpect(jsonPath("$.dados", hasSize(1)))
        .andExpect(jsonPath("$.dados[0].categoria").value("Casa"));
  }

  @Test
  void compartilhaSomenteLeituraEDepoisEdicao() throws Exception {
    final var anaId = idDoUsuario("ana@exemplo.com");
    final var biaId = idDoUsuario("bia@exemplo.com");
    final var grupoDaAna = criarGrupo("ana@exemplo.com", null, "Mercado da Ana");

    mvc.perform(
            como("ana@exemplo.com", put("/compartilhamentos/" + biaId))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"permissao\":\"LEITURA\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dados.usuarioId").value(biaId))
        .andExpect(jsonPath("$.dados.permissao").value("LEITURA"));

    mvc.perform(como("bia@exemplo.com", get("/me")))
        .andExpect(jsonPath("$.dados.id").value(biaId))
        .andExpect(jsonPath("$.dados.contas[0].permissao").value("DONO"))
        .andExpect(jsonPath("$.dados.contas[1].id").value(anaId))
        .andExpect(jsonPath("$.dados.contas[1].permissao").value("LEITURA"));
    mvc.perform(
            como("bia@exemplo.com", get("/grupos-planejados/" + grupoDaAna))
                .header(ContaFilter.CABECALHO_CONTA, anaId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dados.nome").value("Mercado da Ana"));
    mvc.perform(
            como("bia@exemplo.com", post("/grupos-planejados"))
                .header(ContaFilter.CABECALHO_CONTA, anaId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(GRUPO.formatted("Da Bia")))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.dados.mensagem").value("CONTA_SOMENTE_LEITURA"));

    mvc.perform(
            como("ana@exemplo.com", put("/compartilhamentos/" + biaId))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"permissao\":\"EDICAO\"}"))
        .andExpect(status().isOk());
    criarGrupo("bia@exemplo.com", anaId, "Feito pela Bia");

    mvc.perform(como("ana@exemplo.com", get("/grupos-planejados")))
        .andExpect(jsonPath("$.dados", hasSize(2)));
    mvc.perform(como("bia@exemplo.com", get("/grupos-planejados")))
        .andExpect(jsonPath("$.dados", hasSize(0)));
  }

  @Test
  void donoRevogaEConvidadoSaiDoCompartilhamento() throws Exception {
    final var anaId = idDoUsuario("ana@exemplo.com");
    final var caioId = idDoUsuario("caio@exemplo.com");
    compartilhar("ana@exemplo.com", caioId, "EDICAO");
    compartilhar("caio@exemplo.com", anaId, "LEITURA");

    mvc.perform(como("ana@exemplo.com", get("/compartilhamentos")))
        .andExpect(
            jsonPath("$.dados[?(@.usuarioId == '" + caioId + "')].permissao").value("EDICAO"));

    mvc.perform(como("ana@exemplo.com", delete("/compartilhamentos/" + caioId)))
        .andExpect(status().isNoContent());
    mvc.perform(
            como("caio@exemplo.com", get("/grupos-planejados"))
                .header(ContaFilter.CABECALHO_CONTA, anaId))
        .andExpect(status().isForbidden());

    mvc.perform(como("ana@exemplo.com", delete("/compartilhamentos/recebidos/" + caioId)))
        .andExpect(status().isNoContent());
    mvc.perform(
            como("ana@exemplo.com", get("/grupos-planejados"))
                .header(ContaFilter.CABECALHO_CONTA, caioId))
        .andExpect(status().isForbidden());
  }

  @Test
  void rejeitaCompartilharConsigoMesmoComUsuarioInexistenteOuPermissaoDeDono() throws Exception {
    final var anaId = idDoUsuario("ana@exemplo.com");

    mvc.perform(
            como("ana@exemplo.com", put("/compartilhamentos/" + anaId))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"permissao\":\"LEITURA\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(
            jsonPath("$.dados.mensagem").value("NAO_E_POSSIVEL_COMPARTILHAR_COM_VOCE_MESMO"));
    mvc.perform(
            como("ana@exemplo.com", put("/compartilhamentos/" + UUID.randomUUID()))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"permissao\":\"LEITURA\"}"))
        .andExpect(status().isNotFound());
    mvc.perform(
            como("ana@exemplo.com", put("/compartilhamentos/" + idDoUsuario("bia@exemplo.com")))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"permissao\":\"DONO\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.dados.mensagem").value("PERMISSAO_INVALIDA"));
  }

  @Test
  void rotasPessoaisIgnoramAContaSelecionadaERecusamContaInvalida() throws Exception {
    final var biaId = idDoUsuario("bia@exemplo.com");

    mvc.perform(como("ana@exemplo.com", get("/me")).header(ContaFilter.CABECALHO_CONTA, biaId))
        .andExpect(status().isOk());
    mvc.perform(
            como("ana@exemplo.com", get("/grupos-planejados"))
                .header(ContaFilter.CABECALHO_CONTA, "nao-e-uuid"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.dados.mensagem").value("CONTA_INVALIDA"));
  }

  @Test
  void mantemOMesmoIdEAtualizaONomeAcentuadoVindoDoTailscale() throws Exception {
    final var primeiro = idDoUsuario("caio@exemplo.com");

    mvc.perform(
            como("caio@exemplo.com", get("/me"))
                .header(TailscaleProvedorIdentidade.CABECALHO_NOME, "=?utf-8?q?Caio_Ara=C3=BAjo?="))
        .andExpect(jsonPath("$.dados.id").value(primeiro))
        .andExpect(jsonPath("$.dados.nome").value("Caio Araújo"));
  }

  private void compartilhar(String login, String convidadoId, String permissao) throws Exception {
    mvc.perform(
            como(login, put("/compartilhamentos/" + convidadoId))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"permissao\":\"" + permissao + "\"}"))
        .andExpect(status().isOk());
  }

  private String criarGrupo(String login, String contaId, String nome) throws Exception {
    var requisicao =
        como(login, post("/grupos-planejados"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(GRUPO.formatted(nome));
    if (contaId != null) {
      requisicao = requisicao.header(ContaFilter.CABECALHO_CONTA, contaId);
    }
    final var resposta = mvc.perform(requisicao).andExpect(status().isCreated()).andReturn();

    return idDaResposta(resposta.getResponse().getContentAsString());
  }

  private String idDaResposta(String corpo) {
    return mapper.readTree(corpo).path("dados").path("id").asString();
  }

  private String idDoUsuario(String login) throws Exception {
    final var resposta =
        mvc.perform(como(login, get("/me"))).andExpect(status().isOk()).andReturn();
    final var id = idDaResposta(resposta.getResponse().getContentAsString());
    assertEquals(36, id.length());

    return id;
  }

  private <B extends AbstractMockHttpServletRequestBuilder<B>> B como(String login, B requisicao) {
    return requisicao.header(TailscaleProvedorIdentidade.CABECALHO_LOGIN, login(login));
  }

  private String login(String base) {
    return switch (base) {
      case "ana@exemplo.com" -> ana;
      case "bia@exemplo.com" -> bia;
      case "caio@exemplo.com" -> caio;
      default -> base;
    };
  }
}
