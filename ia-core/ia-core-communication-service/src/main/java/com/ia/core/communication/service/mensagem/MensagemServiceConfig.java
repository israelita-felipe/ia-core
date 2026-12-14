package com.ia.core.communication.service.mensagem;

import com.ia.core.communication.model.mensagem.Mensagem;
import com.ia.core.communication.service.contatomensagem.ContatoMensagemMapper;
import com.ia.core.communication.service.contatomensagem.ContatoMensagemRepository;
import com.ia.core.communication.service.estrategia.EstrategiaEnvioFactory;
import com.ia.core.communication.service.grupocontato.GrupoContatoRepository;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import com.ia.core.communication.service.model.modelomensagem.dto.ProcessadorVariaveis;
import com.ia.core.communication.service.modelomensagem.ModeloMensagemRepository;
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
 * Configuração de injeção de dependência para MensagemService.
 * <p>
 * Centraliza todas as dependências necessárias para o funcionamento
 * do serviço de mensagens, incluindo repositórios, factory de estratégias,
 * processador de variáveis e serviços de segurança.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Getter
@Component
public class MensagemServiceConfig
    extends CrudSecuredBaseServiceConfig<Mensagem, MensagemDTO> {
    private final EstrategiaEnvioFactory estrategiaEnvioFactory;
    private final GrupoContatoRepository grupoContatoRepository;
    private final ContatoMensagemRepository contatoMensagemRepository;
    private final ModeloMensagemRepository modeloMensagemRepository;
    private final ProcessadorVariaveis processadorVariaveis;
    private final ContatoMensagemMapper contatoMensagemMapper;

    public MensagemServiceConfig(BaseEntityRepository<Mensagem> repository, Mapper<Mensagem, MensagemDTO> mapper, SearchRequestMapper searchRequestMapper, Translator translator, CoreAuthorizationManager authorizationManager, LogOperationService logOperationService, AuditSink auditSink, LgpdAuditHandler lgpdAuditHandler, AuditHandlerChain auditHandlerChain, ContextBuilder contextBuilder, List<IServiceValidator<MensagemDTO>> iServiceValidators, ApplicationEventPublisher eventPublisher, EstrategiaEnvioFactory estrategiaEnvioFactory, GrupoContatoRepository grupoContatoRepository, ContatoMensagemRepository contatoMensagemRepository, ModeloMensagemRepository modeloMensagemRepository, ProcessadorVariaveis processadorVariaveis, ContatoMensagemMapper contatoMensagemMapper) {
        super(repository, mapper, searchRequestMapper, translator, authorizationManager, logOperationService, auditSink, lgpdAuditHandler, auditHandlerChain, contextBuilder, iServiceValidators, eventPublisher);
        this.estrategiaEnvioFactory = estrategiaEnvioFactory;
        this.grupoContatoRepository = grupoContatoRepository;
        this.contatoMensagemRepository = contatoMensagemRepository;
        this.modeloMensagemRepository = modeloMensagemRepository;
        this.processadorVariaveis = processadorVariaveis;
        this.contatoMensagemMapper = contatoMensagemMapper;
    }
}