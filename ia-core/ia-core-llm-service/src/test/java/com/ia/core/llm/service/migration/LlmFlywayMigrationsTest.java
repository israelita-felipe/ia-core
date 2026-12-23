package com.ia.core.llm.service.migration;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Executa todas as migrations Flyway do módulo LLM em HSQLDB em memória
 * (sintaxe PostgreSQL) e valida o schema resultante, incluindo as tabelas
 * removidas.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("Migrations Flyway do módulo LLM")
class LlmFlywayMigrationsTest {

  private static final String URL =
      "jdbc:hsqldb:mem:llm_migrations;sql.syntax_pgs=true;DB_CLOSE_DELAY=-1";

  @Test
  @DisplayName("aplica todas as migrations e remove as tabelas legadas")
  void deveAplicarMigrationsERemoverTabelasLegadas() throws Exception {
    DataSource dataSource = new DriverManagerDataSource(URL, "SA", "");
    Flyway flyway = Flyway.configure()
        .dataSource(dataSource)
        .locations("filesystem:src/main/resources/db/migrations/hsqldb")
        // Os arquivos usam VLLM<timestamp>; o Flyway 12 não reconhece versões
        // iniciadas por letra, então o teste usa o prefixo VLLM para exercitar
        // o SQL. A compatibilidade do prefixo real (V) fica registrada como
        // achado no relatório da change.
        .sqlMigrationPrefix("VLLM")
        .validateMigrationNaming(true)
        .load();

    flyway.migrate();

    try (Connection connection = dataSource.getConnection()) {
      for (String tabela : new String[]{
          "LLM_TEMPLATE", "LLM_TEMPLATE_PARAMETER", "LLM_PROMPT", "LLM_FERRAMENTA",
          "LLM_AGENTE_FERRAMENTA", "LLM_SKILL_FERRAMENTA", "LLM_CONTEXTO_CONVERSAO"}) {
        assertThat(existe(connection, tabela))
            .as("tabela legada %s deve ter sido removida", tabela)
            .isFalse();
      }
      for (String tabela : new String[]{"LLM_AGENTE", "LLM_SKILL", "LLM_AI_INTERACTION_LOG"}) {
        assertThat(existe(connection, tabela))
            .as("tabela %s deve permanecer", tabela)
            .isTrue();
      }
      assertThat(existe(connection, "LLM_SESSION"))
          .as("tabela da entidade LlmSession deve existir")
          .isTrue();
    }
  }

  private static boolean existe(Connection connection, String tabela) throws Exception {
    try (Statement statement = connection.createStatement();
         ResultSet rs = statement.executeQuery(
             "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = '"
                 + tabela + "'")) {
      rs.next();
      return rs.getInt(1) > 0;
    }
  }
}
