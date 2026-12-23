package com.ia.core.flyway.service;

import com.ia.core.flyway.service.configuracao.FlywayConfiguration;
import com.ia.core.flyway.service.configuracao.FlywayConfigurationProvider;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.flyway.autoconfigure.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;

import javax.sql.DataSource;

/**
 * Configuração dos beans de execução do Flyway.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@RequiredArgsConstructor
public abstract class CoreFlywayConfiguration {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CoreFlywayConfiguration.class);


    @Getter
    private final FlywayConfigurationProvider flywayConfigurationProvider;

    @Bean
    FlywayConfiguration createFlywayConfig(DataSource ds) {
        return new FlywayConfiguration(ds, flywayConfigurationProvider);
    }

    @Bean
    FlywayMigrationStrategy flywayMigrationStrategy(DataSource dataSource) {
        return new MultiFlywayMigrationStrategy(flywayConfigurationProvider, dataSource);
    }
}
