package com.ia.core.communication.service.config;

import com.ia.core.communication.model.CommunicationModel;
import com.ia.core.model.configuracao.ConfiguracaoSistema;
import com.ia.core.service.configuracao.dto.ConfiguracaoSistemaDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes de {@link CommunicationConfigurationProvider}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("CommunicationConfigurationProvider")
class CommunicationConfigurationProviderTest {

  private CommunicationProperties properties;
  private CommunicationConfigurationProvider provider;

  @BeforeEach
  void setUp() {
    properties = new CommunicationProperties();
    provider = new CommunicationConfigurationProvider(properties);
  }

  private static ConfiguracaoSistemaDTO<?> config(String chave, String valor) {
    return ConfiguracaoSistemaDTO.<ConfiguracaoSistema>builder()
        .chave(chave)
        .valor(valor)
        .build();
  }

  @Nested
  @DisplayName("Construção")
  class Construcao {

    @Test
    @DisplayName("deve montar uma configuração para cada propriedade conhecida")
    void deveMontarConfiguracoes() {
      List<ConfiguracaoSistemaDTO<?>> configurations = provider.getConfigurations();

      assertThat(configurations).hasSize(51);
      assertThat(configurations).extracting(ConfiguracaoSistemaDTO::getChave)
          .contains(CommunicationPropertiesConstants.SMS_ENABLED,
              CommunicationPropertiesConstants.EMAIL_HOST,
              CommunicationPropertiesConstants.WHATSAPP_API_KEY,
              CommunicationPropertiesConstants.TELEGRAM_BOT_TOKEN,
              CommunicationPropertiesConstants.FACEBOOK_PAGE_ID,
              CommunicationPropertiesConstants.TWITTER_X_ACCESS_TOKEN,
              CommunicationPropertiesConstants.INSTAGRAM_PAGE_ID,
              CommunicationPropertiesConstants.NOTIFICATION_RETRY_DELAY);
      assertThat(configurations).allSatisfy(c -> assertThat(c.getModulo())
          .isEqualTo(CommunicationModel.NAME));
    }

    @Test
    @DisplayName("deve expor as propriedades e o Properties interno")
    void deveExporPropriedades() {
      assertThat(provider.getCommunicationProperties()).isSameAs(properties);
      assertThat(provider.getProperties())
          .containsEntry(CommunicationPropertiesConstants.EMAIL_HOST, "localhost")
          .containsEntry(CommunicationPropertiesConstants.SMS_PROVIDER, "twilio")
          .containsEntry(CommunicationPropertiesConstants.TELEGRAM_ENABLE_HTML, "true");
    }

    @Test
    @DisplayName("deve retornar o nome do módulo Communication")
    void deveRetornarModulo() {
      assertThat(provider.getModulo()).isEqualTo(CommunicationModel.NAME);
    }
  }

  @Nested
  @DisplayName("validar")
  class Validar {

    @Test
    @DisplayName("deve ignorar chave desconhecida")
    void deveIgnorarChaveDesconhecida() {
      assertThatCode(() -> provider.validar(config("chave.inexistente", "x")))
          .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("deve aceitar timeout e porta válidos")
    void deveAceitarValoresValidos() {
      assertThatCode(() -> provider.validar(
          config(CommunicationPropertiesConstants.SMS_TIMEOUT, "30000")))
          .doesNotThrowAnyException();
      assertThatCode(() -> provider.validar(
          config(CommunicationPropertiesConstants.EMAIL_PORT, "65535")))
          .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("deve aceitar timeout e porta nulos")
    void deveAceitarValoresNulos() {
      assertThatCode(() -> provider.validar(
          config(CommunicationPropertiesConstants.SMS_TIMEOUT, null)))
          .doesNotThrowAnyException();
      assertThatCode(() -> provider.validar(
          config(CommunicationPropertiesConstants.EMAIL_PORT, null)))
          .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("deve rejeitar timeout e porta fora da faixa")
    void deveRejeitarValoresForaDaFaixa() {
      assertThatThrownBy(() -> provider.validar(
          config(CommunicationPropertiesConstants.SMS_TIMEOUT, "0")))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("entre 1 e 65535");
      assertThatThrownBy(() -> provider.validar(
          config(CommunicationPropertiesConstants.EMAIL_PORT, "65536")))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("entre 1 e 65535");
    }

    @Test
    @DisplayName("deve rejeitar timeout e porta não numéricos")
    void deveRejeitarValoresNaoNumericos() {
      assertThatThrownBy(() -> provider.validar(
          config(CommunicationPropertiesConstants.SMS_TIMEOUT, "abc")))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("Valor inválido");
      assertThatThrownBy(() -> provider.validar(
          config(CommunicationPropertiesConstants.EMAIL_PORT, "abc")))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("Valor inválido");
    }

    @Test
    @DisplayName("deve validar chaves booleanas com e sem valor")
    void deveValidarBooleanos() {
      assertThatCode(() -> provider.validar(
          config(CommunicationPropertiesConstants.EMAIL_ENABLED, "true")))
          .doesNotThrowAnyException();
      assertThatCode(() -> provider.validar(
          config(CommunicationPropertiesConstants.TELEGRAM_ENABLE_HTML, null)))
          .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("deve aceitar inteiros não negativos")
    void deveAceitarInteirosNaoNegativos() {
      assertThatCode(() -> provider.validar(
          config(CommunicationPropertiesConstants.EMAIL_CONNECTION_TIMEOUT, "0")))
          .doesNotThrowAnyException();
      assertThatCode(() -> provider.validar(
          config(CommunicationPropertiesConstants.NOTIFICATION_RETRY_ATTEMPTS, "5")))
          .doesNotThrowAnyException();
      assertThatCode(() -> provider.validar(
          config(CommunicationPropertiesConstants.TELEGRAM_TIMEOUT, null)))
          .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("deve rejeitar inteiros negativos ou não numéricos")
    void deveRejeitarInteirosInvalidos() {
      assertThatThrownBy(() -> provider.validar(
          config(CommunicationPropertiesConstants.EMAIL_WRITE_TIMEOUT, "-1")))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("não negativo");
      assertThatThrownBy(() -> provider.validar(
          config(CommunicationPropertiesConstants.EMAIL_READ_TIMEOUT, "xyz")))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("Valor inválido");
    }

    @Test
    @DisplayName("deve aceitar chave conhecida sem regra específica")
    void deveAceitarChaveSemRegra() {
      assertThatCode(() -> provider.validar(
          config(CommunicationPropertiesConstants.EMAIL_HOST, "smtp.example.com")))
          .doesNotThrowAnyException();
    }
  }

  @Nested
  @DisplayName("aplicar")
  class Aplicar {

    @Test
    @DisplayName("deve aplicar todas as chaves conhecidas nas propriedades")
    void deveAplicarTodasAsChaves() {
      for (ConfiguracaoSistemaDTO<?> config : List.copyOf(provider.getConfigurations())) {
        assertThatCode(() -> provider.aplicar(config)).doesNotThrowAnyException();
      }

      assertThat(properties.getEmail().getHost()).isEqualTo("localhost");
      assertThat(properties.getEmail().getPort()).isEqualTo(587);
      assertThat(properties.getSms().getTimeout()).isEqualTo(30000);
      assertThat(properties.getTelegram().getTimeout()).isEqualTo(30000);
      assertThat(properties.getNotification().getRetryDelay()).isEqualTo(5000L);
      assertThat(provider.getProperties())
          .containsEntry(CommunicationPropertiesConstants.NOTIFICATION_RETRY_DELAY, "5000");
    }

    @Test
    @DisplayName("deve aplicar valores alterados e reconstruir o Properties")
    void deveAplicarValoresAlterados() {
      provider.aplicar(config(CommunicationPropertiesConstants.EMAIL_HOST, "smtp.novo.com"));
      provider.aplicar(config(CommunicationPropertiesConstants.NOTIFICATION_RETRY_DELAY, "1500"));
      provider.aplicar(config(CommunicationPropertiesConstants.TELEGRAM_ENABLED, "true"));

      assertThat(properties.getEmail().getHost()).isEqualTo("smtp.novo.com");
      assertThat(properties.getNotification().getRetryDelay()).isEqualTo(1500L);
      assertThat(properties.getTelegram().isEnabled()).isTrue();
      assertThat(provider.getProperties())
          .containsEntry(CommunicationPropertiesConstants.EMAIL_HOST, "smtp.novo.com")
          .containsEntry(CommunicationPropertiesConstants.NOTIFICATION_RETRY_DELAY, "1500")
          .containsEntry(CommunicationPropertiesConstants.TELEGRAM_ENABLED, "true");
    }

    @Test
    @DisplayName("deve ignorar chave desconhecida")
    void deveIgnorarChaveDesconhecida() {
      assertThatCode(() -> provider.aplicar(config("chave.desconhecida", "valor")))
          .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("deve propagar erro de validação antes de aplicar")
    void devePropagarErroDeValidacao() {
      assertThatThrownBy(() -> provider.aplicar(
          config(CommunicationPropertiesConstants.SMS_TIMEOUT, "invalido")))
          .isInstanceOf(IllegalArgumentException.class);
    }
  }
}
