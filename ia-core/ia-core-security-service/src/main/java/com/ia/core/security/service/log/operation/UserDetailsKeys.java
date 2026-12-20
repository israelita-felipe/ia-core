package com.ia.core.security.service.log.operation;

import com.ia.core.security.service.model.log.operation.LogOperationTranslator;

/**
 * Chaves do mapa de detalhes do usuário compartilhado entre a trilha técnica
 * ({@link LogOperationService}) e o contexto de auditoria
 * ({@link com.ia.core.security.service.lgpd.AuditContext}).
 * <p>
 * Centraliza o contrato usado por {@link UserDetailsConsumer}, de modo que as
 * camadas de auditoria genérica e LGPD não dependam diretamente uma da outra:
 * o mapa é populado com estas chaves pelo mecanismo de autenticação e lido por
 * ambos os caminhos de auditoria.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see UserDetailsConsumer
 * @see LogOperationService
 * @see com.ia.core.security.service.lgpd.AuditContext
 */
public final class UserDetailsKeys {

    /**
     * Chave do nome do usuário no mapa de detalhes.
     */
    public static final String USER_NAME_PARAMETER = LogOperationTranslator.USER_NAME;

    /**
     * Chave do código do usuário no mapa de detalhes.
     */
    public static final String USER_CODE_PARAMETER = LogOperationTranslator.USER_CODE;

    private UserDetailsKeys() {
    }
}
