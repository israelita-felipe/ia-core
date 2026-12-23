package com.ia.core.communication.service.whatsapp;

import com.ia.core.communication.model.mensagem.StatusMensagem;
import com.ia.core.communication.model.mensagem.TipoCanal;
import com.ia.core.communication.service.config.CommunicationConfigurationProvider;
import com.ia.core.communication.service.config.CommunicationProperties;
import com.ia.core.communication.service.mensagem.ResultadoEnvio;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes de {@link WhatsAppService}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("WhatsAppService")
class WhatsAppServiceTest {

  @Mock
  private WhatsAppClient whatsAppClient;

  private CommunicationProperties properties;
  private WhatsAppService service;

  @BeforeEach
  void setUp() {
    properties = new CommunicationProperties();
    properties.getWhatsapp().setApiKey("token");
    properties.getWhatsapp().setPhoneNumberId("phone-id");
    properties.getWhatsapp().setApiUrl("https://graph.example.com/v18.0");
    service = new WhatsAppService(whatsAppClient,
        new CommunicationConfigurationProvider(properties));
  }

  private static MensagemDTO mensagem() {
    return MensagemDTO.builder()
        .telefoneDestinatario("5511999999999")
        .corpoMensagem("Olá")
        .tipoCanal(TipoCanal.WHATSAPP)
        .statusMensagem(StatusMensagem.PENDENTE)
        .build();
  }

  @Nested
  @DisplayName("enviarMensagem")
  class EnviarMensagem {

    @Test
    @DisplayName("deve enviar e extrair id externo da resposta")
    void deveEnviarComIdExterno() {
      when(whatsAppClient.sendMessage(anyString(), any()))
          .thenReturn(Map.of("messages", List.of(Map.of("id", "wamid.1"))));

      MensagemDTO resultado = service.enviarMensagem(mensagem());

      assertThat(resultado.getStatusMensagem()).isEqualTo(StatusMensagem.ENVIADA);
      assertThat(resultado.getIdExterno()).isEqualTo("wamid.1");
      assertThat(resultado.getDataEnvio()).isNotNull();
    }

    @Test
    @DisplayName("deve montar o request com o corpo da mensagem")
    void deveMontarRequest() {
      when(whatsAppClient.sendMessage(anyString(), any()))
          .thenReturn(Map.of("messages", List.of(Map.of("id", "wamid.1"))));

      service.enviarMensagem(mensagem());

      ArgumentCaptor<WhatsAppMessageRequest> captor =
          ArgumentCaptor.forClass(WhatsAppMessageRequest.class);
      verify(whatsAppClient).sendMessage(anyString(), captor.capture());
      assertThat(captor.getValue().messaging_product()).isEqualTo("whatsapp");
      assertThat(captor.getValue().to()).isEqualTo("5511999999999");
      assertThat(captor.getValue().type()).isEqualTo("text");
      assertThat(captor.getValue().text()).containsEntry("body", "Olá");
    }

    @Test
    @DisplayName("deve usar corpo vazio quando corpo é nulo")
    void deveUsarCorpoVazio() {
      when(whatsAppClient.sendMessage(anyString(), any()))
          .thenReturn(Map.of("messages", List.of(Map.of("id", "wamid.1"))));
      MensagemDTO mensagem = mensagem();
      mensagem.setCorpoMensagem(null);

      service.enviarMensagem(mensagem);

      ArgumentCaptor<WhatsAppMessageRequest> captor =
          ArgumentCaptor.forClass(WhatsAppMessageRequest.class);
      verify(whatsAppClient).sendMessage(anyString(), captor.capture());
      assertThat(captor.getValue().text()).containsEntry("body", "");
    }

    @Test
    @DisplayName("deve considerar enviada quando resposta não tem messages")
    void deveConsiderarEnviadaSemMessages() {
      when(whatsAppClient.sendMessage(anyString(), any())).thenReturn(Map.of("ok", true));

      MensagemDTO resultado = service.enviarMensagem(mensagem());

      assertThat(resultado.getStatusMensagem()).isEqualTo(StatusMensagem.ENVIADA);
      assertThat(resultado.getIdExterno()).isNull();
    }

    @Test
    @DisplayName("deve marcar falha quando resposta é nula")
    void deveMarcarFalhaComRespostaNula() {
      when(whatsAppClient.sendMessage(anyString(), any())).thenReturn(null);

      MensagemDTO resultado = service.enviarMensagem(mensagem());

      assertThat(resultado.getStatusMensagem()).isEqualTo(StatusMensagem.FALHA);
      assertThat(resultado.getMotivoFalha()).contains("Erro ao enviar mensagem");
    }

    @Test
    @DisplayName("deve marcar falha quando credenciais não estão configuradas")
    void deveMarcarFalhaSemCredenciais() {
      properties.getWhatsapp().setApiKey("");

      MensagemDTO resultado = service.enviarMensagem(mensagem());

      assertThat(resultado.getStatusMensagem()).isEqualTo(StatusMensagem.FALHA);
      assertThat(resultado.getMotivoFalha()).isEqualTo("Credenciais WhatsApp não configuradas");
    }

    @Test
    @DisplayName("deve marcar falha quando o cliente lança exceção")
    void deveMarcarFalhaComExcecao() {
      when(whatsAppClient.sendMessage(anyString(), any()))
          .thenThrow(new RuntimeException("conexão recusada"));

      MensagemDTO resultado = service.enviarMensagem(mensagem());

      assertThat(resultado.getStatusMensagem()).isEqualTo(StatusMensagem.FALHA);
      assertThat(resultado.getMotivoFalha()).isEqualTo("conexão recusada");
    }

    @Test
    @DisplayName("deve retornar null para mensagem nula")
    void deveRetornarNullParaMensagemNula() {
      assertThat(service.enviarMensagem(null)).isNull();
    }

    @Test
    @DisplayName("deve usar credenciais dinâmicas do JSON")
    void deveUsarCredenciaisDinamicas() {
      when(whatsAppClient.sendMessage(anyString(), any()))
          .thenReturn(Map.of("messages", List.of(Map.of("id", "wamid.2"))));
      MensagemDTO mensagem = mensagem();
      mensagem.setCredenciais("{\"accessToken\":\"json-token\",\"phoneNumberId\":\"json-phone\"}");

      MensagemDTO resultado = service.enviarMensagem(mensagem);

      assertThat(resultado.getStatusMensagem()).isEqualTo(StatusMensagem.ENVIADA);
    }

    @Test
    @DisplayName("deve ignorar JSON inválido de credenciais")
    void deveIgnorarJsonInvalido() {
      when(whatsAppClient.sendMessage(anyString(), any()))
          .thenReturn(Map.of("messages", List.of(Map.of("id", "wamid.2"))));
      MensagemDTO mensagem = mensagem();
      mensagem.setCredenciais("não é json");

      MensagemDTO resultado = service.enviarMensagem(mensagem);

      assertThat(resultado.getStatusMensagem()).isEqualTo(StatusMensagem.ENVIADA);
    }
  }

  @Nested
  @DisplayName("enviar")
  class Enviar {

    @Test
    @DisplayName("deve retornar sucesso com o id externo")
    void deveRetornarSucesso() {
      when(whatsAppClient.sendMessage(anyString(), any()))
          .thenReturn(Map.of("messages", List.of(Map.of("id", "wamid.1"))));

      ResultadoEnvio resultado = service.enviar(mensagem());

      assertThat(resultado.isSucesso()).isTrue();
      assertThat(resultado.getMessageId()).isEqualTo("wamid.1");
    }

    @Test
    @DisplayName("deve retornar falha para mensagem nula")
    void deveRetornarFalhaParaMensagemNula() {
      ResultadoEnvio resultado = service.enviar(null);

      assertThat(resultado.isSucesso()).isFalse();
    }
  }

  @Test
  @DisplayName("validarWebhook não é suportado")
  void validarWebhook() {
    assertThat(service.validarWebhook("payload", "assinatura")).isFalse();
  }
}
