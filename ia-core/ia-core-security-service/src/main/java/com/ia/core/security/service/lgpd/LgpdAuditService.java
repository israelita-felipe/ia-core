package com.ia.core.security.service.lgpd;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.model.lgpd.LgpdAuditAccess;
import com.ia.core.security.service.model.lgpd.LgpdAuditAccessDTO;
import com.ia.core.security.service.model.lgpd.RopaReportDTO;
import com.ia.core.service.AbstractBaseService;
import com.ia.core.service.CrudService;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.validators.IServiceValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import com.ia.core.security.service.lgpd.port.LgpdAuditAccessRepositoryPort;

/**
 * Serviço para auditoria de operações de tratamento de dados pessoais conforme
 * Artigo 37 da LGPD (registro de operações).
 * <p>
 * Fornece métodos para registrar operações de tratamento e consultar
 * registros de auditoria para relatórios de conformidade.
 * <p>
 * O processamento de auditoria é exposto aos handlers da cadeia de
 * responsabilidade via {@link #log(AuditContext)}: o registro de conformidade
 * LGPD é gravado na mesma transação da trilha técnica genérica, correlacionado
 * pelo {@code logOperationId}.
 * <p>
 * Este serviço NÃO estende os serviços seguros (CrudSecuredBaseService, etc.)
 * para evitar recursão infinita de auditoria (o serviço de auditoria não deve
 * ser auditado).
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdAuditAccess
 * @see LgpdAuditAccessRepository
 * @see LgpdAuditHandler
 */
@Service
public class LgpdAuditService
    extends AbstractBaseService<LgpdAuditAccess, LgpdAuditAccessDTO>
    implements CrudService<LgpdAuditAccess, LgpdAuditAccessDTO> {

    public LgpdAuditService(LgpdAuditServiceConfig config) {
        super(config);
    }

    @Override
    public LgpdAuditAccessRepositoryPort getRepository() {
        return (LgpdAuditAccessRepositoryPort) getConfig().getRepository();
    }

    @Override
    public SearchRequestMapper getSearchRequestMapper() {
        return getConfig().getSearchRequestMapper();
    }

    @Override
    public List<IServiceValidator<LgpdAuditAccessDTO>> getValidators() {
        return getConfig().getValidators();
    }

    @Override
    public LgpdAuditServiceConfig getConfig() {
        return (LgpdAuditServiceConfig) super.getConfig();
    }

    /**
     * Busca registros de auditoria por usuário.
     *
     * @param userId identificador do usuário
     * @return lista de registros
     */
    @Transactional(readOnly = true)
    public List<LgpdAuditAccess> getAuditByUser(String userId) {
        return getRepository().findByUserId(userId);
    }

    /**
     * Busca registros de auditoria por tipo de operação.
     *
     * @param operation tipo de operação
     * @return lista de registros
     */
    @Transactional(readOnly = true)
    public List<LgpdAuditAccess> getAuditByOperation(LgpdAuditAccess.OperationType operation) {
        return getRepository().findByOperacao(operation);
    }

    /**
     * Busca registros de auditoria em um período de tempo.
     *
     * @param start data inicial
     * @param end   data final
     * @return lista de registros
     */
    @Transactional(readOnly = true)
    public List<LgpdAuditAccess> getAuditByPeriod(LocalDateTime start, LocalDateTime end) {
        return getRepository().findByOperationTimestampBetween(start, end);
    }

    /**
     * Gera relatório de operações de tratamento (ROPA) para o período especificado.
     *
     * @param start data inicial
     * @param end   data final
     * @return {@link RopaReportDTO} com as operações do período
     */
    @Transactional(readOnly = true)
    public RopaReportDTO generateRopaReport(LocalDateTime start, LocalDateTime end) {
        List<LgpdAuditAccess> records = getAuditByPeriod(start, end);
        List<RopaReportDTO.OperationEntry> operations = records.stream()
            .map(record -> new RopaReportDTO.OperationEntry(
                record.getOperationTimestamp(), record.getUserId(),
                record.getOperacao(), record.getLegalBasis(),
                record.getExecutionContext()))
            .toList();
        return new RopaReportDTO(start, end, operations.size(), operations);
    }

    // ========== Processamento da cadeia de auditoria ==========

    /**
     * Processa um contexto de auditoria e grava o registro de conformidade LGPD
     * ({@link LgpdAuditAccess}) correlacionado ao {@code logOperationId} já
     * gravado pela trilha técnica genérica ({@link LogOperationHandler}).
     * <p>
     * O registro só é gravado quando a classe auditável do contexto possui
     * campos ou tipo anotados com {@code @LgpdPersonalData} ou
     * {@code @LgpdLegalBasis}; caso contrário, retorna {@code null} sem escrever
     * nada. A classe auditável é resolvida por
     * {@link AuditContext#resolveAuditClass()}: instância em
     * {@code newValue}/{@code oldValue} ou {@code entityType} (canonical name)
     * em leituras, onde não há instância do DTO.
     * <p>
     * O DTO é montado a partir do contexto e persistido pelo fluxo padrão do
     * serviço ({@code save(dto)}), na mesma transação da modificação auditada,
     * sem criar um novo log genérico (evita log duplicado e garante atomicidade
     * com a entidade). Em leituras, é chamado pela
     * {@link LgpdReadAuditService} dentro de uma transação própria
     * ({@code REQUIRES_NEW}), pois a consulta original é somente leitura.
     *
     * @param context contexto de auditoria com os valores antes/depois da operação
     * @return registro LGPD persistido, ou {@code null} quando não há tratamento
     * de dado pessoal a registrar
     */
    @Transactional
    public LgpdAuditAccessDTO log(AuditContext<?> context) {
        LgpdAuditAccessDTO record = buildRecord(context);
        if (record == null) {
            return null;
        }
        return log(record);
    }

    /**
     * Grava um registro de conformidade LGPD já construído.
     * <p>
     * Este é o ponto de entrada principal do serviço: não conhece
     * {@link AuditContext}, apenas persiste o DTO recebido. A construção do DTO
     * a partir do contexto é responsabilidade dos chamadores
     * ({@link #log(AuditContext)} ou handlers da cadeia de auditoria).
     *
     * @param record DTO de auditoria LGPD já construído
     * @return registro persistido
     */
    @Transactional
    public LgpdAuditAccessDTO log(LgpdAuditAccessDTO record) {
        if (record == null) {
            throw new IllegalArgumentException("LgpdAuditAccessDTO não pode ser nulo");
        }
        return save(record);
    }

    /**
     * Constrói um {@link LgpdAuditAccessDTO} a partir de um {@link AuditContext}.
     * <p>
     * Resolve a classe auditável, verifica anotações LGPD, infere base legal e
     * monta o DTO. Retorna {@code null} quando a classe não possui dado pessoal
     * a registrar.
     *
     * @param context contexto de auditoria
     * @return DTO pronto para persistência, ou null quando não há tratamento LGPD
     */
    public LgpdAuditAccessDTO buildRecord(AuditContext<?> context) {
        if (context == null) {
            throw new IllegalArgumentException("AuditContext não pode ser nulo");
        }

        // Resolve a classe auditável: newValue (inserção/atualização), oldValue
        // (exclusão) ou entityType em leituras (sem instância do DTO).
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

        String dataAffected = context.getDataAffected();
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
            .operationTimestamp(context.getTimestamp() != null ? context.getTimestamp() : LocalDateTime.now())
            .logOperationId(context.getLogOperationId())
            .build();
    }

    /**
     * Mapeia a operação CRUD unificada para {@link LgpdAuditAccess.OperationType}.
     */
    private LgpdAuditAccess.OperationType mapOperationType(OperationType type) {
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
    private String inferLegalBasis(Class<?> auditClass) {
        return LgpdAnnotationScanner.findLegalBasis(auditClass)
            .orElse("LEGITIMATE_INTEREST");
    }

    /**
     * Resolve o {@code userId} do registro LGPD: o do contexto quando informado;
     * caso contrário, o código do usuário do mapa de detalhes ou o campo do contexto.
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
}
