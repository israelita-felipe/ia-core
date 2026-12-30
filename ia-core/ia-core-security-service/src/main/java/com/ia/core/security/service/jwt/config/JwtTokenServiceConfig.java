package com.ia.core.security.service.jwt.config;

import com.ia.core.security.model.jwt.JwtTokenRecord;
import com.ia.core.security.service.authentication.JwtCoreManager;
import com.ia.core.security.service.jwt.JwtTokenMapper;
import com.ia.core.security.service.jwt.JwtTokenRecordRepository;
import com.ia.core.security.service.jwt.JwtTokenRegistry;
import com.ia.core.security.service.jwt.JwtTokenRevocationService;
import com.ia.core.security.service.jwt.JwtTokenRotationService;
import com.ia.core.security.service.jwt.port.JwtTokenRecordRepositoryPort;
import com.ia.core.security.service.model.jwt.JwtTokenDTO;
import com.ia.core.security.service.CrudSecuredBaseService;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.lgpd.AuditHandlerChain;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.IServiceValidator;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Configuração do serviço de gerenciamento de tokens JWT.
 * <p>
 * Estende {@link CrudSecuredBaseService.CrudSecuredBaseServiceConfig} para
 * prover as dependências necessárias ao {@link
 * com.ia.core.security.service.jwt.JwtTokenManagementService}, seguindo o
 * mesmo padrão de {@code PrivilegeServiceConfig}. Todos os componentes
 * (repositório, mapper, validadores e serviços de segurança) são
 * obtidos via configuração, não injetados diretamente no serviço.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see CrudSecuredBaseService.CrudSecuredBaseServiceConfig
 * @see com.ia.core.security.service.jwt.JwtTokenManagementService
 */
@Component
public class JwtTokenServiceConfig
    extends CrudSecuredBaseService.CrudSecuredBaseServiceConfig<JwtTokenRecord, JwtTokenDTO> {

    private final JwtCoreManager jwtCoreManager;
    private final JwtTokenRegistry jwtTokenRegistry;
    private final JwtTokenRevocationService jwtTokenRevocationService;
    private final JwtTokenRotationService jwtTokenRotationService;

    /**
     * Construtor completo para configuração do serviço seguro de tokens.
     *
     * @param repository            porta de persistência de registros de token
     * @param mapper                mapeador entre entidade e DTO
     * @param searchRequestMapper   mapeador de requisição de busca
     * @param translator            tradutor para internacionalização
     * @param authorizationManager  gerenciador de autorização
     * @param logOperationService   serviço de operação de log
     * @param auditHandlerChain     cadeia de handlers de auditoria
     * @param contextBuilder        builder para criar contextos de auditoria
     * @param iServiceValidators    lista de validadores de serviço
     * @param eventPublisher        publicador de eventos de aplicação
     * @param jwtCoreManager        gerenciador JWT core
     * @param jwtTokenRegistry      registro de tokens JWT
     * @param jwtTokenRevocationService serviço de revogação
     * @param jwtTokenRotationService serviço de rotação
     */
    public JwtTokenServiceConfig(JwtTokenRecordRepositoryPort repository,
                                 JwtTokenMapper mapper,
                                 SearchRequestMapper searchRequestMapper,
                                 Translator translator,
                                 CoreAuthorizationManager authorizationManager,
                                 LogOperationService logOperationService,
                                 AuditHandlerChain auditHandlerChain,
                                 ContextBuilder contextBuilder,
                                 List<IServiceValidator<JwtTokenDTO>> iServiceValidators,
                                 ApplicationEventPublisher eventPublisher,
                                 JwtCoreManager jwtCoreManager,
                                 JwtTokenRegistry jwtTokenRegistry,
                                 JwtTokenRevocationService jwtTokenRevocationService,
                                 JwtTokenRotationService jwtTokenRotationService) {
        super(repository, mapper, searchRequestMapper, translator,
            authorizationManager, logOperationService, auditHandlerChain,
            contextBuilder, iServiceValidators, eventPublisher);
        this.jwtCoreManager = jwtCoreManager;
        this.jwtTokenRegistry = jwtTokenRegistry;
        this.jwtTokenRevocationService = jwtTokenRevocationService;
        this.jwtTokenRotationService = jwtTokenRotationService;
    }

    /**
     * Retorna a porta de repositório tipada como {@link JwtTokenRecordRepositoryPort}.
     *
     * @return porta de repositório de tokens JWT
     */
    @Override
    public JwtTokenRecordRepositoryPort getRepository() {
        return (JwtTokenRecordRepositoryPort) super.getRepository();
    }

    /**
     * Retorna o mapeador tipado como {@link JwtTokenMapper}.
     *
     * @return mapeador de tokens JWT
     */
    @Override
    public JwtTokenMapper getMapper() {
        return (JwtTokenMapper) super.getMapper();
    }

    /**
     * Retorna o gerenciador JWT core.
     *
     * @return gerenciador JWT
     */
    public JwtCoreManager getJwtCoreManager() {
        return jwtCoreManager;
    }

    /**
     * Retorna o registro de tokens JWT.
     *
     * @return registro de tokens
     */
    public JwtTokenRegistry getJwtTokenRegistry() {
        return jwtTokenRegistry;
    }

    /**
     * Retorna o serviço de revogação de tokens.
     *
     * @return serviço de revogação
     */
    public JwtTokenRevocationService getJwtTokenRevocationService() {
        return jwtTokenRevocationService;
    }

    /**
     * Retorna o serviço de rotação de tokens.
     *
     * @return serviço de rotação
     */
    public JwtTokenRotationService getJwtTokenRotationService() {
        return jwtTokenRotationService;
    }
}
