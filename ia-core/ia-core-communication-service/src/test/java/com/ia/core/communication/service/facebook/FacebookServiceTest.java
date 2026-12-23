package com.ia.core.communication.service.facebook;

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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes de {@link FacebookService}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("FacebookService")
class FacebookServiceTest {

  @Mock
  private FacebookClient facebookClient;

  private CommunicationProperties properties;
  private FacebookService service;

  @BeforeEach
  void setUp() {
    properties = new CommunicationProperties();
    properties.getFacebook().setPageId("page-1");
    properties.getFacebook().setPageAccessToken("token");
    service = new FacebookService(facebookClient,
        new CommunicationConfigurationProvider(properties));
  }

  private static MensagemDTO mensagem() {
    return MensagemDTO.builder()
        .telefoneDestinatario("destinatario")
        .corpoMensagem("Publicação")
        .tipoCanal(TipoCanal.FACEBOOK)
        .statusMensagem(StatusMensagem.PENDENTE)
        .build();
  }

  @Test
  @DisplayName("deve publicar com sucesso e preencher id externo")
  void devePublicarComSucesso() {
    when(facebookClient.publishPost(anyString(), any(), anyString()))
        .thenReturn(Map.of("success", true, "id", "post-1"));
    MensagemDTO mensagem = mensagem();

    ResultadoEnvio resultado = service.enviar(mensagem);

    assertThat(resultado.isSucesso()).isTrue();
    assertThat(resultado.getMessageId()).isEqualTo("post-1");
    assertThat(mensagem.getStatusMensagem()).isEqualTo(StatusMensagem.ENVIADA);
    assertThat(mensagem.getIdExterno()).isEqualTo("post-1");
    verify(facebookClient).publishPost(eq("Bearer token"), any(), eq("page-1"));
  }

  @Test
  @DisplayName("deve falhar quando credenciais não estão configuradas")
  void deveFalharSemCredenciais() {
    properties.getFacebook().setPageAccessToken("");
    MensagemDTO mensagem = mensagem();

    ResultadoEnvio resultado = service.enviar(mensagem);

    assertThat(resultado.isSucesso()).isFalse();
    assertThat(mensagem.getStatusMensagem()).isEqualTo(StatusMensagem.FALHA);
    assertThat(mensagem.getMotivoFalha()).isEqualTo("Credenciais Facebook não configuradas");
  }

  @Test
  @DisplayName("deve falhar quando a API não retorna sucesso")
  void deveFalharSemSucesso() {
    when(facebookClient.publishPost(anyString(), any(), anyString()))
        .thenReturn(Map.of("error", "inválido"));
    MensagemDTO mensagem = mensagem();

    ResultadoEnvio resultado = service.enviar(mensagem);

    assertThat(resultado.isSucesso()).isFalse();
    assertThat(mensagem.getMotivoFalha()).isEqualTo("Erro ao publicar no Facebook");
  }

  @Test
  @DisplayName("deve falhar quando a resposta é nula")
  void deveFalharComRespostaNula() {
    when(facebookClient.publishPost(anyString(), any(), anyString())).thenReturn(null);

    ResultadoEnvio resultado = service.enviar(mensagem());

    assertThat(resultado.isSucesso()).isFalse();
  }

  @Test
  @DisplayName("deve retornar falha quando o cliente lança exceção")
  void deveFalharComExcecao() {
    when(facebookClient.publishPost(anyString(), any(), anyString()))
        .thenThrow(new RuntimeException("conexão recusada"));

    ResultadoEnvio resultado = service.enviar(mensagem());

    assertThat(resultado.isSucesso()).isFalse();
    assertThat(resultado.getErro()).isEqualTo("conexão recusada");
  }

  @Test
  @DisplayName("deve usar credenciais dinâmicas do JSON")
  void deveUsarCredenciaisDinamicas() {
    when(facebookClient.publishPost(anyString(), any(), anyString()))
        .thenReturn(Map.of("success", true, "id", "post-2"));
    MensagemDTO mensagem = mensagem();
    mensagem.setCredenciais("{\"pageId\":\"page-2\",\"pageAccessToken\":\"json-token\"}");

    service.enviar(mensagem);

    verify(facebookClient).publishPost(eq("Bearer json-token"), any(), eq("page-2"));
  }

  @Test
  @DisplayName("deve ignorar JSON inválido de credenciais")
  void deveIgnorarJsonInvalido() {
    when(facebookClient.publishPost(anyString(), any(), anyString()))
        .thenReturn(Map.of("success", true, "id", "post-3"));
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
