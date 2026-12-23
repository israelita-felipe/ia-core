package com.ia.core.communication.service.estrategia;

import com.ia.core.communication.model.mensagem.StatusMensagem;
import com.ia.core.communication.model.mensagem.TipoCanal;
import com.ia.core.communication.service.email.EstrategiaEmail;
import com.ia.core.communication.service.email.EmailService;
import com.ia.core.communication.service.facebook.EstrategiaFacebook;
import com.ia.core.communication.service.facebook.FacebookService;
import com.ia.core.communication.service.instagram.EstrategiaInstagram;
import com.ia.core.communication.service.instagram.InstagramService;
import com.ia.core.communication.service.mensagem.MensagemProvider;
import com.ia.core.communication.service.mensagem.ResultadoEnvio;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import com.ia.core.communication.service.sms.EstrategiaSms;
import com.ia.core.communication.service.sms.SmsService;
import com.ia.core.communication.service.telegram.EstrategiaTelegram;
import com.ia.core.communication.service.telegram.TelegramService;
import com.ia.core.communication.service.twitter.EstrategiaTwitterX;
import com.ia.core.communication.service.twitter.TwitterXService;
import com.ia.core.communication.service.whatsapp.EstrategiaWhatsApp;
import com.ia.core.communication.service.whatsapp.WhatsAppService;
import com.ia.core.model.exception.ValidationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Testes das estratégias de envio por canal.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Estratégias de envio por canal")
class EstrategiaCanaisTest {

  @Mock
  private WhatsAppService whatsAppService;
  @Mock
  private SmsService smsService;
  @Mock
  private EmailService emailService;
  @Mock
  private TelegramService telegramService;
  @Mock
  private FacebookService facebookService;
  @Mock
  private TwitterXService twitterXService;
  @Mock
  private InstagramService instagramService;

  private static MensagemDTO mensagem(TipoCanal canal) {
    return MensagemDTO.builder()
        .telefoneDestinatario("destinatario")
        .corpoMensagem("corpo")
        .tipoCanal(canal)
        .statusMensagem(StatusMensagem.PENDENTE)
        .build();
  }

  private static void assertSucesso(EstrategiaEnvio estrategia, MensagemProvider provider,
      TipoCanal canal) {
    MensagemDTO dto = mensagem(canal);
    when(provider.enviar(any(MensagemDTO.class))).thenReturn(ResultadoEnvio.sucesso("ID-1"));

    MensagemDTO resultado = estrategia.executar(dto);

    assertThat(resultado.getStatusMensagem()).isEqualTo(StatusMensagem.ENVIADA);
    assertThat(resultado.getIdExterno()).isEqualTo("ID-1");
    assertThat(resultado.getDataEnvio()).isNotNull();
  }

  private static void assertFalha(EstrategiaEnvio estrategia, MensagemProvider provider,
      TipoCanal canal) {
    when(provider.enviar(any(MensagemDTO.class))).thenReturn(ResultadoEnvio.falha("erro"));

    MensagemDTO resultado = estrategia.executar(mensagem(canal));

    assertThat(resultado.getStatusMensagem()).isEqualTo(StatusMensagem.FALHA);
    assertThat(resultado.getMotivoFalha()).isEqualTo("erro");
  }

  private static void assertValidacoes(EstrategiaEnvio estrategia) {
    MensagemDTO semTelefone = mensagem(null);
    semTelefone.setTelefoneDestinatario(" ");
    assertThatThrownBy(() -> estrategia.executar(semTelefone))
        .isInstanceOf(ValidationException.class);

    MensagemDTO semCorpo = mensagem(null);
    semCorpo.setCorpoMensagem("");
    assertThatThrownBy(() -> estrategia.executar(semCorpo))
        .isInstanceOf(ValidationException.class);

    MensagemDTO canalErrado = mensagem(TipoCanal.WEBHOOK);
    assertThatThrownBy(() -> estrategia.executar(canalErrado))
        .isInstanceOf(ValidationException.class)
        .hasMessageContaining("Canal incompatível");
  }

  @Nested
  @DisplayName("EstrategiaWhatsApp")
  class WhatsApp {

    @Test
    @DisplayName("deve processar sucesso, falha e validações")
    void deveCobrirComportamento() {
      EstrategiaEnvio estrategia = new EstrategiaWhatsApp(whatsAppService);
      assertSucesso(estrategia, whatsAppService, TipoCanal.WHATSAPP);
    }

    @Test
    @DisplayName("deve processar falha")
    void deveProcessarFalha() {
      assertFalha(new EstrategiaWhatsApp(whatsAppService), whatsAppService, TipoCanal.WHATSAPP);
    }

    @Test
    @DisplayName("deve validar dados obrigatórios")
    void deveValidar() {
      assertValidacoes(new EstrategiaWhatsApp(whatsAppService));
    }
  }

  @Nested
  @DisplayName("EstrategiaSms")
  class Sms {

    @Test
    @DisplayName("deve processar sucesso")
    void deveProcessarSucesso() {
      assertSucesso(new EstrategiaSms(smsService), smsService, TipoCanal.SMS);
    }

    @Test
    @DisplayName("deve processar falha")
    void deveProcessarFalha() {
      assertFalha(new EstrategiaSms(smsService), smsService, TipoCanal.SMS);
    }

    @Test
    @DisplayName("deve validar dados obrigatórios")
    void deveValidar() {
      assertValidacoes(new EstrategiaSms(smsService));
    }
  }

  @Nested
  @DisplayName("EstrategiaEmail")
  class Email {

    @Test
    @DisplayName("deve processar sucesso")
    void deveProcessarSucesso() {
      assertSucesso(new EstrategiaEmail(emailService), emailService, TipoCanal.EMAIL);
    }

    @Test
    @DisplayName("deve processar falha")
    void deveProcessarFalha() {
      assertFalha(new EstrategiaEmail(emailService), emailService, TipoCanal.EMAIL);
    }

    @Test
    @DisplayName("deve validar dados obrigatórios")
    void deveValidar() {
      assertValidacoes(new EstrategiaEmail(emailService));
    }
  }

  @Nested
  @DisplayName("EstrategiaTelegram")
  class Telegram {

    @Test
    @DisplayName("deve processar sucesso")
    void deveProcessarSucesso() {
      assertSucesso(new EstrategiaTelegram(telegramService), telegramService, TipoCanal.TELEGRAM);
    }

    @Test
    @DisplayName("deve processar falha")
    void deveProcessarFalha() {
      assertFalha(new EstrategiaTelegram(telegramService), telegramService, TipoCanal.TELEGRAM);
    }

    @Test
    @DisplayName("deve validar dados obrigatórios")
    void deveValidar() {
      assertValidacoes(new EstrategiaTelegram(telegramService));
    }
  }

  @Nested
  @DisplayName("EstrategiaFacebook")
  class Facebook {

    @Test
    @DisplayName("deve processar sucesso")
    void deveProcessarSucesso() {
      assertSucesso(new EstrategiaFacebook(facebookService), facebookService, TipoCanal.FACEBOOK);
    }

    @Test
    @DisplayName("deve processar falha")
    void deveProcessarFalha() {
      assertFalha(new EstrategiaFacebook(facebookService), facebookService, TipoCanal.FACEBOOK);
    }

    @Test
    @DisplayName("deve validar dados obrigatórios")
    void deveValidar() {
      assertValidacoes(new EstrategiaFacebook(facebookService));
    }
  }

  @Nested
  @DisplayName("EstrategiaTwitterX")
  class TwitterX {

    @Test
    @DisplayName("deve processar sucesso")
    void deveProcessarSucesso() {
      assertSucesso(new EstrategiaTwitterX(twitterXService), twitterXService, TipoCanal.TWITTER_X);
    }

    @Test
    @DisplayName("deve processar falha")
    void deveProcessarFalha() {
      assertFalha(new EstrategiaTwitterX(twitterXService), twitterXService, TipoCanal.TWITTER_X);
    }

    @Test
    @DisplayName("deve validar dados obrigatórios")
    void deveValidar() {
      assertValidacoes(new EstrategiaTwitterX(twitterXService));
    }
  }

  @Nested
  @DisplayName("EstrategiaInstagram")
  class Instagram {

    @Test
    @DisplayName("deve processar sucesso")
    void deveProcessarSucesso() {
      assertSucesso(new EstrategiaInstagram(instagramService), instagramService, TipoCanal.INSTAGRAM);
    }

    @Test
    @DisplayName("deve processar falha")
    void deveProcessarFalha() {
      assertFalha(new EstrategiaInstagram(instagramService), instagramService, TipoCanal.INSTAGRAM);
    }

    @Test
    @DisplayName("deve validar dados obrigatórios")
    void deveValidar() {
      assertValidacoes(new EstrategiaInstagram(instagramService));
    }
  }

  @Nested
  @DisplayName("EstrategiaEnvio")
  class ValidacoesBase {

    @Test
    @DisplayName("deve validar objeto nulo")
    void deveValidarObjetoNulo() {
      EstrategiaEnvio estrategia = new EstrategiaEmail(emailService);

      assertThatThrownBy(() -> estrategia.validarNaoNulo(null, "obrigatório"))
          .isInstanceOf(ValidationException.class)
          .hasMessageContaining("obrigatório");
      org.assertj.core.api.Assertions.assertThatCode(
          () -> estrategia.validarNaoNulo("ok", "obrigatório"))
          .doesNotThrowAnyException();
    }
  }
}
