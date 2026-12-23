package com.ia.core.security.service.lgpd;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.service.log.operation.UserDetailsKeys;

import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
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
@Getter
@Setter
public class AuditContext<D extends Serializable> {

    private static final Logger log = LoggerFactory.getLogger(AuditContext.class);

    /**
     * Cache de resolução de classes auditáveis por {@code entityType}
     * (canonical name). Entradas vazias representam tipos desconhecidos.
     */
    private static final ConcurrentHashMap<String, Optional<Class<?>>> AUDIT_CLASS_CACHE =
        new ConcurrentHashMap<>();

    /**
     * Nomes de tipos já avisados como desconhecidos, para que o WARN apareça
     * uma única vez por tipo.
     */
    private static final Set<String> WARNED_UNKNOWN_TYPES = ConcurrentHashMap.newKeySet();

    /**
     * Escopo da leitura auditada: item único ({@code find}) ou listagem
     * ({@code findAll}).
     */
    public enum ReadScope {
        /**
         * Leitura de um item único.
         */
        ITEM,
        /**
         * Leitura de uma página/listagem.
         */
        LIST
    }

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
     * Escopo da leitura auditada ({@code ITEM}/{@code LIST}); nulo nas
     * operações de escrita.
     */
    private ReadScope readScope;
    /**
     * Identificadores dos registros afetados pela leitura (limitados pela
     * configuração de auditoria de leitura), nunca valores de campos.
     */
    private List<Long> affectedIds = new ArrayList<>();

    /**
     * Verifica se o DTO possui campos (ou o tipo) anotados com {@code @LgpdPersonalData}
     * ou {@code @LgpdLegalBasis}, delegando ao {@link LgpdAnnotationScanner}.
     * <p>
     * Usa {@link #resolveAuditClass()} como referência: {@code newValue}
     * (entidade inserida/atualizada), {@code oldValue} (entidade excluída) ou o
     * tipo resolvido a partir de {@code entityType} em leituras, onde não há
     * instância do DTO no contexto.
     *
     * @return {@code true} quando a classe auditável possui anotações LGPD
     */
    public boolean hasPersonalDataAnnotations() {
        Class<?> auditClass = resolveAuditClass();
        return auditClass != null && LgpdAnnotationScanner.hasAny(auditClass);
    }

    /**
     * Resolve a classe auditável do contexto sem depender de uma instância do
     * DTO.
     * <p>
     * Ordem de resolução:
     * <ol>
     *   <li>{@code newValue} (entidade inserida/atualizada);</li>
     *   <li>{@code oldValue} (entidade excluída);</li>
     *   <li>{@code entityType} como canonical name, via {@link Class#forName(String)}
     *       com cache concorrente.</li>
     * </ol>
     * Em leituras ({@code ITEM}/{@code LIST}) não há instância do DTO no
     * contexto, por isso o terceiro caso. Um tipo desconhecido retorna
     * {@code null} (e um WARN único) e nenhum registro LGPD é gerado.
     *
     * @return classe auditável, ou {@code null} quando não foi possível resolver
     */
    public Class<?> resolveAuditClass() {
        if (newValue != null) {
            return newValue.getClass();
        }
        if (oldValue != null) {
            return oldValue.getClass();
        }
        if (entityType == null || entityType.isBlank()) {
            return null;
        }
        Optional<Class<?>> cached = AUDIT_CLASS_CACHE.computeIfAbsent(entityType,
            AuditContext::loadClass);
        if (cached.isEmpty() && WARNED_UNKNOWN_TYPES.add(entityType)) {
            log.warn("Tipo auditavel desconhecido para entityType={}: nenhum registro LGPD sera gerado.",
                entityType);
        }
        return cached.orElse(null);
    }

    private static Optional<Class<?>> loadClass(String entityType) {
        try {
            return Optional.of(Class.forName(entityType));
        } catch (ClassNotFoundException | LinkageError first) {
            // Canonical name de classe aninhada usa '.' onde o Class.forName
            // espera '$' (ex.: Outer.Inner). Troca os separadores da direita
            // para a esquerda até encontrar a classe.
            String candidate = entityType;
            int dot = candidate.lastIndexOf('.');
            while (dot > 0) {
                candidate = candidate.substring(0, dot) + '$' + candidate.substring(dot + 1);
                try {
                    return Optional.of(Class.forName(candidate));
                } catch (ClassNotFoundException | LinkageError ignored) {
                    dot = candidate.lastIndexOf('.', dot - 1);
                }
            }
            return Optional.empty();
        }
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

    /**
     * Marca o contexto como já processado pela trilha LGPD.
     */
    public void markLgpdProcessed() {
        this.lgpdProcessed = true;
    }

    /**
     * Define os identificadores afetados pela leitura (nunca nulo).
     *
     * @param affectedIds ids afetados
     */
    public void setAffectedIds(List<Long> affectedIds) {
        this.affectedIds = affectedIds != null ? affectedIds : new ArrayList<>();
    }

    /**
     * Valor do DTO antes da modificação (entidade antiga em UPDATE, entidade excluída em DELETE).
     * <p>
     * Em operações de INSERT, este valor é {@code null}.
     */
    public D getOldValue() {
        return oldValue;
    }

    /**
     * Valor do DTO após a modificação (entidade inserida em INSERT, entidade atualizada em UPDATE).
     * <p>
     * Em operações de DELETE, este valor é {@code null}.
     */
    public D getNewValue() {
        return newValue;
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

    /**
     * Define o mapa de detalhes do usuário (nunca nulo).
     *
     * @param userDetails detalhes do usuário
     */
    public void setUserDetails(Map<String, Object> userDetails) {
        this.userDetails = userDetails != null ? userDetails : new ConcurrentHashMap<>();
    }
}
