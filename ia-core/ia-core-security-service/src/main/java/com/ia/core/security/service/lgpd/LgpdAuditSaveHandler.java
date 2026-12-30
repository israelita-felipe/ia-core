package com.ia.core.security.service.lgpd;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.Serializable;

/**
 * Handler LGPD para operações de escrita (CREATE/UPDATE/DELETE) na cadeia de
 * responsabilidade de auditoria.
 * <p>
 * Constrói o {@link com.ia.core.security.service.model.lgpd.LgpdAuditAccessDTO}
 * a partir do {@link AuditContext} e delega a persistência a
 * {@link LgpdAuditService#log(com.ia.core.security.service.model.lgpd.LgpdAuditAccessDTO)},
 * na mesma transação da modificação da entidade, correlacionado ao
 * {@code logOperationId} produzido pelos handlers de trilha técnica.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AbstractLgpdAuditHandler
 * @see LgpdAuditReadHandler
 */
@Component
public class LgpdAuditSaveHandler extends AbstractLgpdAuditHandler<Serializable> {

    /**
     * Construtor. Auto-registra este handler na cadeia recebida (quando não
     * nula).
     *
     * @param lgpdAuditService serviço de persistência de registros LGPD
     * @param auditHandlerChain cadeia na qual este handler se registra
     */
    @Autowired
    public LgpdAuditSaveHandler(LgpdAuditService lgpdAuditService,
                                AuditHandlerChain auditHandlerChain) {
        super(lgpdAuditService, auditHandlerChain);
    }

    @Override
    protected boolean supports(AuditContext<?> context) {
        return !isRead(context);
    }
}
