package com.ia.core.communication.service.sms;

import com.ia.core.communication.model.mensagem.StatusMensagem;
import com.ia.core.communication.model.mensagem.TipoCanal;
import com.ia.core.communication.service.config.CommunicationConfigurationProvider;
import com.ia.core.communication.service.config.CommunicationProperties;
import com.ia.core.communication.service.mensagem.ResultadoEnvio;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Testes de {@link SmsService}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("SmsService")
class SmsServiceTest {

  private CommunicationProperties properties;
  private SmsService service;

  @BeforeEach
  void setUp() {
    properties = new CommunicationProperties();
    service = new SmsService(new CommunicationConfigurationProvider(properties));
  }

  private static MensagemDTO mensagem() {
    return MensagemDTO.builder()
        .telefoneDestinatario("11999999999")
        .corpoMensagem("Olá")
        .tipoCanal(TipoCanal.SMS)
        .statusMensagem(StatusMensagem.PENDENTE)
        .build();
  }

  @Test
  @DisplayName("deve enviar via Twilio quando configurado")
  void deveEnviarViaTwilio() {
    properties.getSms().setProvider("twilio");

    ResultadoEnvio resultado = service.enviarSms(mensagem());

    assertThat(resultado.isSucesso()).isTrue();
    assertThat(resultado.getMessageId()).startsWith("TWILIO_");
  }

  @Test
  @DisplayName("deve aceitar provider em maiúsculas")
  void deveAceitarProviderMaiusculo() {
    properties.getSms().setProvider("TWILIO");

    assertThat(service.enviarSms(mensagem()).isSucesso()).isTrue();
  }

  @Test
  @DisplayName("deve falhar quando provider não está configurado")
  void deveFalharSemProvider() {
    properties.getSms().setProvider("");

    ResultadoEnvio resultado = service.enviarSms(mensagem());

    assertThat(resultado.isSucesso()).isFalse();
    assertThat(resultado.getErro()).isEqualTo("Provider SMS não configurado");
  }

  @Test
  @DisplayName("deve falhar quando provider é nulo")
  void deveFalharComProviderNulo() {
    properties.getSms().setProvider(null);

    ResultadoEnvio resultado = service.enviarSms(mensagem());

    assertThat(resultado.isSucesso()).isFalse();
  }

  @Test
  @DisplayName("deve falhar quando provider não é suportado")
  void deveFalharComProviderNaoSuportado() {
    properties.getSms().setProvider("outro");

    ResultadoEnvio resultado = service.enviarSms(mensagem());

    assertThat(resultado.isSucesso()).isFalse();
    assertThat(resultado.getErro()).isEqualTo("Provider não suportado: outro");
  }

  @Test
  @DisplayName("deve capturar exceção de configuração")
  void deveCapturarExcecao() {
    CommunicationConfigurationProvider provider =
        mock(CommunicationConfigurationProvider.class);
    when(provider.getCommunicationProperties())
        .thenThrow(new IllegalStateException("config indisponível"));
    SmsService comFalha = new SmsService(provider);

    ResultadoEnvio resultado = comFalha.enviarSms(mensagem());

    assertThat(resultado.isSucesso()).isFalse();
    assertThat(resultado.getErro()).isEqualTo("config indisponível");
  }

  @Test
  @DisplayName("enviar delega para enviarSms")
  void enviarDelega() {
    properties.getSms().setProvider("twilio");

    assertThat(service.enviar(mensagem()).isSucesso()).isTrue();
  }

  @Test
  @DisplayName("validarWebhook aceita SMS")
  void validarWebhook() {
    assertThat(service.validarWebhook("payload", "assinatura")).isTrue();
  }
}
