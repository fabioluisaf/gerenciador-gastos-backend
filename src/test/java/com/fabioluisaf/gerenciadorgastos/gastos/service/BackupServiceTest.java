package com.fabioluisaf.gerenciadorgastos.gastos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.fabioluisaf.gerenciadorgastos.contas.acesso.ContaAtual;
import com.fabioluisaf.gerenciadorgastos.contas.acesso.ContextoConta;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.zip.ZipInputStream;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BackupServiceTest {

  private static final UUID DONO = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
  private static final UUID OUTRO = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");
  private static final UUID GRUPO_DONO = UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccccc");
  private static final UUID GRUPO_OUTRO = UUID.fromString("dddddddd-dddd-dddd-dddd-dddddddddddd");

  private JdbcDataSource dataSource;
  private ContextoConta contexto;

  @BeforeEach
  void configurar() throws SQLException {
    dataSource = new JdbcDataSource();
    dataSource.setURL("jdbc:h2:mem:backup_" + System.nanoTime() + ";DB_CLOSE_DELAY=-1");
    try (final var conexao = dataSource.getConnection();
        final var comando = conexao.createStatement()) {
      comando.execute("CREATE TABLE flyway_schema_history (versao VARCHAR(10))");
      comando.execute("INSERT INTO flyway_schema_history VALUES ('1')");
      comando.execute("CREATE TABLE usuarios (id UUID, nome VARCHAR(100))");
      comando.execute("INSERT INTO usuarios VALUES ('" + DONO + "', 'Dono')");
      comando.execute(
          "CREATE TABLE instituicoes (nome VARCHAR(100), icone VARBINARY(10), dono_id UUID)");
      comando.execute(
          "INSERT INTO instituicoes VALUES ('Banco, \"Inter\"', X'0102', '" + DONO + "')");
      comando.execute(
          "INSERT INTO instituicoes VALUES ('Linha' || CHAR(10) || 'nova', NULL, '" + DONO + "')");
      comando.execute("INSERT INTO instituicoes VALUES ('Outro banco', NULL, '" + OUTRO + "')");
      comando.execute(
          "CREATE TABLE gastos (nome VARCHAR(100), valor DECIMAL(10, 2), dono_id UUID)");
      comando.execute("INSERT INTO gastos VALUES ('Mercado', 10.50, '" + DONO + "')");
      comando.execute("INSERT INTO gastos VALUES ('Farmacia', 20.00, '" + OUTRO + "')");
      comando.execute("CREATE TABLE grupos_planejados (id UUID, dono_id UUID)");
      comando.execute(
          "INSERT INTO grupos_planejados VALUES ('" + GRUPO_DONO + "', '" + DONO + "')");
      comando.execute(
          "INSERT INTO grupos_planejados VALUES ('" + GRUPO_OUTRO + "', '" + OUTRO + "')");
      comando.execute(
          "CREATE TABLE itens_grupos_planejados (grupo_planejado_id UUID, nome VARCHAR(100))");
      comando.execute("INSERT INTO itens_grupos_planejados VALUES ('" + GRUPO_DONO + "', 'Luz')");
      comando.execute("INSERT INTO itens_grupos_planejados VALUES ('" + GRUPO_OUTRO + "', 'Agua')");
    }
    contexto = mock(ContextoConta.class);
    when(contexto.exigir()).thenReturn(ContaAtual.propria(DONO));
  }

  @Test
  void geraUmCsvPorTabelaComApenasOsDadosDaContaAtual() throws IOException {
    final var arquivos = descompactar(new BackupService(dataSource, contexto).gerar());
    final var icone = Base64.getEncoder().encodeToString(new byte[] {1, 2});

    assertEquals(4, arquivos.size());
    assertEquals(
        "nome,valor,dono_id\r\nMercado,10.50," + DONO + "\r\n", arquivos.get("gastos.csv"));
    assertEquals(
        "nome,icone,dono_id\r\n\"Banco, \"\"Inter\"\"\","
            + icone
            + ","
            + DONO
            + "\r\n\"Linha\nnova\",,"
            + DONO
            + "\r\n",
        arquivos.get("instituicoes.csv"));
    assertEquals(
        "id,dono_id\r\n" + GRUPO_DONO + "," + DONO + "\r\n", arquivos.get("grupos_planejados.csv"));
    assertEquals(
        "grupo_planejado_id,nome\r\n" + GRUPO_DONO + ",Luz\r\n",
        arquivos.get("itens_grupos_planejados.csv"));
  }

  private static Map<String, String> descompactar(byte[] conteudo) throws IOException {
    final var arquivos = new LinkedHashMap<String, String>();
    try (final var zip =
        new ZipInputStream(new ByteArrayInputStream(conteudo), StandardCharsets.UTF_8)) {
      for (var entrada = zip.getNextEntry(); entrada != null; entrada = zip.getNextEntry()) {
        arquivos.put(entrada.getName(), new String(zip.readAllBytes(), StandardCharsets.UTF_8));
      }
    }
    return arquivos;
  }
}
