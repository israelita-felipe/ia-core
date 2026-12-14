package com.ia.core.communication.service.contatomensagem;

import com.ia.core.communication.model.contato.ContatoMensagem;
import com.ia.core.communication.service.model.contatomensagem.dto.ContatoMensagemDTO;
import com.ia.core.security.service.DefaultCrudSecuredBaseServiceConfig;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.log.operation.AuditSink;
import com.ia.core.security.service.lgpd.LgpdAuditHandler;
import com.ia.core.security.service.lgpd.AuditHandlerChain;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.IServiceValidator;
import lombok.Getter;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Configuração de injeção de dependência para ContatoMensagemService.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Getter
@Component
public class ContatoMensagemServiceConfig
    extends
    DefaultCrudSecuredBaseServiceConfig<ContatoMensagem, ContatoMensagemDTO> {


    /**
     * Construtor completo para configuração do serviço seguro.
     *
     * @param repository           repositório da entidade
     * @param mapper               mapeador entre entidade e DTO
     * @param searchRequestMapper  mapeador de requisição de busca
     * @param translator           tradutor para internacionalização
     * @param authorizationManager gerenciador de autorização
     * @param logOperationService  serviço de operação de log
     * @param auditSink            porta de escrita de auditoria (pode ser decorada com LGPD)
     * @param lgpdAuditHandler     handler LGPD para detecção de dados pessoais em DTOs
     * @param auditHandlerChain    cadeia de handlers de auditoria
     * @param contextBuilder       builder para criar contextos de auditoria
     * @param iServiceValidators   lista de validadores
     * @param eventPublisher       publicador de eventos de aplicação
     */
    public ContatoMensagemServiceConfig(BaseEntityRepository<ContatoMensagem> repository, Mapper<ContatoMensagem, ContatoMensagemDTO> mapper, SearchRequestMapper searchRequestMapper, Translator translator, CoreAuthorizationManager authorizationManager, LogOperationService logOperationService, AuditSink auditSink, LgpdAuditHandler lgpdAuditHandler, AuditHandlerChain auditHandlerChain, ContextBuilder contextBuilder, List<IServiceValidator<ContatoMensagemDTO>> iServiceValidators, ApplicationEventPublisher eventPublisher) {
        super(repository, mapper, searchRequestMapper, translator, authorizationManager, logOperationService, auditSink, lgpdAuditHandler, auditHandlerChain, contextBuilder, iServiceValidators, eventPublisher);
    }
}