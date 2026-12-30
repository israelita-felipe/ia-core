package com.ia.core.security.service.jwt;

import com.ia.core.security.model.jwt.JwtTokenRecord;
import com.ia.core.security.model.jwt.JwtTokenStatus;
import com.ia.core.security.service.jwt.port.JwtTokenRecordRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Implementação do contrato {@link JwtTokenRegistry} sobre
 * {@link JwtTokenRecordRepositoryPort}.
 * <p>
 * Persiste e consulta registros de tokens JWT emitidos, fornecendo a base para
 * revogação, rotação e validação offline. A camada de cache (Caffeine) é
 * integrada em {@code JwtTokenValidationService} (Fase 5) e aqui delegada ao
 * repositório até que a configuração de cache esteja ativa.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see JwtTokenRegistry
 * @see JwtTokenRecordRepositoryPort
 * @see JwtTokenRecord
 */
@Service
public class JwtTokenRegistryService implements JwtTokenRegistry {

    private final JwtTokenRecordRepositoryPort repository;

    public JwtTokenRegistryService(JwtTokenRecordRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public JwtTokenRecord register(String jti, String sub, String clientId, String tipo,
                                   Instant issuedAt, Instant expiresAt, String scopes,
                                   String tokenHash, String metadata) {
        JwtTokenRecord record = JwtTokenRecord.builder()
            .jti(jti)
            .sub(sub)
            .clientId(clientId)
            .tipo(tipo)
            .iat(issuedAt)
            .exp(expiresAt)
            .scopes(scopes)
            .tokenHash(tokenHash)
            .metadata(metadata)
            .status(JwtTokenStatus.ACTIVE)
            .build();
        return repository.save(record);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<JwtTokenRecord> findByJti(String jti) {
        return repository.findByJti(jti);
    }

    @Override
    @Transactional(readOnly = true)
    public List<JwtTokenRecord> findBySub(String sub) {
        return repository.findBySub(sub);
    }

    @Override
    @Transactional
    public boolean revokeByJti(String jti, String reason, String by) {
        Optional<JwtTokenRecord> optional = repository.findByJti(jti);
        if (optional.isEmpty()) {
            return false;
        }
        JwtTokenRecord record = optional.get();
        if (record.getStatus() != JwtTokenStatus.ACTIVE) {
            return false;
        }
        revoke(record, reason, by);
        return true;
    }

    @Override
    @Transactional
    public int revokeBySub(String sub, String reason, String by) {
        List<JwtTokenRecord> records = repository.findBySubAndStatus(sub, JwtTokenStatus.ACTIVE);
        int revogados = 0;
        for (JwtTokenRecord record : records) {
            revoke(record, reason, by);
            revogados++;
        }
        return revogados;
    }

    @Override
    @Transactional
    public int revokeByClientId(String clientId, String reason, String by) {
        List<JwtTokenRecord> records = repository.findByClientId(clientId);
        int revogados = 0;
        for (JwtTokenRecord record : records) {
            if (record.getStatus() == JwtTokenStatus.ACTIVE) {
                revoke(record, reason, by);
                revogados++;
            }
        }
        return revogados;
    }

    @Override
    @Transactional
    public int revokeByScope(String scope, String reason, String by) {
        List<JwtTokenRecord> records = repository.findByStatus(JwtTokenStatus.ACTIVE);
        int revogados = 0;
        for (JwtTokenRecord record : records) {
            if (contemEscopo(record.getScopes(), scope)) {
                revoke(record, reason, by);
                revogados++;
            }
        }
        return revogados;
    }

    @Override
    @Transactional
    public boolean updateStatus(String jti, JwtTokenStatus status) {
        Optional<JwtTokenRecord> optional = repository.findByJti(jti);
        if (optional.isEmpty()) {
            return false;
        }
        JwtTokenRecord record = optional.get();
        record.setStatus(status);
        repository.save(record);
        return true;
    }

    @Override
    @Transactional
    public int expireTokensBefore(Instant before) {
        List<JwtTokenRecord> expirados = repository.findByExpBefore(before);
        int expiradosCount = 0;
        for (JwtTokenRecord record : expirados) {
            if (record.getStatus() == JwtTokenStatus.ACTIVE) {
                record.setStatus(JwtTokenStatus.EXPIRED);
                record.setRevokedAt(Instant.now());
                record.setRevokedReason("expiracao");
                record.setRevokedBy("scheduler");
                repository.save(record);
                expiradosCount++;
            }
        }
        return expiradosCount;
    }

    @Override
    @Transactional
    public boolean updateExpiration(String jti, Instant newExp) {
        Optional<JwtTokenRecord> optional = repository.findByJti(jti);
        if (optional.isEmpty()) {
            return false;
        }
        JwtTokenRecord record = optional.get();
        record.setExp(newExp);
        repository.save(record);
        return true;
    }

    private void revoke(JwtTokenRecord record, String reason, String by) {
        record.setStatus(JwtTokenStatus.REVOKED);
        record.setRevokedAt(Instant.now());
        record.setRevokedReason(reason);
        record.setRevokedBy(by);
        repository.save(record);
    }

    private boolean contemEscopo(String scopes, String scope) {
        if (scopes == null || scope == null || scope.isBlank()) {
            return false;
        }
        return scopes.contains(scope);
    }
}
