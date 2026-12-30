package com.ia.core.security.service.lgpd;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.model.lgpd.LgpdAuditAccess;
import com.ia.core.security.model.lgpd.annotations.LgpdLegalBasis;
import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import com.ia.core.security.service.model.lgpd.LgpdAuditAccessDTO;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Classe base abstrata para handlers da trilha de conformidade LGPD na cadeia
 * de responsabilidade de auditoria.
 * <p>
 * Centraliza a detecção de anotações {@link LgpdPersonalData} e
 * {@link LgpdLegalBasis} via {@link LgpdAnnotationScanner}, a inferência de base
 * legal, o mapeamento de operação, a resolução de usuário e a construção do
 * {@link LgpdAuditAccessDTO} a partir do {@link AuditContext}.
 * <p>
 * O serviço {@link LgpdAuditService} não conhece mais {@link AuditContext}:
 * cada handler concreto constrói o DTO e delega apenas a persistência.
 *
 * @param <T> tipo do DTO de dados manipulado pelo handler
 * @author Israel Araújo
 * @since 1.0.0
 * @see AuditHandler
 * @see AuditContext
 * @see LgpdAuditService
 * @see LgpdAuditAccessDTO
 * @see AuditHandlerChain
 */
@Order(Ordered.HIGHEST_PRECEDENCE + 5)
public abstract class AbstractLgpdAuditHandler<T extends Serializable>
    implements AuditHandler {

    protected final LgpdAuditService lgpdAuditService;

    /**
     * Construtor. Auto-registra este handler na cadeia recebida (quando não
     * nula), executando após os handlers de {@code LogOperation} que geram o
     * {@code logOperationId} de correlação.
     *
     * @param lgpdAuditService serviço de persistência de registros LGPD
     * @param auditHandlerChain cadeia na qual este handler se registra
     */
    protected AbstractLgpdAuditHandler(LgpdAuditService lgpdAuditService,
                                       AuditHandlerChain auditHandlerChain) {
        this.lgpdAuditService = lgpdAuditService;
        if (auditHandlerChain != null) {
            auditHandlerChain.addHandler(this);
        }
    }

    /**
     * Método de template final. Verifica aplicabilidade, constrói o DTO de
     * conformidade, persiste e marca o contexto quando há tratamento de dado
     * pessoal.
     *
     * @param context contexto de auditoria
     * @return {@code true} para continuar a cadeia
     */
    @Override
    public final <D extends Serializable> boolean handle(AuditContext<D> context) {
        if (!supports(context)) {
            return true;
        }
        LgpdAuditAccessDTO record = buildRecord(context);
        if (record == null) {
            return true;
        }
        LgpdAuditAccessDTO saved = persist(record, context);
        if (saved != null) {
            context.setPersonalDataProcessing(true);
            context.markLgpdProcessed();
        }
        return true;
    }

    /**
     * Verifica se este handler deve processar o contexto fornecido.
     *
     * @param context contexto de auditoria
     * @return {@code true} se o handler se aplica ao contexto
     */
    protected abstract boolean supports(AuditContext<?> context);

    /**
     * Persiste o registro LGPD já construído. Subclasses de leitura podem
     * sobrescrever para usar transação independente
     * ({@link LgpdReadAuditService#logRead(LgpdAuditAccessDTO)}).
     *
     * @param record DTO de auditoria LGPD
     * @param context contexto de auditoria (para uso opcional)
     * @return registro persistido
     */
    protected LgpdAuditAccessDTO persist(LgpdAuditAccessDTO record, AuditContext<?> context) {
        return lgpdAuditService.log(record);
    }

    /**
     * Constrói um {@link LgpdAuditAccessDTO} a partir de um
     * {@link AuditContext}, ou retorna {@code null} quando a classe auditável
     * não possui anotações LGPD.
     *
     * @param context contexto de auditoria
     * @return DTO pronto para persistência, ou {@code null} sem tratamento LGPD
     */
    protected LgpdAuditAccessDTO buildRecord(AuditContext<?> context) {
        if (context == null) {
            throw new IllegalArgumentException("AuditContext não pode ser nulo");
        }

        Class<?> auditClass = context.resolveAuditClass();
        if (auditClass == null) {
            return null;
        }

        LgpdAnnotationScanner.ScanResult scan = LgpdAnnotationScanner.scan(auditClass);
        if (!scan.personalData() && !scan.legalBasis()) {
            return null;
        }

        String legalBasis = context.getLegalBasis();
        if (legalBasis == null || legalBasis.isBlank()) {
            legalBasis = inferLegalBasis(auditClass);
        }

        String dataAffected = context.getEntityType();
        if (dataAffected == null || dataAffected.isBlank()) {
            dataAffected = auditClass.getSimpleName();
        }

        String executionContext = context.getExecutionContext();
        if (executionContext == null || executionContext.isBlank()) {
            executionContext = "CrudSecuredBaseService";
        }

        return LgpdAuditAccessDTO.builder()
            .userId(resolveUserId(context))
            .operacao(mapOperationType(context.getOperationType()))
            .dataAffected(dataAffected)
            .legalBasis(legalBasis)
            .executionContext(executionContext)
            .sourceIp(context.getSourceIp())
            .operationTimestamp(context.getTimestamp() != null
                ? context.getTimestamp() : LocalDateTime.now())
            .logOperationId(context.getLogOperationId())
            .build();
    }

    /**
     * Resolve o {@code userId} do registro LGPD: o {@code userCode} do
     * contexto quando informado; caso contrário, o código do usuário do mapa
     * de detalhes ({@link AuditContext#getUserCodeFromDetails()}).
     *
     * @param context contexto de auditoria
     * @return código do usuário, ou {@code null} quando ausente
     */
    protected static String resolveUserId(AuditContext<?> context) {
        String userCode = context.getUserCode();
        if (userCode != null && !userCode.isBlank()) {
            return userCode;
        }
        String fromDetails = context.getUserCodeFromDetails();
        if (fromDetails != null && !fromDetails.isBlank()) {
            return fromDetails;
        }
        return userCode;
    }

    /**
     * Verifica se o contexto corresponde a uma operação de leitura.
     *
     * @param context contexto de auditoria
     * @return {@code true} para operações READ
     */
    protected static boolean isRead(AuditContext<?> context) {
        return context.getOperationType() != null
            && OperationType.READ.equals(context.getOperationType().value());
    }

    /**
     * Mapeia a operação CRUD unificada para
     * {@link LgpdAuditAccess.OperationType}.
     */
    protected static LgpdAuditAccess.OperationType mapOperationType(OperationType type) {
        if (type == null) {
            return LgpdAuditAccess.OperationType.CREATE;
        }
        return switch (type.value()) {
            case OperationType.INSERT, "CREATE", "CREATED" -> LgpdAuditAccess.OperationType.CREATE;
            case OperationType.UPDATE, "UPDATED" -> LgpdAuditAccess.OperationType.UPDATE;
            case OperationType.DELETE, "DELETED" -> LgpdAuditAccess.OperationType.DELETE;
            case OperationType.READ -> LgpdAuditAccess.OperationType.READ;
            default -> LgpdAuditAccess.OperationType.CREATE;
        };
    }

    /**
     * Infere a base legal LGPD a partir da anotação {@code @LgpdLegalBasis} da
     * classe auditada; quando ausente, usa {@code LEGITIMATE_INTEREST}.
     */
    protected static String inferLegalBasis(Class<?> auditClass) {
        return LgpdAnnotationScanner.findLegalBasis(auditClass)
            .orElse("LEGITIMATE_INTEREST");
    }

}
