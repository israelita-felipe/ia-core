package com.ia.core.flyway.view.flywayexecution;

import com.ia.core.flyway.service.model.flywayexecution.dto.FlywayExecutionDTO;
import com.ia.core.flyway.service.model.flywayexecution.dto.FlywayMigrationResultDTO;
import com.ia.core.model.filter.SearchRequest;
import com.ia.core.resilience4j.annotation.Resilient;
import com.ia.core.resilience4j.profile.ResilienceProfile;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.view.client.DefaultBaseClient;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Cliente Feign para operacoes de FlywayExecution.
 * <p>
 * Define os endpoints disponíveis para o caso de uso de monitoramento de
 * execuções do Flyway. Fornece operacoes de consulta ao historico de migracoes
 * do banco de dados e operacoes de execucao de migrations.
 *
 * @author Israel Araújo
 * @see DefaultBaseClient
 * @since 1.0.0
 */
@FeignClient(name = FlywayExecutionClient.NOME,
    url = FlywayExecutionClient.URL)
/**
 * Cliente Feign da API de execução do Flyway.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface FlywayExecutionClient<T extends FlywayExecutionDTO<?>>
    extends DefaultBaseClient<T> {

    /**
     * Nome do cliente.
     */
    public static final String NOME = "flyway-execution";

    /**
     * URL do cliente.
     */
    public static final String URL = "${feign.host}/api/${api.version}/${feign.url.flyway-execution}";

    /**
     * Busca os elementos com paginacao conforme criterios de busca.
     *
     * @param request {@link SearchRequest} - validado automaticamente via @Valid
     * @return {@link Page} com status OK (200) e dados paginados
     */
    @PostMapping("/all-successful")
    @Resilient(ResilienceProfile.INTERNAL_SERVICE)
    public Page<T> findAllSuccessful(SearchRequestDTO request);

    /**
     * Busca os elementos com paginacao conforme criterios de busca.
     *
     * @param request {@link SearchRequest} - validado automaticamente via @Valid
     * @return {@link Page} com status OK (200) e dados paginados
     */
    @PostMapping("/all-failed")
    @Resilient(ResilienceProfile.INTERNAL_SERVICE)
    public Page<T> findAllFailed(SearchRequestDTO request);

    /**
     * Executa todas as migracoes pendentes do Flyway.
     *
     * @return resultado da migracao
     */
    @PostMapping("/migrate")
    @Resilient(ResilienceProfile.INTERNAL_SERVICE)
    FlywayMigrationResultDTO migrate();

    /**
     * Executa migracoes do Flyway para uma versao especifica.
     *
     * @param targetVersion versao alvo da migracao
     * @return resultado da migracao
     */
    @PostMapping("/migrate-to")
    @Resilient(ResilienceProfile.INTERNAL_SERVICE)
    FlywayMigrationResultDTO migrateToVersion(@RequestParam("version") String targetVersion);

    /**
     * Repara o schema history do Flyway.
     *
     * @return resultado do reparo
     */
    @PostMapping("/repair")
    @Resilient(ResilienceProfile.INTERNAL_SERVICE)
    FlywayMigrationResultDTO repair();

    /**
     * Cria um baseline no Flyway.
     *
     * @param version versao do baseline
     * @param description descricao do baseline
     * @return resultado da operacao
     */
    @PostMapping("/baseline")
    @Resilient(ResilienceProfile.INTERNAL_SERVICE)
    FlywayMigrationResultDTO baseline(@RequestParam String version,
        @RequestParam String description);

    /**
     * Valida o estado do Flyway.
     *
     * @return resultado da validacao
     */
    @PostMapping("/validate")
    @Resilient(ResilienceProfile.INTERNAL_SERVICE)
    FlywayMigrationResultDTO validate();

    /**
     * Limpa os objetos do schema gerenciados pelo Flyway.
     *
     * @return resultado da limpeza
     */
    @PostMapping("/clean")
    @Resilient(ResilienceProfile.INTERNAL_SERVICE)
    FlywayMigrationResultDTO clean();
}
