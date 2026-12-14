package com.ia.core.security.service.lgpd;

import com.ia.core.model.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Entidade de teste para {@link AuditChainRollbackIntegrationTest}: representa
 * a entidade de negócio modificada na mesma transação dos logs de auditoria.
 * Classe top-level para ser registrada pelo {@code @EntityScan} do teste.
 */
@Entity
@Table(name = "AUDIT_ROLLBACK_TEST_ENTITY")
public class AuditRollbackTestEntity extends BaseEntity {

    private String nome;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
}
