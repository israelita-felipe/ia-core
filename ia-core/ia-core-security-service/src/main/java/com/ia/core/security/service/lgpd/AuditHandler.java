package com.ia.core.security.service.lgpd;

import java.io.Serializable;

/**
 * Interface para handlers da cadeia de responsabilidade de auditoria.
 * <p>
 * Cada handler processa uma parte da auditoria (genérica ou LGPD) e
 * decide se passa o controle para o próximo handler na cadeia.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface AuditHandler {

    /**
     * Processa o contexto de auditoria.
     *
     * @param context contexto de auditoria com informações da operação
     * @return true se o handler processou e deve continuar para o próximo, false para interromper a cadeia
     */
    <D extends Serializable> boolean handle(AuditContext<D> context);
}
