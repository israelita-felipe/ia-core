package com.ia.core.security.service.lgpd;

import com.ia.core.model.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Entidade de teste para {@link LgpdReadAuditIntegrationTest}: representa a
 * entidade de negócio lida pelos serviços seguros. Classe top-level para ser
 * registrada pelo {@code @EntityScan} do teste.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Entity
@Table(name = "READ_AUDIT_TEST_ENTITY")
public class ReadAuditTestEntity extends BaseEntity {

    private String nome;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
}
