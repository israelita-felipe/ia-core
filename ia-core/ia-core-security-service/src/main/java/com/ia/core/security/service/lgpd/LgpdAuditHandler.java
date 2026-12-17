package com.ia.core.security.service.lgpd;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.model.lgpd.LgpdAuditAccess;
import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import com.ia.core.security.model.lgpd.annotations.LgpdLegalBasis;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Handler LGPD que detecta automaticamente dados pessoais via anotações em DTOs
 * e dispara a gravação de {@link LgpdAuditAccess} correlacionado ao
 * {@code logOperationId} já presente no {@link AuditContext} (gravado pelo
 * {@link LogOperationHandler} na mesma transação/sessão da modificação da
 * entidade), através de {@link LgpdAuditAccessRepository}.
 * <p>
 * Este handler é usado pelo fluxo de CRUD seguro ({@link com.ia.core.security.service.CrudSecuredBaseService})
 * para verificar, após cada operação de salvar/atualizar/deletar, se o DTO
 * contém campos marcados com {@link LgpdPersonalData} ou {@link LgpdLegalBasis}.
 * Quando positivo, grava automaticamente o registro de conformidade LGPD
 * (Artigo 37/ROPA).
 * <p>
 * Estratégia de detecção:
 * <ul>
 *   <li>Verifica se o tipo do DTO possui campos anotados com {@link LgpdPersonalData}</li>
 *   <li>Verifica se o tipo do DTO possui campos anotados com {@link LgpdLegalBasis}</li>
 *   <li>Se qualquer anotação for encontrada, considera-se tratamento de dado pessoal</li>
 * </ul>
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdAuditAccessRepository
 * @see LgpdAuditAccess
 * @see LgpdAuditSinkDecorator
 * @see LgpdPersonalData
 * @see LgpdLegalBasis
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class LgpdAuditHandler implements AuditHandler {

    private final LgpdAuditAccessRepository lgpdAuditAccessRepository;

    /**
     * Construtor. Auto-registra este handler na cadeia recebida (quando não nula),
     * executando logo após o {@link LogOperationHandler} que gera o
     * {@code logOperationId} de correlação.
     *
     * @param lgpdAuditAccessRepository repositório de registros LGPD
     * @param auditHandlerChain        cadeia na qual este handler se registra;
     *                                 {@code null} em testes unitários que exercem
     *                                 {@link #handle(AuditContext)} isoladamente
     */
    public LgpdAuditHandler(LgpdAuditAccessRepository lgpdAuditAccessRepository,
                            AuditHandlerChain auditHandlerChain) {
        this.lgpdAuditAccessRepository = lgpdAuditAccessRepository;
        if (auditHandlerChain != null) {
            auditHandlerChain.addHandler(this);
        }
    }

    /**
     * Processa o contexto de auditoria na cadeia de responsabilidade.
     * Verifica se o DTO possui anotações LGPD e, se positivo, grava o registro
     * de conformidade LGPD diretamente via {@link LgpdAuditAccessRepository},
     * sem criar um novo log genérico (a correlação {@code logOperationId} fica
     * null neste ponto de entrada legado, sem contexto de cadeia).
     *
     * @param context contexto de auditoria com DTO, operação, IDs, etc.
     * @return true para continuar a cadeia, false para interromper
     */
    @Override
    public boolean handle(AuditContext context) {
        Object dto = context.getDto();
        if (dto == null) {
            return true;
        }

        LgpdAnnotationScanner.ScanResult scan = LgpdAnnotationScanner.scan(dto.getClass());

        if (!scan.personalData() && !scan.legalBasis()) {
            return true;
        }

        context.setPersonalDataProcessing(true);
        context.setLgpdProcessed(true);

        // Mapear operação CRUD para OperationType LGPD
        com.ia.core.security.model.lgpd.LgpdAuditAccess.OperationType lgpdOperation = mapOperationType(context.getOperationType());

        // Usar dados do contexto ou valores padrão
        String legalBasis = context.getLegalBasis();
        if (legalBasis == null || legalBasis.isBlank()) {
            legalBasis = inferLegalBasis(dto);
        }

        String dataAffected = context.getDataAffected();
        if (dataAffected == null || dataAffected.isBlank()) {
            dataAffected = inferDataAffected(dto);
        }

        String executionContext = context.getExecutionContext();
        if (executionContext == null || executionContext.isBlank()) {
            executionContext = "CrudSecuredBaseService";
        }

        String sourceIp = context.getSourceIp();
        LocalDateTime timestamp = context.getTimestamp() != null ? context.getTimestamp() : LocalDateTime.now();

        // Grava somente o registro LGPD, correlacionado ao LogOperation já gravado
        // pelo LogOperationHandler na mesma transação/sessão da modificação da entidade
        // (save/delete @TransactionalWrite REQUIRED). Nenhum novo LogOperation é criado
        // aqui: evita log genérico duplicado e garante atomicidade — se esta escrita
        // falhar, a exceção propaga e a transação inteira (entidade + logs) é desfeita.
        LgpdAuditAccess lgpdRecord = LgpdAuditAccess.builder()
            .userId(resolveUserId(context))
            .operacao(lgpdOperation)
            .dataAffected(dataAffected)
            .legalBasis(legalBasis)
            .executionContext(executionContext)
            .sourceIp(sourceIp)
            .operationTimestamp(timestamp)
            .logOperationId(context.getLogOperationId())
            .build();
        lgpdAuditAccessRepository.save(lgpdRecord);

        context.markLgpdProcessed();

        return true;
    }

    /**
     * Verifica se o DTO fornecido contém dados pessoais anotados e, se positivo,
     * grava o registro de conformidade LGPD através da porta {@link AuditSink}.
     * <p>
     * Este método é mantido para compatibilidade com código existente que o chama
     * diretamente (ex.: LgpdAuditService).
     *
     * @param dto               DTO da entidade que está sendo tratada
     * @param entityType        tipo/nome da entidade afetada (ex.: "Pessoa", "User")
     * @param valueId           identificador do registro afetado (PK)
     * @param operationType     tipo de operação CRUD (CREATE/UPDATE/DELETE)
     * @param dataAffected      descrição dos dados afetados
     * @param legalBasis        base legal LGPD para a operação
     * @param executionContext  contexto de execução (módulo, funcionalidade)
     * @param sourceIp          IP de origem da operação
     * @return {@code null} — nenhum log genérico é criado por este ponto de entrada
     *         legado (sem {@link AuditContext}); o registro LGPD correlacionado é
     *         gravado apenas no fluxo de cadeia ({@link #handle(AuditContext)})
     */
    public Long handleIfPersonalData(Object dto,
                                     String entityType,
                                     Long valueId,
                                     OperationType operationType,
                                     String dataAffected,
                                     String legalBasis,
                                     String executionContext,
                                     String sourceIp) {
        if (dto == null) {
            return null;
        }

        LgpdAnnotationScanner.ScanResult scan = LgpdAnnotationScanner.scan(dto.getClass());

        if (!scan.personalData() && !scan.legalBasis()) {
            return null;
        }

        com.ia.core.security.model.lgpd.LgpdAuditAccess.OperationType lgpdOperation = mapOperationType(operationType);

        LgpdAuditAccess lgpdRecord = LgpdAuditAccess.builder()
            .userId(null)
            .operacao(lgpdOperation)
            .dataAffected(dataAffected)
            .legalBasis(legalBasis)
            .executionContext(executionContext)
            .sourceIp(sourceIp)
            .operationTimestamp(LocalDateTime.now())
            .logOperationId(null)
            .build();
        lgpdAuditAccessRepository.save(lgpdRecord);

        return null;
    }

    /**
     * Mapeia operação CRUD unificada para OperationType LGPD.
     */
    private com.ia.core.security.model.lgpd.LgpdAuditAccess.OperationType mapOperationType(OperationType type) {
        if (type == null) return com.ia.core.security.model.lgpd.LgpdAuditAccess.OperationType.CREATE;
        String value = type.value();
        return switch (value) {
            case OperationType.INSERT, "CREATE", "CREATED" -> com.ia.core.security.model.lgpd.LgpdAuditAccess.OperationType.CREATE;
            case OperationType.UPDATE, "UPDATED" -> com.ia.core.security.model.lgpd.LgpdAuditAccess.OperationType.UPDATE;
            case OperationType.DELETE, "DELETED" -> com.ia.core.security.model.lgpd.LgpdAuditAccess.OperationType.DELETE;
            case OperationType.READ -> com.ia.core.security.model.lgpd.LgpdAuditAccess.OperationType.READ;
            default -> com.ia.core.security.model.lgpd.LgpdAuditAccess.OperationType.CREATE;
        };
    }

    /**
     * Infere a base legal LGPD a partir da anotação {@code @LgpdLegalBasis} do DTO
     * (campo, tipo ou superclasse, via {@link LgpdAnnotationScanner}); quando
     * ausente, usa o padrão {@code LEGITIMATE_INTEREST}.
     */
    private String inferLegalBasis(Object dto) {
        return LgpdAnnotationScanner.findLegalBasis(dto.getClass())
            .orElse("LEGITIMATE_INTEREST");
    }

    /**
     * Resolve o {@code userId} do registro LGPD: o do contexto quando informado;
     * caso contrário, o código do usuário resolvido (mapa de detalhes ou campo).
     */
    private String resolveUserId(AuditContext<?> context) {
        if (context.getUserId() != null && !context.getUserId().isBlank()) {
            return context.getUserId();
        }
        String fromDetails = context.getUserCodeFromDetails();
        if (fromDetails != null && !fromDetails.isBlank()) {
            return fromDetails;
        }
        return context.getUserCode();
    }

    /**
     * Infere descrição dos dados afetados baseada no DTO.
     */
    private String inferDataAffected(Object dto) {
        return dto.getClass().getSimpleName();
    }

}