package com.ia.core.security.service.lgpd;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.service.log.operation.UserDetailsKeys;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Contexto de auditoria que carrega os dados necessários para a cadeia de
 * responsabilidade de auditoria.
 * <p>
 * Carrega informações sobre a entidade, operação CRUD, IDs e metadados
 * necessários para que os handlers possam processar a auditoria LGPD e genérica.
 * <p>
 * A semântica dos valores segue o padrão:
 * <ul>
 *   <li>INSERT: {@code newValue} = entidade inserida, {@code oldValue} = null</li>
 *   <li>UPDATE: {@code oldValue} = entidade antiga, {@code newValue} = entidade nova</li>
 *   <li>DELETE: {@code oldValue} = entidade excluída, {@code newValue} = null</li>
 * </ul>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class AuditContext<D extends Serializable> {

    private String userName;
    private String userCode;
    private String userId;
    private Object entity;
    private OperationType operationType;
    private Long logOperationId;
    private boolean personalDataProcessing;
    private boolean lgpdProcessed;
    private Long entityId;
    private String entityType;
    private String dataAffected;
    private String legalBasis;
    private String executionContext;
    private String sourceIp;
    private LocalDateTime timestamp;
    private D oldValue;
    private D newValue;
    private Map<String, Object> userDetails = new ConcurrentHashMap<>();

    /**
     * Verifica se o DTO possui campos (ou o tipo) anotados com {@code @LgpdPersonalData}
     * ou {@code @LgpdLegalBasis}, delegando ao {@link LgpdAnnotationScanner}.
     * <p>
     * Usa {@code newValue} como referência (entidade inserida/atualizada) ou
     * {@code oldValue} (entidade excluída) para determinar se há dados pessoais.
     */
    public boolean hasPersonalDataAnnotations() {
        D reference = newValue != null ? newValue : oldValue;
        return reference != null && LgpdAnnotationScanner.hasAny(reference.getClass());
    }

    /**
     * Lê o código do usuário do mapa de detalhes populado pela configuração de
     * segurança (mesmo mecanismo do {@code LogOperationService}: chave
     * {@link UserDetailsKeys#USER_CODE_PARAMETER}).
     *
     * @return código do usuário registrado no mapa, ou {@code null} quando ausente
     */
    public String getUserCodeFromDetails() {
        Object value = userDetails != null ? userDetails.get(UserDetailsKeys.USER_CODE_PARAMETER) : null;
        return value instanceof String s ? s : null;
    }

    /**
     * Lê o nome do usuário do mapa de detalhes populado pela configuração de
     * segurança (mesmo mecanismo do {@code LogOperationService}: chave
     * {@link UserDetailsKeys#USER_NAME_PARAMETER}).
     *
     * @return nome do usuário registrado no mapa, ou {@code null} quando ausente
     */
    public String getUserNameFromDetails() {
        Object value = userDetails != null ? userDetails.get(UserDetailsKeys.USER_NAME_PARAMETER) : null;
        return value instanceof String s ? s : null;
    }

    // Getters and Setters

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserCode() {
        return userCode;
    }

    public void setUserCode(String userCode) {
        this.userCode = userCode;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Object getEntity() {
        return entity;
    }

    public void setEntity(Object entity) {
        this.entity = entity;
    }

    public OperationType getOperationType() {
        return operationType;
    }

    public void setOperationType(OperationType operationType) {
        this.operationType = operationType;
    }

    public Long getLogOperationId() {
        return logOperationId;
    }

    public void setLogOperationId(Long logOperationId) {
        this.logOperationId = logOperationId;
    }

    public boolean isPersonalDataProcessing() {
        return personalDataProcessing;
    }

    public void setPersonalDataProcessing(boolean personalDataProcessing) {
        this.personalDataProcessing = personalDataProcessing;
    }

    public boolean isLgpdProcessed() {
        return lgpdProcessed;
    }

    public void setLgpdProcessed(boolean lgpdProcessed) {
        this.lgpdProcessed = lgpdProcessed;
    }

    public Long getEntityId() {
        return entityId;
    }

    public void setEntityId(Long entityId) {
        this.entityId = entityId;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public String getDataAffected() {
        return dataAffected;
    }

    public void setDataAffected(String dataAffected) {
        this.dataAffected = dataAffected;
    }

    public String getLegalBasis() {
        return legalBasis;
    }

    public void setLegalBasis(String legalBasis) {
        this.legalBasis = legalBasis;
    }

    public String getExecutionContext() {
        return executionContext;
    }

    public void setExecutionContext(String executionContext) {
        this.executionContext = executionContext;
    }

    public String getSourceIp() {
        return sourceIp;
    }

    public void setSourceIp(String sourceIp) {
        this.sourceIp = sourceIp;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public void markLgpdProcessed() {
        this.lgpdProcessed = true;
    }

    /**
     * Valor do DTO antes da modificação (entidade antiga em UPDATE, entidade excluída em DELETE).
     * <p>
     * Em operações de INSERT, este valor é {@code null}.
     */
    public D getOldValue() {
        return oldValue;
    }

    public void setOldValue(D oldValue) {
        this.oldValue = oldValue;
    }

    /**
     * Valor do DTO após a modificação (entidade inserida em INSERT, entidade atualizada em UPDATE).
     * <p>
     * Em operações de DELETE, este valor é {@code null}.
     */
    public D getNewValue() {
        return newValue;
    }

    public void setNewValue(D newValue) {
        this.newValue = newValue;
    }

    /**
     * Mapa de detalhes do usuário resolvidos pela configuração de segurança,
     * no mesmo padrão do mapa de contexto do {@code LogOperationService}
     * (chaves {@link UserDetailsKeys#USER_CODE_PARAMETER} e
     * {@link UserDetailsKeys#USER_NAME_PARAMETER}).
     */
    public Map<String, Object> getUserDetails() {
        return userDetails;
    }

    public void setUserDetails(Map<String, Object> userDetails) {
        this.userDetails = userDetails != null ? userDetails : new ConcurrentHashMap<>();
    }
}
