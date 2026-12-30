package com.ia.core.security.service.lgpd;

import com.ia.core.security.service.model.lgpd.LgpdAuditAccessDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.Serializable;

/**
 * Handler LGPD para operações de leitura (READ) na cadeia de responsabilidade
 * de auditoria.
 * <p>
 * Constrói o {@link LgpdAuditAccessDTO} a partir do {@link AuditContext} e
 * delega a persistência a
 * {@link LgpdReadAuditService#logRead(LgpdAuditAccessDTO)}, que abre transação
 * própria ({@code REQUIRES_NEW}) porque a consulta original é somente leitura.
 * <p>
 * Ignora contextos de leitura com {@code newValue != null} originados de
 * {@code auditReadLogOperation}/{@code auditReadLogList}: a auditoria LGPD de
 * leitura já é feita pelos hooks de leitura dos serviços seguros com
 * {@code newValue == null}, evitando duplicação de registros.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AbstractLgpdAuditHandler
 * @see LgpdAuditSaveHandler
 * @see LgpdReadAuditService
 */
@Component
public class LgpdAuditReadHandler extends AbstractLgpdAuditHandler<Serializable> {

    private final LgpdReadAuditService lgpdReadAuditService;

    /**
     * Construtor. Auto-registra este handler na cadeia recebida (quando não
     * nula).
     *
     * @param lgpdAuditService     serviço de persistência de registros LGPD
     * @param lgpdReadAuditService serviço que grava leituras em transação própria
     * @param auditHandlerChain    cadeia na qual este handler se registra
     */
    @Autowired
    public LgpdAuditReadHandler(LgpdAuditService lgpdAuditService,
                                LgpdReadAuditService lgpdReadAuditService,
                                AuditHandlerChain auditHandlerChain) {
        super(lgpdAuditService, auditHandlerChain);
        this.lgpdReadAuditService = lgpdReadAuditService;
    }

    @Override
    protected boolean supports(AuditContext<?> context) {
        return isRead(context) && context.getNewValue() == null;
    }

    @Override
    protected LgpdAuditAccessDTO persist(LgpdAuditAccessDTO record, AuditContext<?> context) {
        return lgpdReadAuditService.logRead(record);
    }
}
