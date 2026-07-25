package com.ia.core.flyway.service.flywayexecution;

import com.ia.core.flyway.model.FlywayExecution;
import com.ia.core.flyway.service.configuracao.FlywayConfiguration;
import com.ia.core.flyway.service.model.flywayexecution.dto.FlywayExecutionDTO;
import com.ia.core.security.service.CrudSecuredBaseService.CrudSecuredBaseServiceConfig;
import com.ia.core.security.service.SecurityContextService;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.model.authorization.CoreSecurityAuthorizationManager;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.IServiceValidator;
import lombok.Getter;
import org.flywaydb.core.Flyway;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Configuração de injeção de dependência para FlywayExecutionService.
 * <p>
 * Extende DefaultSecuredBaseServiceConfig para seguir os padrões do ia-core.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Getter
@Component
public class FlywayExecutionServiceConfig<T extends FlywayExecution, D extends FlywayExecutionDTO<T>>
    extends
    CrudSecuredBaseServiceConfig<T, D> {

    @Getter
    private final FlywayConfiguration flywayConfiguration;

    /**
     * @param repository             repositório da entidade
     * @param mapper                 mapper para conversão DTO
     * @param searchRequestMapper    mapeador de requisições de busca
     * @param translator             tradutor para internacionalização
     * @param authorizationManager   gerenciador de autorização
     * @param securityContextService contexto de segurança
     * @param logOperationService    serviço de operações de log
     * @param validators             lista de validadores
     * @param eventPublisher         publicador de eventos
     */
    public FlywayExecutionServiceConfig(BaseEntityRepository<T> repository,
                                        FlywayExecutionMapper<T, D> mapper,
                                        SearchRequestMapper searchRequestMapper,
                                        Translator translator,
                                        CoreSecurityAuthorizationManager authorizationManager,
                                        SecurityContextService securityContextService,
                                        LogOperationService logOperationService,
                                        List<IServiceValidator<D>> validators,
                                        ApplicationEventPublisher eventPublisher, FlywayConfiguration flywayConfiguration) {
        super(repository, mapper, searchRequestMapper, translator,
            authorizationManager, securityContextService, logOperationService,
            validators, eventPublisher);
        this.flywayConfiguration = flywayConfiguration;
    }

    public Flyway getFlyway() {
        flywayConfiguration.refresh();
        return new Flyway(flywayConfiguration);
    }
}
