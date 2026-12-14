package com.ia.core.security.service.lgpd;

import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.service.event.CrudOperationType;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementação padrão de {@link ContextBuilder}.
 * <p>
 * Popula o {@link AuditContext} com as informações do usuário autenticado.
 * Quando um {@link LogOperationService.UserDetailsConsumer} é registrado via
 * {@link #setUserDetails(LogOperationService.UserDetailsConsumer)} (feito pela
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

    private volatile LogOperationService.UserDetailsConsumer userDetailsConsumer;

    @Override
    public void setUserDetails(LogOperationService.UserDetailsConsumer userDetailsConsumer) {
        this.userDetailsConsumer = userDetailsConsumer;
    }

    @Override
    public <D extends com.ia.core.service.dto.DTO> AuditContext<D> newContext(
            D dto, String entityType, Long entityId,
            CrudOperationType operation) {
        AuditContext<D> context = new AuditContext<>();
        context.setDto(dto);
        context.setEntityType(entityType != null ? entityType : (dto != null ? dto.getClass().getSimpleName() : "Unknown"));
        context.setEntityId(entityId);
        context.setOperationType(operation);
        context.setTimestamp(LocalDateTime.now());

        Map<String, Object> userDetails = populateUserDetails();
        context.setUserDetails(userDetails);
        String userName = stringValue(userDetails.get(LogOperationService.USER_NAME_PARAMETER));
        String userCode = stringValue(userDetails.get(LogOperationService.USER_CODE_PARAMETER));
        context.setUserName(userName != null ? userName : resolveUserName());
        context.setUserCode(userCode != null ? userCode : resolveUserCode());
        // userId do domínio LGPD: derivado do código resolvido quando não informado
        context.setUserId(context.getUserCode());
        return context;
    }

    @Override
    public <D extends com.ia.core.service.dto.DTO> AuditContext<D> newContext(
            D dto,
            String entityType,
            Long entityId,
            CrudOperationType crudOperation,
            String userName,
            String userCode,
            String userId,
            com.ia.core.security.model.lgpd.LgpdAuditAccess.OperationType lgpdOperation,
            String dataAffected,
            String legalBasis,
            String executionContext,
            String sourceIp) {
        AuditContext<D> context = new AuditContext<>();
        context.setDto(dto);
        context.setEntityType(entityType);
        context.setEntityId(entityId);
        context.setOperationType(crudOperation);

        Map<String, Object> userDetails = populateUserDetails();
        context.setUserDetails(userDetails);
        String resolvedName = userName != null ? userName
            : firstNonNull(stringValue(userDetails.get(LogOperationService.USER_NAME_PARAMETER)), resolveUserName());
        String resolvedCode = userCode != null ? userCode
            : firstNonNull(stringValue(userDetails.get(LogOperationService.USER_CODE_PARAMETER)), resolveUserCode());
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
        LogOperationService.UserDetailsConsumer consumer = this.userDetailsConsumer;
        if (consumer != null) {
            consumer.accept(LogOperationService.USER_CODE_PARAMETER,
                            LogOperationService.USER_NAME_PARAMETER,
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
