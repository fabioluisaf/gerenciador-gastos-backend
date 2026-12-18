package com.fabioluisaf.gerenciadorgastos.contas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

@EnabledIfSystemProperty(named = "test.postgres.url", matches = "jdbc:postgresql:.*")
class UsuariosMigrationTest {

  private static final String USUARIO_LEGADO = "d173ac6c-a54a-421b-bf36-adacecfd405c";

  private final String url = System.getProperty("test.postgres.url");
  private final String schema = "usuarios_" + UUID.randomUUID().toString().replace("-", "");
  private Connection connection;

  @BeforeEach
  void configurar() throws SQLException {
    migration("13").migrate();
    connection = DriverManager.getConnection(url);
    connection.setSchema(schema);
    final var metodo = UUID.randomUUID();
    executar(
        """
        INSERT INTO metodos_pagamento (id, tipo, instituicao_financeira_id, nome)
        SELECT ?, 'PIX', id, 'Pix' FROM instituicoes_financeiras WHERE nome = 'Nubank'
        """,
        metodo);
    executar(
        """
        INSERT INTO gastos (id, data, nome, valor, categoria, realizado, metodo_pagamento_id, tipo_metodo_pagamento)
        VALUES (?, DATE '2026-11-10', 'Mercado', 10, 'Casa', true, ?, 'PIX')
        """,
        UUID.randomUUID(),
        metodo);
    executar("INSERT INTO grupos_planejados (id, nome) VALUES (?, 'Contas')", UUID.randomUUID());
  }

  @AfterEach
  void limpar() throws SQLException {
    if (connection != null) {
      connection.close();
    }
    try (final var limpeza = DriverManager.getConnection(url);
        final var comando = limpeza.createStatement()) {
      comando.execute("DROP SCHEMA " + schema + " CASCADE");
    }
  }

  @Test
  void entregaOsDadosExistentesAoUsuarioLegadoEDeixaONomeDaInstituicaoUnicoPorUsuario()
      throws SQLException {
    migration(null).migrate();

    for (final var tabela :
        new String[] {
          "instituicoes_financeiras", "metodos_pagamento", "gastos", "grupos_planejados"
        }) {
      assertEquals(
          "0",
          consultar(
              "SELECT COUNT(*) FROM " + tabela + " WHERE dono_id <> '" + USUARIO_LEGADO + "'"));
      assertEquals(
          "legado",
          consultar(
              """
              SELECT DISTINCT u.provedor FROM %s t JOIN usuarios u ON u.id = t.dono_id
              """
                  .formatted(tabela)));
    }

    final var outro = UUID.randomUUID();
    executar(
        "INSERT INTO usuarios (id, provedor, sujeito, nome) VALUES (?, 'tailscale', 'outro@exemplo.com', 'Outro')",
        outro);
    executar(
        "INSERT INTO instituicoes_financeiras (id, nome, dono_id) VALUES (?, 'NUBANK', ?)",
        UUID.randomUUID(),
        outro);
    final var duplicada =
        assertThrows(
            SQLException.class,
            () ->
                executar(
                    "INSERT INTO instituicoes_financeiras (id, nome, dono_id) VALUES (?, 'nubank', ?)",
                    UUID.randomUUID(),
                    outro));
    assertEquals("23505", duplicada.getSQLState());

    final var semDono =
        assertThrows(
            SQLException.class,
            () ->
                executar(
                    "INSERT INTO grupos_planejados (id, nome) VALUES (?, 'Sem dono')",
                    UUID.randomUUID()));
    assertEquals("23502", semDono.getSQLState());

    final var consigoMesmo =
        assertThrows(
            SQLException.class,
            () ->
                executar(
                    "INSERT INTO compartilhamentos (dono_id, convidado_id, permissao) VALUES (?, ?, 'LEITURA')",
                    outro,
                    outro));
    assertEquals("23514", consigoMesmo.getSQLState());
  }

  private Flyway migration(String target) {
    final var config =
        Flyway.configure().dataSource(url, null, null).schemas(schema).defaultSchema(schema);
    if (target != null) {
      config.target(target);
    }
    return config.load();
  }

  private void executar(String sql, Object... parametros) throws SQLException {
    try (final var comando = connection.prepareStatement(sql)) {
      for (int indice = 0; indice < parametros.length; indice++) {
        comando.setObject(indice + 1, parametros[indice]);
      }
      comando.executeUpdate();
    }
  }

  private String consultar(String sql) throws SQLException {
    try (final var comando = connection.createStatement();
        final var resultado = comando.executeQuery(sql)) {
      resultado.next();
      return resultado.getString(1);
    }
  }
}
