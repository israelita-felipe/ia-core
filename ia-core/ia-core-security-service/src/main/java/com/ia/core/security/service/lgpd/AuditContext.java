package com.ia.core.security.service.lgpd;

import com.ia.core.service.event.CrudOperationType;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.service.dto.DTO;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Contexto de auditoria que carrega os dados necessários para a cadeia de
 * responsabilidade de auditoria.
 * <p>
 * Carrega informações sobre a entidade, DTO, operação CRUD, IDs e metadados
 * necessários para que os handlers possam processar a auditoria LGPD e genérica.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class AuditContext<D extends com.ia.core.service.dto.DTO> {

    private String userName;
    private String userCode;
    private String userId;
    private Object entity;
    private D dto;
    private com.ia.core.service.event.CrudOperationType operationType;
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
    private String oldValue;
    private String newValue;
    private Map<String, Object> userDetails = new ConcurrentHashMap<>();

    /**
     * Verifica se o DTO possui campos (ou o tipo) anotados com {@code @LgpdPersonalData}
     * ou {@code @LgpdLegalBasis}, delegando ao {@link LgpdAnnotationScanner}.
     */
    public boolean hasPersonalDataAnnotations() {
        return dto != null && LgpdAnnotationScanner.hasAny(dto.getClass());
    }

    /**
     * Lê o código do usuário do mapa de detalhes populado pela configuração de
     * segurança (mesmo mecanismo do {@code LogOperationService}: chave
     * {@link LogOperationService#USER_CODE_PARAMETER}).
     *
     * @return código do usuário registrado no mapa, ou {@code null} quando ausente
     */
    public String getUserCodeFromDetails() {
        Object value = userDetails != null ? userDetails.get(LogOperationService.USER_CODE_PARAMETER) : null;
        return value instanceof String s ? s : null;
    }

    /**
     * Lê o nome do usuário do mapa de detalhes populado pela configuração de
     * segurança (mesmo mecanismo do {@code LogOperationService}: chave
     * {@link LogOperationService#USER_NAME_PARAMETER}).
     *
     * @return nome do usuário registrado no mapa, ou {@code null} quando ausente
     */
    public String getUserNameFromDetails() {
        Object value = userDetails != null ? userDetails.get(LogOperationService.USER_NAME_PARAMETER) : null;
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

    public D getDto() {
        return dto;
    }

    public void setDto(D dto) {
        this.dto = dto;
    }

    public CrudOperationType getOperationType() {
        return operationType;
    }

    public void setOperationType(CrudOperationType operationType) {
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
     * Valor serializado (JSON) do DTO antes da modificação, capturado pelo
     * serviço de CRUD seguro antes do save/update/delete (substitui a captura
     * legada do {@code LogOperationService}).
     */
    public String getOldValue() {
        return oldValue;
    }

    public void setOldValue(String oldValue) {
        this.oldValue = oldValue;
    }

    /**
     * Valor serializado (JSON) do DTO após a modificação (somente em create/update).
     */
    public String getNewValue() {
        return newValue;
    }

    public void setNewValue(String newValue) {
        this.newValue = newValue;
    }

    /**
     * Mapa de detalhes do usuário resolvidos pela configuração de segurança,
     * no mesmo padrão do mapa de contexto do {@code LogOperationService}
     * (chaves {@link LogOperationService#USER_CODE_PARAMETER} e
     * {@link LogOperationService#USER_NAME_PARAMETER}).
     */
    public Map<String, Object> getUserDetails() {
        return userDetails;
    }

    public void setUserDetails(Map<String, Object> userDetails) {
        this.userDetails = userDetails != null ? userDetails : new ConcurrentHashMap<>();
    }
}
