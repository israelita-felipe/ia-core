package com.ia.core.security.service.lgpd;

import com.ia.core.security.model.lgpd.LgpdAuditAccess;
import com.ia.core.service.repository.BaseEntityRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositório para entidade {@link LgpdAuditAccess}.
 * <p>
 * Fornece operações de consulta para auditoria de tratamento de dados
 * pessoais conforme Artigo 37 da LGPD.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdAuditAccess
 * @see BaseEntityRepository
 */
@Repository
public interface LgpdAuditAccessRepository extends BaseEntityRepository<LgpdAuditAccess>,
    JpaSpecificationExecutor<LgpdAuditAccess> {

    /**
     * Busca registros de auditoria por usuário.
     *
     * @param userId identificador do usuário
     * @return lista de registros
     */
    List<LgpdAuditAccess> findByUserId(@Param("userId") String userId);

    /**
     * Busca registros de auditoria por tipo de operação.
     *
     * @param operacao tipo de operação (campo {@code operation})
     * @return lista de registros
     */
    List<LgpdAuditAccess> findByOperacao(@Param("operacao") com.ia.core.security.model.lgpd.LgpdAuditAccess.OperationType operacao);

    /**
     * Busca registros de auditoria em um período de tempo.
     *
     * @param start data inicial
     * @param end   data final
     * @return lista de registros
     */
    List<LgpdAuditAccess> findByOperationTimestampBetween(
        @Param("start") java.time.LocalDateTime start,
        @Param("end") java.time.LocalDateTime end);

    /**
     * Busca registro de auditoria pelo ID do log genérico correlacionado.
     *
     * @param logOperationId ID do log genérico (LOG_OPERATION)
     * @return registro LGPD correlacionado, ou vazio se não houver correlação
     */
    java.util.Optional<LgpdAuditAccess> findByLogOperationId(@Param("logOperationId") Long logOperationId);
}