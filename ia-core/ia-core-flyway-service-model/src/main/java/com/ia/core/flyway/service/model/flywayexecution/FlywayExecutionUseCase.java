package com.ia.core.flyway.service.model.flywayexecution;

import com.ia.core.flyway.model.FlywayExecution;
import com.ia.core.flyway.service.model.flywayexecution.dto.FlywayExecutionDTO;
import com.ia.core.flyway.service.model.flywayexecution.dto.FlywayMigrationResultDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.usecase.CrudUseCase;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

/**
 * Interface de Use Case para FlywayExecution.
 * <p>
 * Define as operações específicas do domínio de execuções de migrations do
 * Flyway. Como a tabela flyway_schema_history é gerenciada automaticamente pelo
 * Flyway, esta interface fornece apenas operações de leitura.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface FlywayExecutionUseCase<T extends FlywayExecution, D extends FlywayExecutionDTO<T>> extends CrudUseCase<D> {

  /**
   * O histórico do Flyway é somente leitura: a operação de save não é
   * suportada.
   *
   * @param toSave dados a serem salvos
   * @return nunca retorna
   */
  @Override
  default D save(D toSave) {
    throw new UnsupportedOperationException("FlywayExecution é somente leitura");
  }

  /**
   * O histórico do Flyway é somente leitura: a operação de delete não é
   * suportada.
   *
   * @param id identificador do registro
   */
  @Override
  default void delete(Long id) {
    throw new UnsupportedOperationException("FlywayExecution é somente leitura");
  }

  /**
   * Lista apenas as execuções bem-sucedidas.
   *
   * @return lista de execuções bem-sucedidas
   */
  Page<D> listSuccessful(SearchRequestDTO request);

  /**
   * Lista apenas as execuções falhadas.
   *
   * @return lista de execuções falhadas
   */
  Page<D> listFailed(SearchRequestDTO request);

  // =========================================================================
  // Operacoes de execucao do Flyway
  // =========================================================================

  /**
   * Executa todas as migracoes pendentes do Flyway.
   *
   * <p>Aplica todas as migrations pendentes que ainda nao foram executadas
   * no banco de dados.</p>
   *
   * <p><strong>Idempotencia:</strong> Implementacoes devem verificar o estado
   * antes de executar (via {@code Flyway.info().pending()}). Se nao houver
   * migracoes pendentes, a operacao nao deve ser executada novamente e deve
   * retornar um resultado indicando que o estado ja esta atualizado.</p>
   *
   * @return resultado da operacao com sucesso/erro e quantidade de migrations
   *         aplicadas
   */
  @Transactional
  FlywayMigrationResultDTO migrate();

  /**
   * Executa migracoes ate uma versao especifica.
   *
   * <p>Aplica todas as migrations pendentes ate a versao alvo informada.
   * Utl para migracoes direcionadas ou reexecucao parcial.
   *
   * @param targetVersion versao alvo das migracoes (ex: "1.5.0")
   * @return resultado da operacao com sucesso/erro e quantidade de migrations
   *         aplicadas
   */
  FlywayMigrationResultDTO migrateToVersion(String targetVersion);

  /**
   * Repara o schema history do Flyway.
   *
   * <p>Remove entradas com falha, ajusta checksums e corrige o estado do
   * flyway_schema_history. le em conta migracoes com problema.
   *
   * @return resultado da operacao com sucesso/erro
   */
  FlywayMigrationResultDTO repair();

  /**
   * Marca o estado atual do banco como baseline.
   *
   * <p>Util para inicializar o Flyway em bancos ja existentes, marcando a
   * situacao atual como baseline e permitindo que migrations futuras sejam
   * aplicadas.
   *
   * @param version     versao do baseline
   * @param description descricao do baseline
   * @return resultado da operacao com sucesso/erro
   */
  FlywayMigrationResultDTO baseline(String version, String description);

  /**
   * Valida o state do Flyway.
   *
   * <p>Verifica se todas as migrations aplicadas tem checksums validos e se
   * não ha conflitos. .
   *
   * @return resultado da operacao com sucesso/erro
   */
  FlywayMigrationResultDTO validate();

  /**
   * Limpa todos os objetos gerenciados pelo Flyway do schema.
   *
   * <p>Remove todas as tabelas, views, procedimentos e outros objetos do
   * schema gerenciado pelo Flyway.</p>
   *
   * <p><strong>Operacao perigosa e nao reversivel!</strong></p>
   *
   * <p><strong>Protecao contra execucao duplicada/acidental:</strong>
   * Implementacoes devem verificar o estado do schema antes de executar
   * (via {@code Flyway.info().all()} ou similar). Se o schema ja estiver
   * vazio/limpo, a operacao nao deve ser executada novamente. Deve-se
   * evitar execucoes duplicadas ou acidentais desta operacao destrutiva.</p>
   *
   * @return resultado da operacao com sucesso/erro
   */
  @Transactional
  FlywayMigrationResultDTO clean();


  /**
   * @param request busca
   * @return execuções bem-sucedidas
   */
  org.springframework.data.domain.Page<D> findAllSuccessful(
      com.ia.core.service.dto.request.SearchRequestDTO request);

  /**
   * @param request busca
   * @return execuções com falha
   */
  org.springframework.data.domain.Page<D> findAllFailed(
      com.ia.core.service.dto.request.SearchRequestDTO request);
}
