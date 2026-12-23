package com.ia.core.communication.service.instagram;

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
 * Testes de {@link InstagramService}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("InstagramService")
class InstagramServiceTest {

  @Mock
  private InstagramClient instagramClient;

  private CommunicationProperties properties;
  private InstagramService service;

  @BeforeEach
  void setUp() {
    properties = new CommunicationProperties();
    properties.getInstagram().setIgUserId("ig-1");
    properties.getInstagram().setAccessToken("token");
    properties.getInstagram().setPageId("page-1");
    service = new InstagramService(instagramClient,
        new CommunicationConfigurationProvider(properties));
  }

  private static MensagemDTO mensagem() {
    return MensagemDTO.builder()
        .telefoneDestinatario("destinatario")
        .corpoMensagem("Legenda")
        .tipoCanal(TipoCanal.INSTAGRAM)
        .statusMensagem(StatusMensagem.PENDENTE)
        .build();
  }

  private void stubFluxoCompleto() {
    when(instagramClient.createContainer(anyString(), any(), anyString()))
        .thenReturn(Map.of("success", true, "id", "container-1"));
    when(instagramClient.getMediaStatus(anyString(), anyString()))
        .thenReturn(Map.of("status_code", "FINISHED"));
    when(instagramClient.publishMedia(anyString(), any(), anyString()))
        .thenReturn(Map.of("success", true, "id", "media-1"));
  }

  @Test
  @DisplayName("deve percorrer container, status e publicação com sucesso")
  void devePublicarComSucesso() {
    stubFluxoCompleto();
    MensagemDTO mensagem = mensagem();

    ResultadoEnvio resultado = service.enviar(mensagem);

    assertThat(resultado.isSucesso()).isTrue();
    assertThat(resultado.getMessageId()).isEqualTo("media-1");
    assertThat(mensagem.getStatusMensagem()).isEqualTo(StatusMensagem.ENVIADA);
    assertThat(mensagem.getIdExterno()).isEqualTo("media-1");
    verify(instagramClient).createContainer(anyString(), any(), anyString());
    verify(instagramClient).getMediaStatus(anyString(), anyString());
    verify(instagramClient).publishMedia(anyString(), any(), anyString());
  }

  @Test
  @DisplayName("deve falhar quando credenciais não estão configuradas")
  void deveFalharSemCredenciais() {
    properties.getInstagram().setAccessToken("");
    MensagemDTO mensagem = mensagem();

    ResultadoEnvio resultado = service.enviar(mensagem);

    assertThat(resultado.isSucesso()).isFalse();
    assertThat(mensagem.getMotivoFalha()).isEqualTo("Credenciais Instagram não configuradas");
  }

  @Test
  @DisplayName("deve falhar quando container não é criado")
  void deveFalharQuandoContainerNaoCriado() {
    when(instagramClient.createContainer(anyString(), any(), anyString()))
        .thenReturn(Map.of("success", false));
    MensagemDTO mensagem = mensagem();

    ResultadoEnvio resultado = service.enviar(mensagem);

    assertThat(resultado.isSucesso()).isFalse();
    assertThat(mensagem.getMotivoFalha()).isEqualTo("Erro ao criar container de mídia Instagram");
  }

  @Test
  @DisplayName("deve falhar quando container é nulo")
  void deveFalharQuandoContainerNulo() {
    when(instagramClient.createContainer(anyString(), any(), anyString())).thenReturn(null);

    ResultadoEnvio resultado = service.enviar(mensagem());

    assertThat(resultado.isSucesso()).isFalse();
  }

  @Test
  @DisplayName("deve falhar quando container não está finalizado")
  void deveFalharQuandoContainerNaoFinalizado() {
    when(instagramClient.createContainer(anyString(), any(), anyString()))
        .thenReturn(Map.of("success", true, "id", "container-1"));
    when(instagramClient.getMediaStatus(anyString(), anyString()))
        .thenReturn(Map.of("status_code", "IN_PROGRESS"));
    MensagemDTO mensagem = mensagem();

    ResultadoEnvio resultado = service.enviar(mensagem);

    assertThat(resultado.isSucesso()).isFalse();
    assertThat(mensagem.getMotivoFalha()).isEqualTo("Container de mídia não finalizado");
  }

  @Test
  @DisplayName("deve falhar quando status é nulo")
  void deveFalharQuandoStatusNulo() {
    when(instagramClient.createContainer(anyString(), any(), anyString()))
        .thenReturn(Map.of("success", true, "id", "container-1"));
    when(instagramClient.getMediaStatus(anyString(), anyString())).thenReturn(null);

    ResultadoEnvio resultado = service.enviar(mensagem());

    assertThat(resultado.isSucesso()).isFalse();
  }

  @Test
  @DisplayName("deve falhar quando publicação não retorna sucesso")
  void deveFalharQuandoPublicacaoFalha() {
    when(instagramClient.createContainer(anyString(), any(), anyString()))
        .thenReturn(Map.of("success", true, "id", "container-1"));
    when(instagramClient.getMediaStatus(anyString(), anyString()))
        .thenReturn(Map.of("status_code", "FINISHED"));
    when(instagramClient.publishMedia(anyString(), any(), anyString()))
        .thenReturn(Map.of("success", false));
    MensagemDTO mensagem = mensagem();

    ResultadoEnvio resultado = service.enviar(mensagem);

    assertThat(resultado.isSucesso()).isFalse();
    assertThat(mensagem.getMotivoFalha()).isEqualTo("Erro ao publicar no Instagram");
  }

  @Test
  @DisplayName("deve falhar quando publicação é nula")
  void deveFalharQuandoPublicacaoNula() {
    when(instagramClient.createContainer(anyString(), any(), anyString()))
        .thenReturn(Map.of("success", true, "id", "container-1"));
    when(instagramClient.getMediaStatus(anyString(), anyString()))
        .thenReturn(Map.of("status_code", "FINISHED"));
    when(instagramClient.publishMedia(anyString(), any(), anyString())).thenReturn(null);

    ResultadoEnvio resultado = service.enviar(mensagem());

    assertThat(resultado.isSucesso()).isFalse();
  }

  @Test
  @DisplayName("deve retornar falha quando o cliente lança exceção")
  void deveFalharComExcecao() {
    when(instagramClient.createContainer(anyString(), any(), anyString()))
        .thenThrow(new RuntimeException("conexão recusada"));

    ResultadoEnvio resultado = service.enviar(mensagem());

    assertThat(resultado.isSucesso()).isFalse();
    assertThat(resultado.getErro()).isEqualTo("conexão recusada");
  }

  @Test
  @DisplayName("deve usar credenciais dinâmicas do JSON")
  void deveUsarCredenciaisDinamicas() {
    stubFluxoCompleto();
    MensagemDTO mensagem = mensagem();
    mensagem.setCredenciais(
        "{\"igUserId\":\"json-ig\",\"accessToken\":\"json-token\",\"pageId\":\"json-page\"}");

    service.enviar(mensagem);

    verify(instagramClient).createContainer(anyString(), any(),
        org.mockito.ArgumentMatchers.eq("json-ig"));
  }

  @Test
  @DisplayName("deve ignorar JSON inválido de credenciais")
  void deveIgnorarJsonInvalido() {
    stubFluxoCompleto();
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
