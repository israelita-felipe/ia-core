package com.ia.core.communication.service.twitter;

import com.ia.core.communication.model.mensagem.StatusMensagem;
import com.ia.core.communication.model.mensagem.TipoCanal;
import com.ia.core.communication.service.config.CommunicationConfigurationProvider;
import com.ia.core.communication.service.config.CommunicationProperties;
import com.ia.core.communication.service.mensagem.ResultadoEnvio;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes de {@link TwitterXService}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("TwitterXService")
class TwitterXServiceTest {

  @Mock
  private TwitterXClient twitterXClient;

  private CommunicationProperties properties;
  private TwitterXService service;

  @BeforeEach
  void setUp() {
    properties = new CommunicationProperties();
    properties.getTwitterX().setAccessToken("token");
    properties.getTwitterX().setApiUrl("https://api.twitter.com");
    service = new TwitterXService(twitterXClient,
        new CommunicationConfigurationProvider(properties));
  }

  private static MensagemDTO mensagem() {
    return MensagemDTO.builder()
        .telefoneDestinatario("destinatario")
        .corpoMensagem("Tweet")
        .tipoCanal(TipoCanal.TWITTER_X)
        .statusMensagem(StatusMensagem.PENDENTE)
        .build();
  }

  @Test
  @DisplayName("deve publicar tweet com sucesso e preencher id externo")
  void devePublicarComSucesso() {
    when(twitterXClient.createTweet(anyString(), any()))
        .thenReturn(Map.of("data", Map.of("id", "tweet-1")));
    MensagemDTO mensagem = mensagem();

    ResultadoEnvio resultado = service.enviar(mensagem);

    assertThat(resultado.isSucesso()).isTrue();
    assertThat(resultado.getMessageId()).isEqualTo("tweet-1");
    assertThat(mensagem.getStatusMensagem()).isEqualTo(StatusMensagem.ENVIADA);
    assertThat(mensagem.getIdExterno()).isEqualTo("tweet-1");
    verify(twitterXClient).createTweet(anyString(), any());
  }

  @Test
  @DisplayName("deve falhar quando access token não está configurado")
  void deveFalharSemToken() {
    properties.getTwitterX().setAccessToken("");
    MensagemDTO mensagem = mensagem();

    ResultadoEnvio resultado = service.enviar(mensagem);

    assertThat(resultado.isSucesso()).isFalse();
    assertThat(mensagem.getStatusMensagem()).isEqualTo(StatusMensagem.FALHA);
    assertThat(mensagem.getMotivoFalha()).isEqualTo("Credenciais Twitter/X não configuradas");
  }

  @Test
  @DisplayName("deve falhar quando a resposta não tem data")
  void deveFalharSemData() {
    when(twitterXClient.createTweet(anyString(), any())).thenReturn(Map.of("errors", "x"));
    MensagemDTO mensagem = mensagem();

    ResultadoEnvio resultado = service.enviar(mensagem);

    assertThat(resultado.isSucesso()).isFalse();
    assertThat(mensagem.getMotivoFalha()).isEqualTo("Erro ao criar tweet");
  }

  @Test
  @DisplayName("deve falhar quando a resposta é nula")
  void deveFalharComRespostaNula() {
    when(twitterXClient.createTweet(anyString(), any())).thenReturn(null);

    ResultadoEnvio resultado = service.enviar(mensagem());

    assertThat(resultado.isSucesso()).isFalse();
  }

  @Test
  @DisplayName("deve retornar falha quando o cliente lança exceção")
  void deveFalharComExcecao() {
    when(twitterXClient.createTweet(anyString(), any()))
        .thenThrow(new RuntimeException("rate limit"));

    ResultadoEnvio resultado = service.enviar(mensagem());

    assertThat(resultado.isSucesso()).isFalse();
    assertThat(resultado.getErro()).isEqualTo("rate limit");
  }

  @Test
  @DisplayName("deve usar credenciais dinâmicas do JSON")
  void deveUsarCredenciaisDinamicas() {
    when(twitterXClient.createTweet(anyString(), any()))
        .thenReturn(Map.of("data", Map.of("id", "tweet-2")));
    MensagemDTO mensagem = mensagem();
    mensagem.setCredenciais("{\"accessToken\":\"json-token\"}");

    service.enviar(mensagem);

    verify(twitterXClient).createTweet(org.mockito.ArgumentMatchers.eq("Bearer json-token"), any());
  }

  @Test
  @DisplayName("deve ignorar JSON inválido de credenciais")
  void deveIgnorarJsonInvalido() {
    when(twitterXClient.createTweet(anyString(), any()))
        .thenReturn(Map.of("data", Map.of("id", "tweet-3")));
    MensagemDTO mensagem = mensagem();
    mensagem.setCredenciais("não é json");

    ResultadoEnvio resultado = service.enviar(mensagem);

    assertThat(resultado.isSucesso()).isTrue();
  }

  @Test
  @DisplayName("validarWebhook não é suportado")
  void validarWebhook() {
    assertThat(service.validarWebhook("payload", "assinatura")).isFalse();
  }
}
