package com.ia.core.flyway.service.configuracao;

import lombok.NonNull;
import org.flywaydb.core.api.configuration.ClassicConfiguration;

import javax.sql.DataSource;

/**
 * Holder da instância de {@link Flyway} usada pelo módulo.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class FlywayConfiguration extends ClassicConfiguration {

    private final @NonNull FlywayConfigurationProvider configurationProvider;
    private final @NonNull DataSource dataSource;

    public FlywayConfiguration(@NonNull DataSource dataSource, @NonNull FlywayConfigurationProvider configurationProvider) {
        super();
        this.dataSource = dataSource;
        this.configurationProvider = configurationProvider;
    }

    /**
     * Recarrega a instância do Flyway a partir da configuração atual.
     */
    public void refresh() {
        configure(configurationProvider.getProperties());
        setDataSource(dataSource);
    }
}
