package com.fabioluisaf.gerenciadorgastos.shared.exception;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fabioluisaf.starter.identidade.TailscaleProvedorIdentidade;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(
    properties = {
      "spring.datasource.url=jdbc:h2:mem:ordenacao_invalida;DB_CLOSE_DELAY=-1",
      "spring.datasource.username=sa",
      "spring.datasource.password=",
      "spring.flyway.enabled=false",
      "spring.jpa.hibernate.ddl-auto=create-drop",
      "api.identidade.provedor=tailscale"
    })
@AutoConfigureMockMvc
class OrdenacaoInvalidaTest {

  @Autowired private MockMvc mvc;

  @ParameterizedTest
  @ValueSource(
      strings = {
        "/gastos?sort=inexistente",
        "/grupos-planejados?sort=inexistente",
        "/metodos-pagamento?sort=inexistente",
        "/gastos/totais/categoria?inicio=2026-01-01&fim=2026-01-31&sort=inexistente",
        "/gastos/totais/metodo-pagamento?inicio=2026-01-01&fim=2026-01-31&sort=inexistente"
      })
  void recusaOrdenacaoPorCampoInexistente(String url) throws Exception {
    mvc.perform(
            get(url).header(TailscaleProvedorIdentidade.CABECALHO_LOGIN, "ordenacao@exemplo.com"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.dados.mensagem").value("ORDENACAO_INVALIDA"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"/gastos?sort=data,desc", "/metodos-pagamento?sort=nome"})
  void aceitaOrdenacaoPorCampoExistente(String url) throws Exception {
    mvc.perform(
            get(url).header(TailscaleProvedorIdentidade.CABECALHO_LOGIN, "ordenacao@exemplo.com"))
        .andExpect(status().isOk());
  }
}
