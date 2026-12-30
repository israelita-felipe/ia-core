package com.ia.core.quartz.service.job;

import com.ia.core.quartz.service.AbstractJob;
import com.ia.core.security.service.jwt.JwtTokenRegistry;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;

/**
 * Job Quartz que marca como {@code EXPIRED} os tokens JWT {@code ACTIVE}
 * cuja expiração ({@code exp}) já passou.
 * <p>
 * Vive no módulo {@code ia-core-quartz-service} para reutilizar a base
 * {@link AbstractJob} e a infraestrutura Quartz, injetando o
 * {@link JwtTokenRegistry} do módulo de segurança.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see JwtTokenRegistry#expireTokensBefore(Instant)
 */
public class JwtTokenExpirationJob extends AbstractJob {

    private JwtTokenRegistry registry;

    @Autowired
    public void setRegistry(JwtTokenRegistry registry) {
        this.registry = registry;
    }

    @Override
    protected void executeJob(JobExecutionContext context)
            throws JobExecutionException {
        if (registry == null) {
            return;
        }
        int expirados = registry.expireTokensBefore(Instant.now());
        org.slf4j.LoggerFactory.getLogger(JwtTokenExpirationJob.class)
                .info("JWT_TOKEN_EXPIRATION_JOB tokens_expirados={} instante={}", expirados, Instant.now());
    }
}
