package com.ia.core.communication.service.telegram;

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

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes de {@link TelegramService}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("TelegramService")
class TelegramServiceTest {

  @Mock
  private TelegramClient telegramClient;

  private CommunicationProperties properties;
  private TelegramService service;

  @BeforeEach
  void setUp() {
    properties = new CommunicationProperties();
    properties.getTelegram().setBotToken("bot-token");
    properties.getTelegram().setChatId("chat-padrao");
    properties.getTelegram().setApiUrl("https://api.telegram.org");
    properties.getTelegram().setEnableHtml(true);
    service = new TelegramService(telegramClient,
        new CommunicationConfigurationProvider(properties));
  }

  private static MensagemDTO mensagem() {
    return MensagemDTO.builder()
        .telefoneDestinatario("123456")
        .corpoMensagem("Olá")
        .tipoCanal(TipoCanal.TELEGRAM)
        .statusMensagem(StatusMensagem.PENDENTE)
        .build();
  }

  private static Map<String, Object> respostaSucesso(long messageId) {
    Map<String, Object> result = new HashMap<>();
    result.put("message_id", messageId);
    Map<String, Object> response = new HashMap<>();
    response.put("ok", true);
    response.put("result", result);
    return response;
  }

  private static String assinatura(String payload, String segredo) throws Exception {
    Mac mac = Mac.getInstance("HmacSHA256");
    mac.init(new SecretKeySpec(segredo.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
    return HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
  }

  @Nested
  @DisplayName("enviarTelegram")
  class EnviarTelegram {

    @Test
    @DisplayName("deve enviar e retornar sucesso com message_id")
    @SuppressWarnings("unchecked")
    void deveEnviarComSucesso() {
      when(telegramClient.sendMessage(any())).thenReturn(respostaSucesso(42L));

      ResultadoEnvio resultado = service.enviarTelegram(mensagem());

      assertThat(resultado.isSucesso()).isTrue();
      assertThat(resultado.getMessageId()).isEqualTo("42");
      ArgumentCaptor<TelegramMessageRequest> captor =
          ArgumentCaptor.forClass(TelegramMessageRequest.class);
      verify(telegramClient).sendMessage(captor.capture());
      assertThat(captor.getValue().chat_id()).isEqualTo("123456");
      assertThat(captor.getValue().text()).isEqualTo("Olá");
      assertThat(captor.getValue().parse_mode()).isEqualTo("HTML");
    }

    @Test
    @DisplayName("deve usar chat padrão quando destinatário é nulo")
    void deveUsarChatPadrao() {
      when(telegramClient.sendMessage(any())).thenReturn(respostaSucesso(1L));
      MensagemDTO mensagem = mensagem();
      mensagem.setTelefoneDestinatario(null);

      service.enviarTelegram(mensagem);

      ArgumentCaptor<TelegramMessageRequest> captor =
          ArgumentCaptor.forClass(TelegramMessageRequest.class);
      verify(telegramClient).sendMessage(captor.capture());
      assertThat(captor.getValue().chat_id()).isEqualTo("chat-padrao");
    }

    @Test
    @DisplayName("deve usar corpo vazio quando corpo é nulo")
    void deveUsarCorpoVazio() {
      when(telegramClient.sendMessage(any())).thenReturn(respostaSucesso(1L));
      MensagemDTO mensagem = mensagem();
      mensagem.setCorpoMensagem(null);

      service.enviarTelegram(mensagem);

      ArgumentCaptor<TelegramMessageRequest> captor =
          ArgumentCaptor.forClass(TelegramMessageRequest.class);
      verify(telegramClient).sendMessage(captor.capture());
      assertThat(captor.getValue().text()).isEmpty();
    }

    @Test
    @DisplayName("deve usar credenciais dinâmicas do JSON")
    void deveUsarCredenciaisDinamicas() {
      when(telegramClient.sendMessage(any())).thenReturn(respostaSucesso(7L));
      MensagemDTO mensagem = mensagem();
      mensagem.setTelefoneDestinatario(null);
      mensagem.setCredenciais(
          "{\"botToken\":\"json-token\",\"chatId\":\"json-chat\",\"parseMode\":\"Markdown\"}");

      service.enviarTelegram(mensagem);

      ArgumentCaptor<TelegramMessageRequest> captor =
          ArgumentCaptor.forClass(TelegramMessageRequest.class);
      verify(telegramClient).sendMessage(captor.capture());
      assertThat(captor.getValue().chat_id()).isEqualTo("json-chat");
      assertThat(captor.getValue().parse_mode()).isEqualTo("Markdown");
    }

    @Test
    @DisplayName("deve ignorar JSON inválido e usar properties")
    void deveIgnorarJsonInvalido() {
      when(telegramClient.sendMessage(any())).thenReturn(respostaSucesso(7L));
      MensagemDTO mensagem = mensagem();
      mensagem.setCredenciais("não é json");

      ResultadoEnvio resultado = service.enviarTelegram(mensagem);

      assertThat(resultado.isSucesso()).isTrue();
    }

    @Test
    @DisplayName("deve retornar falha quando a API responde ok=false")
    void deveRetornarFalhaComDescricao() {
      Map<String, Object> response = new HashMap<>();
      response.put("ok", false);
      response.put("description", "chat não encontrado");
      when(telegramClient.sendMessage(any())).thenReturn(response);

      ResultadoEnvio resultado = service.enviarTelegram(mensagem());

      assertThat(resultado.isSucesso()).isFalse();
      assertThat(resultado.getErro()).isEqualTo("chat não encontrado");
    }

    @Test
    @DisplayName("deve retornar falha genérica quando ok=false sem descrição")
    void deveRetornarFalhaSemDescricao() {
      Map<String, Object> response = new HashMap<>();
      response.put("ok", false);
      when(telegramClient.sendMessage(any())).thenReturn(response);

      ResultadoEnvio resultado = service.enviarTelegram(mensagem());

      assertThat(resultado.isSucesso()).isFalse();
      assertThat(resultado.getErro()).isEqualTo("Erro desconhecido");
    }

    @Test
    @DisplayName("deve retornar falha quando result não tem message_id")
    void deveRetornarFalhaSemMessageId() {
      Map<String, Object> response = new HashMap<>();
      response.put("ok", true);
      when(telegramClient.sendMessage(any())).thenReturn(response);

      ResultadoEnvio resultado = service.enviarTelegram(mensagem());

      assertThat(resultado.isSucesso()).isFalse();
      assertThat(resultado.getErro()).isEqualTo("Erro ao enviar mensagem Telegram");
    }

    @Test
    @DisplayName("deve retornar falha quando result é nulo")
    void deveRetornarFalhaComResultNulo() {
      Map<String, Object> response = new HashMap<>();
      response.put("ok", true);
      response.put("result", null);
      when(telegramClient.sendMessage(any())).thenReturn(response);

      ResultadoEnvio resultado = service.enviarTelegram(mensagem());

      assertThat(resultado.isSucesso()).isFalse();
    }

    @Test
    @DisplayName("deve retornar falha quando resposta é nula")
    void deveRetornarFalhaComRespostaNula() {
      when(telegramClient.sendMessage(any())).thenReturn(null);

      ResultadoEnvio resultado = service.enviarTelegram(mensagem());

      assertThat(resultado.isSucesso()).isFalse();
      assertThat(resultado.getErro()).isEqualTo("Erro ao enviar mensagem Telegram");
    }

    @Test
    @DisplayName("deve retornar falha quando o cliente lança exceção")
    void deveRetornarFalhaComExcecao() {
      when(telegramClient.sendMessage(any())).thenThrow(new RuntimeException("timeout"));

      ResultadoEnvio resultado = service.enviarTelegram(mensagem());

      assertThat(resultado.isSucesso()).isFalse();
      assertThat(resultado.getErro()).isEqualTo("timeout");
    }
  }

  @Nested
  @DisplayName("enviarTelegramHtml")
  class EnviarTelegramHtml {

    @Test
    @DisplayName("deve enviar HTML com sucesso")
    void deveEnviarComSucesso() {
      when(telegramClient.sendMessage(any())).thenReturn(respostaSucesso(9L));

      ResultadoEnvio resultado = service.enviarTelegramHtml(mensagem());

      assertThat(resultado.isSucesso()).isTrue();
      assertThat(resultado.getMessageId()).isEqualTo("9");
    }

    @Test
    @DisplayName("deve usar parse mode vazio quando HTML está desabilitado nas properties")
    void deveUsarParseModeVazioSemHtml() {
      properties.getTelegram().setEnableHtml(false);
      when(telegramClient.sendMessage(any())).thenReturn(respostaSucesso(9L));

      service.enviarTelegramHtml(mensagem());

      ArgumentCaptor<TelegramMessageRequest> captor =
          ArgumentCaptor.forClass(TelegramMessageRequest.class);
      verify(telegramClient).sendMessage(captor.capture());
      assertThat(captor.getValue().parse_mode()).isEmpty();
    }

    @Test
    @DisplayName("deve retornar falha quando a resposta não tem message_id")
    void deveRetornarFalha() {
      when(telegramClient.sendMessage(any())).thenReturn(Map.of("ok", false));

      ResultadoEnvio resultado = service.enviarTelegramHtml(mensagem());

      assertThat(resultado.isSucesso()).isFalse();
      assertThat(resultado.getErro()).isEqualTo("Erro ao enviar mensagem HTML Telegram");
    }

    @Test
    @DisplayName("deve retornar falha quando o cliente lança exceção")
    void deveRetornarFalhaComExcecao() {
      when(telegramClient.sendMessage(any())).thenThrow(new RuntimeException("falhou"));

      ResultadoEnvio resultado = service.enviarTelegramHtml(mensagem());

      assertThat(resultado.isSucesso()).isFalse();
      assertThat(resultado.getErro()).isEqualTo("falhou");
    }
  }

  @Nested
  @DisplayName("validarWebhook")
  class ValidarWebhook {

    @Test
    @DisplayName("deve rejeitar payload ou assinatura ausentes")
    void deveRejeitarAusentes() {
      assertThat(service.validarWebhook(null, "x")).isFalse();
      assertThat(service.validarWebhook("", "x")).isFalse();
      assertThat(service.validarWebhook("x", null)).isFalse();
      assertThat(service.validarWebhook("x", " ")).isFalse();
    }

    @Test
    @DisplayName("deve rejeitar quando bot token não está configurado")
    void deveRejeitarSemBotToken() {
      properties.getTelegram().setBotToken("");

      assertThat(service.validarWebhook("payload", "assinatura")).isFalse();
    }

    @Test
    @DisplayName("deve aceitar assinatura HMAC válida")
    void deveAceitarAssinaturaValida() throws Exception {
      String payload = "{\"update_id\":1}";
      String assinatura = assinatura(payload, "bot-token");

      assertThat(service.validarWebhook(payload, assinatura)).isTrue();
    }

    @Test
    @DisplayName("deve rejeitar assinatura inválida")
    void deveRejeitarAssinaturaInvalida() {
      assertThat(service.validarWebhook("payload", "assinatura-errada")).isFalse();
    }
  }

  @Nested
  @DisplayName("enviarParaChatDefault")
  class EnviarParaChatDefault {

    @Test
    @DisplayName("deve definir o chat padrão quando configurado")
    void deveDefinirChatPadrao() {
      when(telegramClient.sendMessage(any())).thenReturn(respostaSucesso(3L));
      MensagemDTO mensagem = mensagem();
      mensagem.setTelefoneDestinatario(null);

      service.enviarParaChatDefault(mensagem);

      assertThat(mensagem.getTelefoneDestinatario()).isEqualTo("chat-padrao");
    }

    @Test
    @DisplayName("deve manter destinatário quando chat padrão não é configurado")
    void deveManterDestinatario() {
      properties.getTelegram().setChatId(null);
      when(telegramClient.sendMessage(any())).thenReturn(respostaSucesso(3L));
      MensagemDTO mensagem = mensagem();

      service.enviarParaChatDefault(mensagem);

      assertThat(mensagem.getTelefoneDestinatario()).isEqualTo("123456");
    }
  }

  @Test
  @DisplayName("enviar delega para enviarTelegram")
  void enviarDelega() {
    when(telegramClient.sendMessage(any())).thenReturn(respostaSucesso(5L));

    ResultadoEnvio resultado = service.enviar(mensagem());

    assertThat(resultado.isSucesso()).isTrue();
    assertThat(resultado.getMessageId()).isEqualTo("5");
  }
}
