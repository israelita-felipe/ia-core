package com.ia.core.security.service.lgpd;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.service.log.operation.UserDetailsConsumer;
import com.ia.core.security.service.log.operation.UserDetailsKeys;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementação padrão de {@link ContextBuilder}.
 * <p>
 * Popula o {@link AuditContext} com as informações do usuário autenticado.
 * Quando um {@link UserDetailsConsumer} é registrado via
 * {@link #setUserDetails(UserDetailsConsumer)} (feito pela
 * configuração do mecanismo de autenticação — ex.: {@code CoreRestSecurityConfig}
 * para REST/JWT), o consumidor preenche o mapa {@link AuditContext#getUserDetails()}
 * no mesmo padrão do mapa de contexto do {@code LogOperationService} e os valores
 * do mapa prevalecem. Sem consumidor, mantém o fallback baseado em
 * {@code SecurityContextHolder} dos defaults da interface.
 *
 * @since 1.0.0
 * @see ContextBuilder
 * @see AuditContext
 */
public class DefaultContextBuilder implements ContextBuilder {

    private volatile UserDetailsConsumer userDetailsConsumer;

    @Override
    public void setUserDetails(UserDetailsConsumer userDetailsConsumer) {
        this.userDetailsConsumer = userDetailsConsumer;
    }

    @Override
    public <D extends Serializable> AuditContext<D> newContext(
            D oldValue, D newValue, String entityType, Long entityId,
            OperationType operation) {
        AuditContext<D> context = new AuditContext<>();
        context.setOldValue(oldValue);
        context.setNewValue(newValue);
        
        // Usa newValue como referência principal, ou oldValue para operações de DELETE
        D reference = newValue != null ? newValue : oldValue;
        context.setEntityType(entityType != null ? entityType : (reference != null ? reference.getClass().getSimpleName() : "Unknown"));
        context.setEntityId(entityId);
        context.setOperationType(operation);
        context.setTimestamp(LocalDateTime.now());

        Map<String, Object> userDetails = populateUserDetails();
        context.setUserDetails(userDetails);
        String userName = stringValue(userDetails.get(UserDetailsKeys.USER_NAME_PARAMETER));
        String userCode = stringValue(userDetails.get(UserDetailsKeys.USER_CODE_PARAMETER));
        context.setUserName(userName != null ? userName : resolveUserName());
        context.setUserCode(userCode != null ? userCode : resolveUserCode());
        // userId do domínio LGPD: derivado do código resolvido quando não informado
        context.setUserId(context.getUserCode());
        return context;
    }

    @Override
    public <D extends Serializable> AuditContext<D> newContext(
            D oldValue,
            D newValue,
            String entityType,
            Long entityId,
            OperationType crudOperation,
            String userName,
            String userCode,
            String userId,
            com.ia.core.security.model.lgpd.LgpdAuditAccess.OperationType lgpdOperation,
            String dataAffected,
            String legalBasis,
            String executionContext,
            String sourceIp) {
        AuditContext<D> context = new AuditContext<>();
        context.setOldValue(oldValue);
        context.setNewValue(newValue);
        
        // Usa newValue como referência principal, ou oldValue para operações de DELETE
        D reference = newValue != null ? newValue : oldValue;
        context.setEntityType(entityType != null ? entityType : (reference != null ? reference.getClass().getSimpleName() : "Unknown"));
        context.setEntityId(entityId);
        context.setOperationType(crudOperation);

        Map<String, Object> userDetails = populateUserDetails();
        context.setUserDetails(userDetails);
        String resolvedName = userName != null ? userName
            : firstNonNull(stringValue(userDetails.get(UserDetailsKeys.USER_NAME_PARAMETER)), resolveUserName());
        String resolvedCode = userCode != null ? userCode
            : firstNonNull(stringValue(userDetails.get(UserDetailsKeys.USER_CODE_PARAMETER)), resolveUserCode());
        context.setUserName(resolvedName);
        context.setUserCode(resolvedCode);
        context.setUserId(userId != null ? userId : resolvedCode);
        context.setTimestamp(LocalDateTime.now());
        context.setDataAffected(dataAffected);
        context.setLegalBasis(legalBasis);
        context.setExecutionContext(executionContext);
        context.setSourceIp(sourceIp);
        return context;
    }

    private Map<String, Object> populateUserDetails() {
        Map<String, Object> userDetails = new ConcurrentHashMap<>();
        UserDetailsConsumer consumer = this.userDetailsConsumer;
        if (consumer != null) {
            consumer.accept(UserDetailsKeys.USER_CODE_PARAMETER,
                            UserDetailsKeys.USER_NAME_PARAMETER,
                            userDetails);
        }
        return userDetails;
    }

    private static String stringValue(Object value) {
        return value instanceof String s && !s.isBlank() ? s : null;
    }

    private static String firstNonNull(String first, String second) {
        return first != null ? first : second;
    }
}
