package com.ia.core.flyway.service.configuracao;

import lombok.NonNull;
import org.flywaydb.core.api.configuration.ClassicConfiguration;

import javax.sql.DataSource;

public class FlywayConfiguration extends ClassicConfiguration {

    private final @NonNull FlywayConfigurationProvider configurationProvider;
    private final @NonNull DataSource dataSource;

    public FlywayConfiguration(@NonNull DataSource dataSource, @NonNull FlywayConfigurationProvider configurationProvider) {
        super();
        this.dataSource = dataSource;
        this.configurationProvider = configurationProvider;
    }

    public void refresh() {
        configure(configurationProvider.getProperties());
        setDataSource(dataSource);
    }
}
