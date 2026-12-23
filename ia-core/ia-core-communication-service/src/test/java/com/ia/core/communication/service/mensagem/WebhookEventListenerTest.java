package com.ia.core.communication.service.mensagem;

import com.ia.core.communication.model.mensagem.Mensagem;
import com.ia.core.communication.model.mensagem.StatusMensagem;
import com.ia.core.communication.service.mensagem.port.MensagemRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes de {@link WebhookEventListener}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("WebhookEventListener")
class WebhookEventListenerTest {

  private static final LocalDateTime TIMESTAMP = LocalDateTime.of(2026, 1, 2, 3, 4, 5);

  @Mock
  private MensagemRepositoryPort mensagemRepository;

  private WebhookEventListener listener;

  @BeforeEach
  void setUp() {
    listener = new WebhookEventListener(mensagemRepository);
  }

  private Mensagem mensagemExistente() {
    Mensagem mensagem = new Mensagem();
    mensagem.setIdExterno("ext-1");
    when(mensagemRepository.findByIdExterno("ext-1")).thenReturn(Optional.of(mensagem));
    when(mensagemRepository.save(any(Mensagem.class))).thenAnswer(i -> i.getArgument(0));
    return mensagem;
  }

  @Test
  @DisplayName("deve atualizar status e data de envio")
  void deveAtualizarEnvio() {
    Mensagem mensagem = mensagemExistente();

    listener.onMensagemEnviada("ext-1", TIMESTAMP);

    assertThat(mensagem.getStatusMensagem()).isEqualTo(StatusMensagem.ENVIADA);
    assertThat(mensagem.getDataEnvio()).isEqualTo(TIMESTAMP);
    verify(mensagemRepository).save(mensagem);
  }

  @Test
  @DisplayName("deve atualizar status e data de entrega")
  void deveAtualizarEntrega() {
    Mensagem mensagem = mensagemExistente();

    listener.onMensagemEntregue("ext-1", TIMESTAMP);

    assertThat(mensagem.getStatusMensagem()).isEqualTo(StatusMensagem.ENTREGUE);
    assertThat(mensagem.getDataEntrega()).isEqualTo(TIMESTAMP);
  }

  @Test
  @DisplayName("deve atualizar status e data de leitura")
  void deveAtualizarLeitura() {
    Mensagem mensagem = mensagemExistente();

    listener.onMensagemLida("ext-1", TIMESTAMP);

    assertThat(mensagem.getStatusMensagem()).isEqualTo(StatusMensagem.LIDA);
    assertThat(mensagem.getDataLeitura()).isEqualTo(TIMESTAMP);
  }

  @Test
  @DisplayName("deve registrar falha com motivo")
  void deveRegistrarFalha() {
    Mensagem mensagem = mensagemExistente();

    listener.onMensagemFalha("ext-1", "número inválido", TIMESTAMP);

    assertThat(mensagem.getStatusMensagem()).isEqualTo(StatusMensagem.FALHA);
    assertThat(mensagem.getMotivoFalha()).isEqualTo("número inválido");
    verify(mensagemRepository).save(mensagem);
  }

  @Test
  @DisplayName("não deve salvar quando a mensagem não existe")
  void naoDeveSalvarQuandoAusente() {
    when(mensagemRepository.findByIdExterno("ext-404")).thenReturn(Optional.empty());

    listener.onMensagemEnviada("ext-404", TIMESTAMP);
    listener.onMensagemEntregue("ext-404", TIMESTAMP);
    listener.onMensagemLida("ext-404", TIMESTAMP);
    listener.onMensagemFalha("ext-404", "erro", TIMESTAMP);

    verify(mensagemRepository, never()).save(any());
  }
}
