package com.ia.core.security.service.jwt;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.ia.core.security.service.jwt.JwtTokenRegistry;
import com.ia.core.security.service.jwt.JwtTokenRegistryService;
import com.ia.core.security.service.jwt.JwtTokenValidationService;
import com.ia.core.security.service.jwt.adapter.JwtTokenRecordRepositoryAdapter;
import com.ia.core.security.service.jwt.port.JwtTokenRecordRepositoryPort;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.data.jpa.autoconfigure.DataJpaRepositoriesAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.transaction.autoconfigure.TransactionAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Configuração de teste compartilhada para os testes de integração de
 * persistência/validação de tokens JWT em H2 em memória.
 * <p>
 * Expõe os beans necessários a esses testes sem depender de classes de teste
 * fechadas (package-private) de outros arquivos de teste.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see JwtTokenRecordRepositoryPort
 * @see JwtTokenRegistry
 * @see JwtTokenValidationService
 */
@Configuration
@ImportAutoConfiguration({
    DataSourceAutoConfiguration.class,
    HibernateJpaAutoConfiguration.class,
    DataJpaRepositoriesAutoConfiguration.class,
    TransactionAutoConfiguration.class
})
@EnableTransactionManagement
@EntityScan(basePackages = "com.ia.core.security.model.jwt")
@EnableJpaRepositories(basePackages = "com.ia.core.security.service.jwt")
public class JwtTestIntegrationConfig {

    @Bean
    public JwtTokenRecordRepositoryPort jwtTokenRecordRepositoryPort(JwtTokenRecordRepository repository) {
        return new JwtTokenRecordRepositoryAdapter(repository);
    }

    @Bean
    public JwtTokenRegistry jwtTokenRegistry(JwtTokenRecordRepositoryPort repositoryPort) {
        return new JwtTokenRegistryService(repositoryPort);
    }

    @Bean
    public JwtTokenValidationService jwtTokenValidationService(JwtTokenRegistry registry) {
        return new JwtTokenValidationService(registry, Caffeine.newBuilder().build());
    }
}
