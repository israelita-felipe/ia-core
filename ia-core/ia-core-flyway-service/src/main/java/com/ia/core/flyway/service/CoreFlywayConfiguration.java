package com.ia.core.flyway.service;

import com.ia.core.flyway.service.configuracao.FlywayConfiguration;
import com.ia.core.flyway.service.configuracao.FlywayConfigurationProvider;
import com.ia.core.flyway.service.configuracao.FlywayProperties;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.flyway.autoconfigure.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;

import javax.sql.DataSource;

@Slf4j
@RequiredArgsConstructor
public abstract class CoreFlywayConfiguration {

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
