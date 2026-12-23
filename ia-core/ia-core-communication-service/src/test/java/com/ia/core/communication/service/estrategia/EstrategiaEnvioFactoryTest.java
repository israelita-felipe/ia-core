package com.ia.core.communication.service.estrategia;

import com.ia.core.communication.model.mensagem.TipoCanal;
import com.ia.core.communication.service.email.EstrategiaEmail;
import com.ia.core.communication.service.facebook.EstrategiaFacebook;
import com.ia.core.communication.service.instagram.EstrategiaInstagram;
import com.ia.core.communication.service.sms.EstrategiaSms;
import com.ia.core.communication.service.telegram.EstrategiaTelegram;
import com.ia.core.communication.service.twitter.EstrategiaTwitterX;
import com.ia.core.communication.service.whatsapp.EstrategiaWhatsApp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes de {@link EstrategiaEnvioFactory}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("EstrategiaEnvioFactory")
class EstrategiaEnvioFactoryTest {

  @Mock
  private EstrategiaWhatsApp estrategiaWhatsApp;
  @Mock
  private EstrategiaSms estrategiaSms;
  @Mock
  private EstrategiaEmail estrategiaEmail;
  @Mock
  private EstrategiaTelegram estrategiaTelegram;
  @Mock
  private EstrategiaFacebook estrategiaFacebook;
  @Mock
  private EstrategiaTwitterX estrategiaTwitterX;
  @Mock
  private EstrategiaInstagram estrategiaInstagram;

  private EstrategiaEnvioFactory factory;

  @BeforeEach
  void setUp() {
    factory = new EstrategiaEnvioFactory(estrategiaWhatsApp, estrategiaSms,
        estrategiaEmail, estrategiaTelegram, estrategiaFacebook,
        estrategiaTwitterX, estrategiaInstagram);
  }

  @Test
  @DisplayName("deve criar a estratégia de cada canal suportado")
  void deveCriarEstrategiaPorCanal() {
    assertThat(factory.criarEstrategia(TipoCanal.WHATSAPP)).isSameAs(estrategiaWhatsApp);
    assertThat(factory.criarEstrategia(TipoCanal.SMS)).isSameAs(estrategiaSms);
    assertThat(factory.criarEstrategia(TipoCanal.EMAIL)).isSameAs(estrategiaEmail);
    assertThat(factory.criarEstrategia(TipoCanal.TELEGRAM)).isSameAs(estrategiaTelegram);
    assertThat(factory.criarEstrategia(TipoCanal.FACEBOOK)).isSameAs(estrategiaFacebook);
    assertThat(factory.criarEstrategia(TipoCanal.TWITTER_X)).isSameAs(estrategiaTwitterX);
    assertThat(factory.criarEstrategia(TipoCanal.INSTAGRAM)).isSameAs(estrategiaInstagram);
  }

  @Test
  @DisplayName("deve rejeitar canal nulo")
  void deveRejeitarCanalNulo() {
    assertThatThrownBy(() -> factory.criarEstrategia(null))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("não pode ser nulo");
  }

  @Test
  @DisplayName("deve rejeitar canal WEBHOOK")
  void deveRejeitarWebhook() {
    assertThatThrownBy(() -> factory.criarEstrategia(TipoCanal.WEBHOOK))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("WEBHOOK");
  }

  @Test
  @DisplayName("deve indicar canais suportados")
  void deveIndicarCanaisSuportados() {
    assertThat(factory.isCanalSuportado(TipoCanal.EMAIL)).isTrue();
    assertThat(factory.isCanalSuportado(TipoCanal.WEBHOOK)).isFalse();
    assertThat(factory.isCanalSuportado(null)).isFalse();
  }
}
