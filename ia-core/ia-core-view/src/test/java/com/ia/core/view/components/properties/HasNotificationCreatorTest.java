package com.ia.core.view.components.properties;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.notification.Notification;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de defaults de {@link HasNotificationCreator}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("HasNotificationCreator")
class HasNotificationCreatorTest {

  private final CreatorTestSupport creator = new CreatorTestSupport();

  @Test
  @DisplayName("cria notificação com mensagem, duração e posição padrão")
  void deveCriarNotificacaoComDefaults() {
    Notification notification = creator.createNotification("Registro salvo");

    assertThat(notification.getText()).isEqualTo("Registro salvo");
    assertThat(notification.getDuration())
      .isEqualTo(HasNotificationCreator.DEFAULT_NOTIFICATION_DURATION);
    assertThat(notification.getPosition())
      .isEqualTo(HasNotificationCreator.DEFAULT_NOTIFICATION_POSITION);
    assertThat(notification.isOpened()).isFalse();
  }

  @Test
  @DisplayName("cria notificação com duração e posição explícitas")
  void deveCriarNotificacaoComValoresExplicitos() {
    Notification notification = creator.createNotification("Erro", 5000,
                                                           Notification.Position.TOP_CENTER);

    assertThat(notification.getDuration()).isEqualTo(5000);
    assertThat(notification.getPosition())
      .isEqualTo(Notification.Position.TOP_CENTER);
  }

  @Test
  @DisplayName("abre a notificação ao exibir")
  void deveAbrirNotificacaoAoExibir() {
    UI ui = new UI();
    UI.setCurrent(ui);
    try {
      Notification notification = creator.showNotification("Aviso");

      assertThat(notification.isOpened()).isTrue();
    } finally {
      UI.setCurrent(null);
    }
  }
}
