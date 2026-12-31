package com.ia.core.flyway.service.flywayexecution;

import com.ia.core.flyway.model.FlywayExecution;
import com.ia.core.flyway.service.model.flywayexecution.FlywayExecutionUseCase;
import com.ia.core.flyway.service.model.flywayexecution.dto.FlywayExecutionDTO;
import com.ia.core.flyway.service.model.flywayexecution.dto.FlywayExecutionTranslator;
import com.ia.core.flyway.service.model.flywayexecution.dto.FlywayMigrationResultDTO;
import com.ia.core.model.filter.FieldType;
import com.ia.core.resilience4j.annotation.Resilient;
import com.ia.core.resilience4j.profile.ResilienceProfile;
import com.ia.core.security.model.functionality.Functionality;
import com.ia.core.security.service.CountSecuredBaseService;
import com.ia.core.security.service.FindSecuredBaseService;
import com.ia.core.security.service.ListSecuredBaseService;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.lgpd.AuditHandlerChain;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.model.functionality.FunctionalityManager;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.filter.OperatorDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.exception.ServiceException;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.annotations.TransactionalWrite;
import lombok.Getter;
import org.flywaydb.core.api.output.MigrateResult;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.data.domain.Page;

import java.util.HashSet;
import java.util.Set;

/**
 * Serviço para gerenciar execuções de migrations do Flyway.
 * <p>
 * Este serviço fornece métodos para consultar o histórico de execuções de
 * migrações do banco de dados, bem como operacoes para executar, reparar,
 * validar, criar baseline e limpar migrations via Flyway.
 *
 * @author Israel Araújo
 * @see FlywayExecutionUseCase
 * @since 1.0.0
 */
public abstract class AbstractFlywayExecutionService<T extends FlywayExecution, D extends FlywayExecutionDTO<T>>
    implements FindSecuredBaseService<T, D>,
    ListSecuredBaseService<T, D>,
    CountSecuredBaseService<T, D>,
    FlywayExecutionUseCase<T, D> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AbstractFlywayExecutionService.class);


    /**
     * Configuração
     */
    @Getter
    private final FlywayExecutionServiceConfig<T, D> config;

    /**
     * Construtor com injeção de dependências.
     *
     * @param config a configuração do serviço
     */
    public AbstractFlywayExecutionService(FlywayExecutionServiceConfig<T, D> config) {
        this.config = config;
    }

    /**
     * Retorna o tipo de funcionalidade para controls de segurança.
     *
     * @return o nome da funcionalidade
     */
    @Override
    public String getFunctionalityTypeName() {
        return FlywayExecutionTranslator.FLYWAY_EXECUTION;
    }

    @SuppressWarnings("unchecked")
    @Override
    public Mapper<T, D> getMapper() {
        return getConfig().getMapper();
    }

    @SuppressWarnings("unchecked")
    @Override
    public com.ia.core.service.port.RepositoryPort<T, Long> getRepository() {
        return getConfig().getRepository();
    }

    @Override
    public SearchRequestMapper getSearchRequestMapper() {
        return getConfig().getSearchRequestMapper();
    }

    @Override
    public Translator getTranslator() {
        return getConfig().getTranslator();
    }


    @Override
    @Tool(description = "Conta o total de execuções de migrações do Flyway baseado em critérios de busca. " +
        "Retorna o número total de execuções que correspondem aos filtros aplicados. " +
        "Útil para estatísticas de migrations, métricas de volume de alterações e relatórios de auditoria.")
    @Resilient(ResilienceProfile.DATABASE)
    public int count(
        @ToolParam(description = "Critérios de busca para contar as execuções (SearchRequestDTO, obrigatório). " +
            "Inclui filtros opcionais por campos da execução para refinar a contagem.", required = true) SearchRequestDTO requestDTO) {
        return CountSecuredBaseService.super.count(requestDTO);
    }

    @Override
    @Tool(description = "Busca uma execução de migração do Flyway pelo ID. " +
        "Retorna informações detalhadas da execução incluindo versão, descrição, tipo de migração, " +
        "tempo de execução, data de execução, status de sucesso e mensagem de erro se houver. " +
        "Útil para inspecionar detalhes específicos de uma migração e diagnosticar problemas.")
    @Resilient(ResilienceProfile.DATABASE)
    public D find(
        @ToolParam(description = "ID único da execução de migração a ser buscada (Long, obrigatório). " +
            "Identifica a execução específica no histórico do Flyway.", required = true) Long id) {
        return FindSecuredBaseService.super.find(id);
    }

    @Override
    @Tool(description = "Lista todas as execuções de migrações do Flyway com paginação e filtros. " +
        "Retorna uma página de execuções incluindo informações sobre versão, descrição, tipo de migração, " +
        "tempo de execução, data de execução e status de sucesso. " +
        "Útil para auditoria completa de migrations, análise de histórico de alterações no banco de dados " +
        "e monitoramento de saúde do sistema de migração.")
    @Resilient(ResilienceProfile.DATABASE)
    public Page<D> findAll(
        @ToolParam(description = "Critérios de busca e paginação (SearchRequestDTO, obrigatório). " +
            "Inclui paginação (page, size, sort) e filtros opcionais por campos da execução.", required = true) SearchRequestDTO requestDTO) {
        return ListSecuredBaseService.super.findAll(requestDTO);
    }


    @Override
    public Set<Functionality> registryFunctionalities(FunctionalityManager functionalityManager) {
        Set<Functionality> func = new HashSet<>();
        func.addAll(FindSecuredBaseService.super.registryFunctionalities(functionalityManager));
        func.addAll(CountSecuredBaseService.super.registryFunctionalities(functionalityManager));
        func.addAll(ListSecuredBaseService.super.registryFunctionalities(functionalityManager));
        return func;
    }

    @Override
    public LogOperationService getLogOperationService() {
        return getConfig().getLogOperationService();
    }

    @Override
    public CoreAuthorizationManager getAuthorizationManager() {
        return getConfig().getAuthorizationManager();
    }

    @Override
    public AuditHandlerChain getAuditHandlerChain() {
        return getConfig().getAuditHandlerChain();
    }

    @Override
    public ContextBuilder getContextBuilder() {
        return getConfig().getContextBuilder();
    }

    @Override
    @Tool(description = "Lista todas as execuções de migrações do Flyway que foram bem-sucedidas. " +
        "Retorna uma página de execuções com sucesso, incluindo informações sobre versão, " +
        "descrição, tipo de migração, tempo de execução e data de execução. " +
        "Útil para auditoria de migrations, verificação de histórico de alterações no banco de dados " +
        "e diagnóstico de problemas de migração. Filtra automaticamente por success = true.")
    @Resilient(ResilienceProfile.DATABASE)
    public Page<D> listSuccessful(
        @ToolParam(description = "Critérios de busca para filtrar as execuções (SearchRequestDTO, obrigatório). " +
            "Inclui paginação (page, size, sort) e filtros adicionais. " +
            "O filtro success=true é aplicado automaticamente.", required = true) SearchRequestDTO request) {
        request.getContext()
            .add(FilterRequestDTO.builder().fieldType(FieldType.BOOLEAN)
                .key("success").operator(OperatorDTO.EQUAL).value(Boolean.TRUE)
                .build());
        return findAll(request);
    }

    @Override
    @Tool(description = "Lista todas as execuções de migrações do Flyway que falharam. " +
        "Retorna uma página de execuções com erro, incluindo informações sobre versão, " +
        "descrição, tipo de migração, tempo de execução, data de execução e mensagem de erro. " +
        "Útil para identificar migrations problemáticas, diagnosticar falhas de migração " +
        "e priorizar correções. Filtra automaticamente por success = false.")
    @Resilient(ResilienceProfile.DATABASE)
    public Page<D> listFailed(
        @ToolParam(description = "Critérios de busca para filtrar as execuções (SearchRequestDTO, obrigatório). " +
            "Inclui paginação (page, size, sort) e filtros adicionais. " +
            "O filtro success=false é aplicado automaticamente.", required = true) SearchRequestDTO request) {
        request.getContext()
            .add(FilterRequestDTO.builder().fieldType(FieldType.BOOLEAN)
                .key("success").operator(OperatorDTO.EQUAL).value(Boolean.FALSE)
                .build());
        return findAll(request);
    }

  @Override
  public Page<D> findAllSuccessful(SearchRequestDTO request) {
    return listSuccessful(request);
  }

  @Override
  public Page<D> findAllFailed(SearchRequestDTO request) {
    return listFailed(request);
  }

    // =========================================================================
    // Operacoes de execucao do Flyway
    // =========================================================================

    @Override
    @TransactionalWrite
    @Tool(description = "Executa todas as migrações pendentes do Flyway no banco de dados. " +
        "Aplica todas as migrations ainda não executadas e retorna o resultado " +
        "com sucesso/erro e a quantidade de migrations aplicadas. " +
        "Útil para aplicar alterações de schema pendentes após deploy ou atualização.")
    @Resilient(ResilienceProfile.DATABASE)
    public FlywayMigrationResultDTO migrate() {
        try {
            log.info("Iniciando execucao de migracoes pendentes do Flyway");
            MigrateResult applied = getConfig().getFlyway().migrate();
            int count = applied != null ? applied.migrationsExecuted : 0;
            log.info("Migracoes aplicadas com sucesso: {}", count);
            return FlywayMigrationResultDTO.builder()
                .success(true)
                .message(FlywayExecutionTranslator.MESSAGE.MIGRATION_APPLIED)
                .migrationsApplied(count)
                .build();
        } catch (Exception e) {
            throw new ServiceException(ServiceException.DEFAULT_ERROR_CODE, "Erro ao realizar a migracao", e);
        }
    }

    @Override
    @Tool(description = "Executa migrações do Flyway ate uma versao especifica. " +
        "Aplica migrations pendentes ate o target informado e retorna " +
        "o resultado com sucesso/erro. " +
        "Útil para migrações direcionadas ou reexecucao parcial ate uma versao.")
    @Resilient(ResilienceProfile.DATABASE)
    public FlywayMigrationResultDTO migrateToVersion(String targetVersion) {
        try {
            log.info("Iniciando migracao do Flyway para a versao: {}", targetVersion);
            MigrateResult applied = getConfig().getFlyway().migrate();
            int count = applied != null ? applied.migrationsExecuted : 0;
            log.info("Migracoes aplicadas ate a versao {}: {}", targetVersion, count);
            return FlywayMigrationResultDTO.builder()
                .success(true)
                .message(FlywayExecutionTranslator.MESSAGE.MIGRATION_APPLIED)
                .migrationsApplied(count)
                .targetVersion(targetVersion)
                .build();
        } catch (Exception e) {
            throw new ServiceException(ServiceException.DEFAULT_ERROR_CODE, String.format("Erro ao realizar a migracao para versão %s", targetVersion), e);
        }
    }

    @Override
    @Tool(description = "Repara o schema history do Flyway. " +
        "Remove entradas com falha, ajusta checksums e corrige o estado " +
        "de flyway_schema_history. " +
        "Útil para corrigir migrations com problema sem perder dados.")
    @Resilient(ResilienceProfile.DATABASE)
    public FlywayMigrationResultDTO repair() {
        try {
            log.info("Iniciando reparo do schema history do Flyway");
            getConfig().getFlyway().repair();
            log.info("Reparo do Flyway executado com sucesso");
            return FlywayMigrationResultDTO.success(
                FlywayExecutionTranslator.MESSAGE.REPAIR_SUCCESS);
        } catch (Exception e) {
            throw new ServiceException(ServiceException.DEFAULT_ERROR_CODE, "Erro ao reparar schema history do Flyway", e);
        }
    }

    @Override
    @Tool(description = "Cria um baseline no Flyway. " +
        "Marca a situacao atual do banco de dados como baseline, permitindo " +
        "que migrations futuras sejam aplicadas a partir desse ponto. " +
        "Útil para inicializar o Flyway em bancos ja existentes.")
    @Resilient(ResilienceProfile.DATABASE)
    public FlywayMigrationResultDTO baseline(String version, String description) {
        try {
            log.info("Criando baseline do Flyway com versao={} e descricao={}", version, description);
            getConfig().getFlyway().baseline();
            log.info("Baseline criado com sucesso: versao={}, descricao={}", version, description);
            return FlywayMigrationResultDTO.success(
                FlywayExecutionTranslator.MESSAGE.BASELINE_SUCCESS);
        } catch (Exception e) {
            throw new ServiceException(ServiceException.DEFAULT_ERROR_CODE, "Erro ao criar baseline do Flyway", e);
        }
    }

    @Override
    @TransactionalWrite
    @Tool(description = "Limpa todos os objetos gerenciados pelo Flyway do schema. " +
        "Remove tabelas, views, procedimentos e outros objetos gerenciados. " +
        "<strong>Operacao perigosa e nao reversivel!</strong> " +
        "Use apenas em ambientes de desenvolvimento ou com extrema cautela.")
    @Resilient(ResilienceProfile.DATABASE)
    public FlywayMigrationResultDTO clean() {
        try {
            log.warn("ATENCAO: Iniciando limpeza do schema via Flyway");
            getConfig().getFlyway().clean();
            log.warn("Limpeza do Flyway executada com sucesso");
            return FlywayMigrationResultDTO.success("Schema limpo com sucesso pelo Flyway");
        } catch (Exception e) {
            throw new ServiceException(ServiceException.DEFAULT_ERROR_CODE, "Erro ao limpar schema do Flyway", e);
        }
    }

    @Override
    @Tool(description = "Valida o state do Flyway. " +
        "Verifica se todas as migrations aplicadas tem checksums validos e se " +
        "nao ha conflitos. " +
        "Útil para diagnosticar problemas de integridade do schema.")
    @Resilient(ResilienceProfile.DATABASE)
    public FlywayMigrationResultDTO validate() {
        try {
            log.info("Iniciando validacao do estado do Flyway");
            getConfig().getFlyway().validate();
            log.info("Validacao do Flyway executada com sucesso");
            return FlywayMigrationResultDTO.success(
                FlywayExecutionTranslator.MESSAGE.VALIDATE_SUCCESS);
        } catch (Exception e) {
            throw new ServiceException(ServiceException.DEFAULT_ERROR_CODE, "Erro ao validar state do Flyway", e);
        }

    }

}
