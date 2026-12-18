package com.fabioluisaf.gerenciadorgastos.shared.config;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fabioluisaf.starter.identidade.TailscaleProvedorIdentidade;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(
    properties = {
      "spring.datasource.url=jdbc:h2:mem:cabecalhos_proxy;DB_CLOSE_DELAY=-1",
      "spring.datasource.username=sa",
      "spring.datasource.password=",
      "spring.flyway.enabled=false",
      "spring.jpa.hibernate.ddl-auto=create-drop",
      "api.identidade.provedor=tailscale"
    })
@AutoConfigureMockMvc
class CabecalhosDoProxyTest {

  @Autowired private MockMvc mvc;

  @Test
  void locationDoRecursoCriadoUsaOEnderecoEOPrefixoDoNginx() throws Exception {
    mvc.perform(
            post("/grupos-planejados")
                .header(TailscaleProvedorIdentidade.CABECALHO_LOGIN, "proxy@exemplo.com")
                .header("X-Forwarded-Proto", "https")
                .header("X-Forwarded-Host", "fab.exemplo.ts.net")
                .header("X-Forwarded-Prefix", "/api")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"nome":"Contas","itens":[{"nome":"Luz","valor":120.00,"categoria":"Casa","descricao":null}]}
                    """))
        .andExpect(status().isCreated())
        .andExpect(
            header()
                .string(
                    "Location", startsWith("https://fab.exemplo.ts.net/api/grupos-planejados/")));
  }
}
