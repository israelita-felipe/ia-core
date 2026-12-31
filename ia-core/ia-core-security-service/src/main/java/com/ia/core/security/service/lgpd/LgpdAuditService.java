package com.ia.core.security.service.lgpd;

import com.ia.core.security.model.lgpd.LgpdAuditAccess;
import com.ia.core.security.service.model.lgpd.LgpdAuditAccessDTO;
import com.ia.core.security.service.model.lgpd.RopaReportDTO;
import com.ia.core.service.AbstractBaseService;
import com.ia.core.service.CrudService;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.validators.IServiceValidator;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import com.ia.core.security.service.lgpd.port.LgpdAuditAccessRepositoryPort;
import com.ia.core.service.annotations.TransactionalReadOnly;
import com.ia.core.service.annotations.TransactionalWrite;

/**
 * Serviço para auditoria de operações de tratamento de dados pessoais conforme
 * Artigo 37 da LGPD (registro de operações).
 * <p>
 * Fornece métodos para persistir e consultar registros de auditoria para
 * relatórios de conformidade. O ponto de entrada de escrita é
 * {@link #log(LgpdAuditAccessDTO)}: o serviço não conhece {@link AuditContext}
 * nem regras de detecção/construção do registro, que pertencem aos handlers da
 * cadeia de auditoria ({@link AbstractLgpdAuditHandler}).
 * <p>
 * Este serviço NÃO estende os serviços seguros (CrudSecuredBaseService, etc.)
 * para evitar recursão infinita de auditoria (o serviço de auditoria não deve
 * ser auditado).
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdAuditAccess
 * @see AbstractLgpdAuditHandler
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
    @TransactionalReadOnly
    public List<LgpdAuditAccess> getAuditByUser(String userId) {
        return getRepository().findByUserId(userId);
    }

    /**
     * Busca registros de auditoria por tipo de operação.
     *
     * @param operation tipo de operação
     * @return lista de registros
     */
    @TransactionalReadOnly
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
    @TransactionalReadOnly
    public List<LgpdAuditAccess> getAuditByPeriod(LocalDateTime start, LocalDateTime end) {
        return getRepository().findByOperationTimestampBetween(start, end);
    }

    /**
     * Gera relatório de operações de tratamento (ROPA) para o período especificado.
     *
     * @param start data inicial
     * @param end   data final
     * @return RopaReportDTO com as operações do período
     */
    @TransactionalReadOnly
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
     * Grava um registro de conformidade LGPD já construído pelos handlers da
     * cadeia de auditoria, sem conhecer {@link AuditContext}.
     *
     * @param record DTO de auditoria LGPD já construído
     * @return registro persistido
     */
    @TransactionalWrite
    public LgpdAuditAccessDTO log(LgpdAuditAccessDTO record) {
        if (record == null) {
            throw new IllegalArgumentException("LgpdAuditAccessDTO não pode ser nulo");
        }
        return save(record);
    }
}
