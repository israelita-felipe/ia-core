package com.ia.core.security.service.lgpd;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.service.log.operation.UserDetailsConsumer;
import com.ia.core.security.service.log.operation.UserDetailsKeys;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementação padrão de {@link ContextBuilder} com API fluente.
 * <p>
 * Popula o {@link AuditContext} com as informações definidas no builder e
 * resolve o usuário exclusivamente via {@link UserDetailsConsumer}
 * (registrado pela configuração de autenticação, ex.: {@code CoreRestSecurityConfig}
 * para REST/JWT). Sem consumidor, {@code userName} e {@code userCode} ficam nulos.
 * <p>
 * O builder acumula os valores definidos até {@link #build()} e não é
 * thread-safe. Para construir cada contexto use um builder novo:
 * {@link #copy()} devolve uma instância limpa com o mesmo consumidor de
 * detalhes do usuário já configurado.
 *
 * @param <D> tipo do DTO
 * @author Israel Araújo
 * @since 2.0.0
 * @see ContextBuilder
 * @see AuditContext
 */
public class DefaultContextBuilder<D extends Serializable> implements ContextBuilder<D> {

    private volatile UserDetailsConsumer userDetailsConsumer;

    private D oldValue;
    private D newValue;
    private String entityType;
    private Long entityId;
    private OperationType operation;
    private String legalBasis;
    private String executionContext;
    private String sourceIp;

    @Override
    public ContextBuilder<D> copy() {
        DefaultContextBuilder<D> copy = new DefaultContextBuilder<>();
        copy.setUserDetails(this.userDetailsConsumer);
        return copy;
    }

    @Override
    public void setUserDetails(UserDetailsConsumer userDetailsConsumer) {
        this.userDetailsConsumer = userDetailsConsumer;
    }

    @Override
    public ContextBuilder<D> oldValue(D oldValue) {
        this.oldValue = oldValue;
        return this;
    }

    @Override
    public ContextBuilder<D> newValue(D newValue) {
        this.newValue = newValue;
        return this;
    }

    @Override
    public ContextBuilder<D> entityType(String entityType) {
        this.entityType = entityType;
        return this;
    }

    @Override
    public ContextBuilder<D> entityId(Long entityId) {
        this.entityId = entityId;
        return this;
    }

    @Override
    public ContextBuilder<D> operation(OperationType operation) {
        this.operation = operation;
        return this;
    }

    @Override
    public ContextBuilder<D> legalBasis(String legalBasis) {
        this.legalBasis = legalBasis;
        return this;
    }

    @Override
    public ContextBuilder<D> executionContext(String executionContext) {
        this.executionContext = executionContext;
        return this;
    }

    @Override
    public ContextBuilder<D> sourceIp(String sourceIp) {
        this.sourceIp = sourceIp;
        return this;
    }

    @Override
    public AuditContext<D> build() {
        AuditContext<D> context = new AuditContext<>();
        context.setOldValue(oldValue);
        context.setNewValue(newValue);

        D reference = newValue != null ? newValue : oldValue;
        context.setEntityType(entityType != null ? entityType
                : (reference != null ? reference.getClass().getSimpleName() : "Unknown"));
        context.setEntityId(entityId);
        context.setOperationType(operation);
        context.setTimestamp(LocalDateTime.now());

        Map<String, Object> userDetails = populateUserDetails();
        context.setUserDetails(userDetails);
        String userName = stringValue(userDetails.get(UserDetailsKeys.USER_NAME_PARAMETER));
        String userCode = stringValue(userDetails.get(UserDetailsKeys.USER_CODE_PARAMETER));
        context.setUserName(userName);
        context.setUserCode(userCode);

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
}
