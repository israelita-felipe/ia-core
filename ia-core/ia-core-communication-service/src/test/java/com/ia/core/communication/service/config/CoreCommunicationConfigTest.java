package com.ia.core.communication.service.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de {@link CoreCommunicationConfig}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("CoreCommunicationConfig")
class CoreCommunicationConfigTest {

  @Test
  @DisplayName("deve expor o provider de configuração")
  void deveExporProvider() {
    CommunicationConfigurationProvider provider =
        new CommunicationConfigurationProvider(new CommunicationProperties());

    CoreCommunicationConfig config = new CoreCommunicationConfig(provider);

    assertThat(config.getCommunicationConfigurationProvider()).isSameAs(provider);
  }
}
