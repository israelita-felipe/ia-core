package com.ia.core.security.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.security.service.authorization.HasAuthorizationManager;
import com.ia.core.security.service.lgpd.AuditContext;
import com.ia.core.security.service.lgpd.AuditHandlerChain;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.model.functionality.HasFunctionality;
import com.ia.core.service.BaseService;
import com.ia.core.service.dto.DTO;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;

/**
 * Interface base para serviços seguros com controle de autorização e contexto.
 * <p>
 * Esta interface estende {@link BaseService} adicionando funcionalidades de
 * segurança, autorização e gerenciamento de contexto. Serviços que implementam
 * esta interface possuem controle de acesso baseado em funcionalidades,
 * contextos de autorização e permissões granulares.
 * <p>
 * Principais responsabilidades:
 * <ul>
 *   <li>Gerenciamento de funcionalidades do sistema</li>
 *   <li>Controle de contexto de autorização</li>
 *   <li>Registro de operações e auditoria</li>
 *   <li>Gerenciamento de autorizações</li>
 * </ul>
 *
 * @param <T> tipo da entidade que estende {@link BaseEntity}
 * @param <D> tipo do DTO que estende {@link DTO}
 * @author Israel Araújo
 * @see BaseService
 * @see HasFunctionality
 * @see HasLogOperation
 * @see HasAuthorizationManager
 * @since 1.0.0
 */
public interface BaseSecuredService<T extends Serializable, D extends DTO<?>>
    extends BaseService<T, D>, HasFunctionality, HasLogOperation,
    HasAuthorizationManager {
    /**
     * Logger da interface para registro de eventos internos e depuração.
     */
    final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(BaseSecuredService.class);

    /**
     * Obtém a cadeia de handlers de auditoria (LogOperation + LGPD).
     *
     * @return {@link AuditHandlerChain}
     */
    AuditHandlerChain getAuditHandlerChain();

    /**
     * Obtém o builder configurado (protótipo) para criar contextos de auditoria.
     *
     * @return {@link ContextBuilder}
     */
    ContextBuilder getContextBuilder();

    /**
     * Cria um builder novo e limpo para um único contexto de auditoria,
     * copiando a configuração do builder do serviço (ex.: {@link
     * com.ia.core.security.service.log.operation.UserDetailsConsumer}).
     * Quando o serviço não possui builder configurado, usa
     * {@link ContextBuilder#create()}.
     *
     * @return builder novo para um contexto
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    default ContextBuilder<Serializable> newContextBuilder() {
        ContextBuilder configured = getContextBuilder();
        if (configured == null) {
            return ContextBuilder.create();
        }
        return (ContextBuilder<Serializable>) configured.copy();
    }

    /**
     * Executa a cadeia de handlers de auditoria para o contexto informado.
     * <p>
     * Em caso de falha na execução da cadeia, o erro é registrado em log
     * (failure-mode=LOG) e a operação prossegue sem interromper a chamada do
     * chamador.
     *
     * @param context contexto de auditoria a ser executado
     */
    default void audit(AuditContext<?> context) {
        if (context == null) {
            return;
        }
        try {
            getAuditHandlerChain().execute(context);
        } catch (RuntimeException e) {
            log.error("Falha ao gravar auditoria (failure-mode=LOG); a operação prossegue: {}",
                e.getMessage(), e);
        }
    }
}

