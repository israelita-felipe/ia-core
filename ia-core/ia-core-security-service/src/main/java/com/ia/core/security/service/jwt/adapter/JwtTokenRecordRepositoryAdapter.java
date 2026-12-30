package com.ia.core.security.service.jwt.adapter;

import com.ia.core.security.model.jwt.JwtTokenRecord;
import com.ia.core.security.model.jwt.JwtTokenStatus;
import com.ia.core.security.service.jwt.JwtTokenRecordRepository;
import com.ia.core.security.service.jwt.port.JwtTokenRecordRepositoryPort;
import com.ia.core.service.adapter.AbstractJpaRepositoryAdapter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Adaptador JPA para {@link JwtTokenRecordRepositoryPort}.
 * <p>
 * Implementa a porta de persistência de tokens JWT delegando ao
 * {@link JwtTokenRecordRepository} (Spring Data JPA).
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see JwtTokenRecordRepositoryPort
 * @see JwtTokenRecordRepository
 * @see AbstractJpaRepositoryAdapter
 */
@ConditionalOnClass(JpaRepository.class)
@Component
public class JwtTokenRecordRepositoryAdapter
    extends AbstractJpaRepositoryAdapter<JwtTokenRecord, JwtTokenRecordRepository>
    implements JwtTokenRecordRepositoryPort {

    private final JwtTokenRecordRepository jpaRepository;

    /**
     * Construtor com injeção de dependências.
     *
     * @param jpaRepository repositório Spring Data subjacente
     */
    public JwtTokenRecordRepositoryAdapter(JwtTokenRecordRepository jpaRepository) {
        super(jpaRepository);
        this.jpaRepository = jpaRepository;
    }

    /**
     * Retorna o repositório JPA subjacente.
     *
     * @return repositório JPA de {@link JwtTokenRecord}
     */
    public JwtTokenRecordRepository getJpaRepository() {
        return jpaRepository;
    }

    @Override
    public Optional<JwtTokenRecord> findByJti(String jti) {
        return jpaRepository.findByJti(jti);
    }

    @Override
    public List<JwtTokenRecord> findBySub(String sub) {
        return jpaRepository.findBySub(sub);
    }

    @Override
    public List<JwtTokenRecord> findBySubAndStatus(String sub, JwtTokenStatus status) {
        return jpaRepository.findBySubAndStatus(sub, status);
    }

    @Override
    public List<JwtTokenRecord> findByClientId(String clientId) {
        return jpaRepository.findByClientId(clientId);
    }

    @Override
    public List<JwtTokenRecord> findByStatus(JwtTokenStatus status) {
        return jpaRepository.findByStatus(status);
    }

    @Override
    public List<JwtTokenRecord> findByExpBefore(Instant exp) {
        return jpaRepository.findByExpBefore(exp);
    }
}
