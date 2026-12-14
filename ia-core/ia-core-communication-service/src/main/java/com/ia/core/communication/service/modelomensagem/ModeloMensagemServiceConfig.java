package com.ia.core.communication.service.modelomensagem;

import com.ia.core.communication.model.mensagem.ModeloMensagem;
import com.ia.core.communication.service.contatomensagem.ContatoMensagemMapper;
import com.ia.core.communication.service.contatomensagem.ContatoMensagemRepository;
import com.ia.core.communication.service.mensagem.MensagemService;
import com.ia.core.communication.service.model.modelomensagem.dto.ModeloMensagemDTO;
import com.ia.core.communication.service.model.modelomensagem.dto.ProcessadorVariaveis;
import com.ia.core.security.service.CrudSecuredBaseService.CrudSecuredBaseServiceConfig;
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
 * Configuração de injeção de dependência para ModeloMensagemService.
 * <p>
 * Centraliza todas as dependências necessárias para o funcionamento
 * do serviço de modelos de mensagem, incluindo repositórios, processador
 * de variáveis e serviços de segurança.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Getter
@Component
public class ModeloMensagemServiceConfig
    extends
    CrudSecuredBaseServiceConfig<ModeloMensagem, ModeloMensagemDTO> {

    private final MensagemService mensagemService;
    private final ContatoMensagemRepository contatoMensagemRepository;
    private final ProcessadorVariaveis processadorVariaveis;
    private final ContatoMensagemMapper contatoMensagemMapper;

    public ModeloMensagemServiceConfig(BaseEntityRepository<ModeloMensagem> repository, Mapper<ModeloMensagem, ModeloMensagemDTO> mapper, SearchRequestMapper searchRequestMapper, Translator translator, CoreAuthorizationManager authorizationManager, LogOperationService logOperationService, AuditSink auditSink, LgpdAuditHandler lgpdAuditHandler, AuditHandlerChain auditHandlerChain, ContextBuilder contextBuilder, List<IServiceValidator<ModeloMensagemDTO>> iServiceValidators, ApplicationEventPublisher eventPublisher, MensagemService mensagemService, ContatoMensagemRepository contatoMensagemRepository, ProcessadorVariaveis processadorVariaveis, ContatoMensagemMapper contatoMensagemMapper) {
        super(repository, mapper, searchRequestMapper, translator, authorizationManager, logOperationService, auditSink, lgpdAuditHandler, auditHandlerChain, contextBuilder, iServiceValidators, eventPublisher);
        this.mensagemService = mensagemService;
        this.contatoMensagemRepository = contatoMensagemRepository;
        this.processadorVariaveis = processadorVariaveis;
        this.contatoMensagemMapper = contatoMensagemMapper;
    }
}