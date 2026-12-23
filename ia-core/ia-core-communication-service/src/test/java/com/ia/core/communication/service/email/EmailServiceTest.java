package com.ia.core.communication.service.email;

import com.ia.core.communication.model.mensagem.Mensagem;
import com.ia.core.communication.model.mensagem.StatusMensagem;
import com.ia.core.communication.model.mensagem.TipoCanal;
import com.ia.core.communication.service.config.CommunicationConfigurationProvider;
import com.ia.core.communication.service.config.CommunicationProperties;
import com.ia.core.communication.service.mensagem.ResultadoEnvio;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes de {@link EmailService}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("EmailService")
class EmailServiceTest {

  @Mock
  private JavaMailSender mailSender;

  private CommunicationProperties properties;
  private EmailService service;

  @BeforeEach
  void setUp() {
    properties = new CommunicationProperties();
    service = new EmailService(mailSender,
        new CommunicationConfigurationProvider(properties));
  }

  private static MensagemDTO mensagem() {
    return MensagemDTO.builder()
        .telefoneDestinatario("destino@example.com")
        .nomeDestinatario("Assunto")
        .corpoMensagem("Corpo")
        .tipoCanal(TipoCanal.EMAIL)
        .statusMensagem(StatusMensagem.PENDENTE)
        .build();
  }

  @Nested
  @DisplayName("enviarEmail")
  class EnviarEmail {

    @Test
    @DisplayName("deve enviar e-mail simples com sucesso")
    void deveEnviarComSucesso() {
      ResultadoEnvio resultado = service.enviarEmail(mensagem());

      assertThat(resultado.isSucesso()).isTrue();
      assertThat(resultado.getMessageId()).startsWith("EMAIL_");
      verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    @DisplayName("deve usar assunto padrão quando nome do destinatário é nulo")
    void deveUsarAssuntoPadrao() {
      MensagemDTO mensagem = mensagem();
      mensagem.setNomeDestinatario(null);

      ResultadoEnvio resultado = service.enviarEmail(mensagem);

      assertThat(resultado.isSucesso()).isTrue();
    }

    @Test
    @DisplayName("deve enviar sem remetente quando fromAddress é nulo")
    void deveEnviarSemRemetente() {
      properties.getEmail().setFromAddress(null);

      ResultadoEnvio resultado = service.enviarEmail(mensagem());

      assertThat(resultado.isSucesso()).isTrue();
    }

    @Test
    @DisplayName("deve retornar falha quando o envio lança MailException")
    void deveRetornarFalha() {
      doThrow(new MailSendException("smtp fora")).when(mailSender)
          .send(any(SimpleMailMessage.class));

      ResultadoEnvio resultado = service.enviarEmail(mensagem());

      assertThat(resultado.isSucesso()).isFalse();
      assertThat(resultado.getErro()).contains("smtp fora");
    }

    @Test
    @DisplayName("deve rejeitar mensagem nula")
    void deveRejeitarMensagemNula() {
      assertThatThrownBy(() -> service.enviarEmail(null))
          .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("deve rejeitar destinatário nulo")
    void deveRejeitarDestinatarioNulo() {
      MensagemDTO mensagem = mensagem();
      mensagem.setTelefoneDestinatario(null);

      assertThatThrownBy(() -> service.enviarEmail(mensagem))
          .isInstanceOf(NullPointerException.class);
    }
  }

  @Nested
  @DisplayName("enviarEmailHtml(MensagemDTO)")
  class EnviarEmailHtmlDto {

    @Test
    @DisplayName("deve enviar e-mail HTML com sucesso")
    void deveEnviarComSucesso() throws Exception {
      MimeMessage mimeMessage = mock(MimeMessage.class);
      when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

      ResultadoEnvio resultado = service.enviarEmailHtml(mensagem());

      assertThat(resultado.isSucesso()).isTrue();
      assertThat(resultado.getMessageId()).startsWith("EMAIL_HTML_");
      verify(mailSender).send(mimeMessage);
    }

    @Test
    @DisplayName("deve retornar falha em MessagingException")
    void deveRetornarFalhaEmMessagingException() throws Exception {
      MimeMessage mimeMessage = mock(MimeMessage.class);
      when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
      doThrow(new MessagingException("destinatário inválido")).when(mimeMessage)
          .setRecipients(any(), anyString());

      ResultadoEnvio resultado = service.enviarEmailHtml(mensagem());

      assertThat(resultado.isSucesso()).isFalse();
      assertThat(resultado.getErro()).contains("destinatário inválido");
    }

    @Test
    @DisplayName("deve retornar falha em MailException")
    void deveRetornarFalhaEmMailException() throws Exception {
      MimeMessage mimeMessage = mock(MimeMessage.class);
      when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
      doThrow(new MailSendException("smtp fora")).when(mailSender).send(mimeMessage);

      ResultadoEnvio resultado = service.enviarEmailHtml(mensagem());

      assertThat(resultado.isSucesso()).isFalse();
    }

    @Test
    @DisplayName("deve rejeitar mensagem e destinatário nulos")
    void deveRejeitarNulos() {
      assertThatThrownBy(() -> service.enviarEmailHtml((MensagemDTO) null))
          .isInstanceOf(NullPointerException.class);
      MensagemDTO mensagem = mensagem();
      mensagem.setTelefoneDestinatario(null);
      assertThatThrownBy(() -> service.enviarEmailHtml(mensagem))
          .isInstanceOf(NullPointerException.class);
    }
  }

  @Nested
  @DisplayName("enviarEmailEntity")
  class EnviarEmailEntity {

    @Test
    @DisplayName("deve marcar mensagem como enviada")
    void deveMarcarComoEnviada() {
      Mensagem mensagem = Mensagem.builder()
          .telefoneDestinatario("destino@example.com")
          .nomeDestinatario("Assunto")
          .corpoMensagem("Corpo")
          .build();

      Mensagem resultado = service.enviarEmailEntity(mensagem);

      assertThat(resultado.getStatusMensagem()).isEqualTo(StatusMensagem.ENVIADA);
      assertThat(resultado.getDataEnvio()).isNotNull();
    }

    @Test
    @DisplayName("deve marcar mensagem como falha")
    void deveMarcarComoFalha() {
      doThrow(new MailSendException("smtp fora")).when(mailSender)
          .send(any(SimpleMailMessage.class));
      Mensagem mensagem = Mensagem.builder()
          .telefoneDestinatario("destino@example.com")
          .corpoMensagem("Corpo")
          .build();

      Mensagem resultado = service.enviarEmailEntity(mensagem);

      assertThat(resultado.getStatusMensagem()).isEqualTo(StatusMensagem.FALHA);
      assertThat(resultado.getMotivoFalha()).contains("smtp fora");
    }

    @Test
    @DisplayName("deve rejeitar mensagem nula")
    void deveRejeitarNula() {
      assertThatThrownBy(() -> service.enviarEmailEntity(null))
          .isInstanceOf(NullPointerException.class);
    }
  }

  @Nested
  @DisplayName("enviarEmailHtml(String, String, String)")
  class EnviarEmailHtmlTexto {

    @Test
    @DisplayName("deve enviar HTML com sucesso")
    void deveEnviarComSucesso() throws Exception {
      MimeMessage mimeMessage = mock(MimeMessage.class);
      when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

      service.enviarEmailHtml("destino@example.com", "Assunto", "<b>oi</b>");

      verify(mailSender).send(mimeMessage);
    }

    @Test
    @DisplayName("deve lançar RuntimeException em MailException")
    void deveLancarRuntimeExceptionEmMailException() throws Exception {
      MimeMessage mimeMessage = mock(MimeMessage.class);
      when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
      doThrow(new MailSendException("smtp fora")).when(mailSender).send(mimeMessage);

      assertThatThrownBy(() -> service.enviarEmailHtml("a@b.com", "Assunto", "<b>oi</b>"))
          .isInstanceOf(RuntimeException.class)
          .hasMessageContaining("Falha ao enviar e-mail");
    }

    @Test
    @DisplayName("deve lançar RuntimeException em MessagingException")
    void deveLancarRuntimeExceptionEmMessagingException() throws Exception {
      MimeMessage mimeMessage = mock(MimeMessage.class);
      when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
      doThrow(new MessagingException("inválido")).when(mimeMessage)
          .setRecipients(any(), anyString());

      assertThatThrownBy(() -> service.enviarEmailHtml("a@b.com", "Assunto", "<b>oi</b>"))
          .isInstanceOf(RuntimeException.class)
          .hasMessageContaining("Falha ao enviar e-mail");
    }

    @Test
    @DisplayName("deve rejeitar parâmetros nulos")
    void deveRejeitarNulos() {
      assertThatThrownBy(() -> service.enviarEmailHtml(null, "a", "b"))
          .isInstanceOf(NullPointerException.class);
      assertThatThrownBy(() -> service.enviarEmailHtml("a@b.com", null, "b"))
          .isInstanceOf(NullPointerException.class);
      assertThatThrownBy(() -> service.enviarEmailHtml("a@b.com", "a", null))
          .isInstanceOf(NullPointerException.class);
    }
  }

  @Nested
  @DisplayName("Contrato MensagemProvider")
  class ContratoProvider {

    @Test
    @DisplayName("enviar delega para enviarEmail")
    void enviarDelega() {
      ResultadoEnvio resultado = service.enviar(mensagem());

      assertThat(resultado.isSucesso()).isTrue();
      verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    @DisplayName("validarWebhook sempre aceita e-mail")
    void validarWebhook() {
      assertThat(service.validarWebhook("payload", "assinatura")).isTrue();
    }

    @Test
    @DisplayName("getSender retorna o JavaMailSender")
    void getSender() {
      assertThat(service.getSender()).isSameAs(mailSender);
    }
  }

  /**
   * Garante que o uso de eq/any combina com a assinatura do JavaMailSender.
   */
  @Test
  @DisplayName("deve enviar MimeMessage com destinatário do DTO")
  void deveEnviarMimeMessageComDestinatario() throws Exception {
    MimeMessage mimeMessage = mock(MimeMessage.class);
    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

    service.enviarEmailHtml(mensagem());

    verify(mimeMessage).setRecipients(any(), eq("destino@example.com"));
  }
}
