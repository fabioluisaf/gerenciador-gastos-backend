package com.fabioluisaf.gerenciadorgastos.contas;

import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fabioluisaf.gerenciadorgastos.contas.model.Usuario;
import com.fabioluisaf.gerenciadorgastos.contas.repository.UsuarioRepository;
import com.fabioluisaf.starter.identidade.TailscaleProvedorIdentidade;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(
    properties = {
      "spring.datasource.url=jdbc:h2:mem:dados_legados;DB_CLOSE_DELAY=-1",
      "spring.datasource.username=sa",
      "spring.datasource.password=",
      "spring.flyway.enabled=false",
      "spring.jpa.hibernate.ddl-auto=create-drop",
      "api.identidade.provedor=tailscale",
      "api.identidade.permitidos=dono@exemplo.com,outra@exemplo.com",
      "api.identidade.dono-dados-legados=Dono@Exemplo.com"
    })
@AutoConfigureMockMvc
class DadosLegadosTest {

  @Autowired private MockMvc mvc;

  @Autowired private UsuarioRepository repository;

  @Test
  void vinculaOsDadosAnterioresAoDonoConfiguradoERecusaQuemNaoEstaNaLista() throws Exception {
    final var legado =
        repository.saveAndFlush(
            new Usuario(Usuario.PROVEDOR_LEGADO, "dados-anteriores", "Legado", Instant.now()));

    mvc.perform(get("/me").header(TailscaleProvedorIdentidade.CABECALHO_LOGIN, "outra@exemplo.com"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dados.id").value(not(legado.getId().toString())));
    mvc.perform(
            get("/me")
                .header(TailscaleProvedorIdentidade.CABECALHO_LOGIN, "dono@exemplo.com")
                .header(TailscaleProvedorIdentidade.CABECALHO_NOME, "Dono"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dados.id").value(legado.getId().toString()))
        .andExpect(jsonPath("$.dados.nome").value("Dono"));
    mvc.perform(
            get("/me").header(TailscaleProvedorIdentidade.CABECALHO_LOGIN, "intruso@exemplo.com"))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.dados.mensagem").value("ACESSO_NEGADO"));
  }
}
