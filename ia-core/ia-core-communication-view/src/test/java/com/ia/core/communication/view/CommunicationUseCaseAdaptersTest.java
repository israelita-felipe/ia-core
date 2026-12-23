package com.ia.core.communication.view;

import com.ia.core.communication.service.model.enviomensagem.dto.EnvioMensagemRequestDTO;
import com.ia.core.communication.service.model.enviomensagem.dto.EnvioMensagemResponseDTO;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import com.ia.core.communication.service.model.modelomensagem.dto.ModeloMensagemDTO;
import com.ia.core.communication.view.mensagem.MensagemClient;
import com.ia.core.communication.view.mensagem.MensagemUseCaseFeignAdapter;
import com.ia.core.communication.view.modelomensagem.ModeloMensagemClient;
import com.ia.core.communication.view.modelomensagem.ModeloMensagemUseCaseFeignAdapter;
import com.ia.core.service.dto.request.SearchRequestDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Page;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes dos adapters Feign dos use cases de comunicação.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Adapters Feign dos use cases de comunicação")
class CommunicationUseCaseAdaptersTest {

  @Mock
  private MensagemClient mensagemClient;

  @Mock
  private ModeloMensagemClient modeloMensagemClient;

  @Test
  @DisplayName("MensagemUseCaseFeignAdapter delega todas as operações")
  void mensagemAdapter_deveDelegar() {
    MensagemUseCaseFeignAdapter adapter = new MensagemUseCaseFeignAdapter(mensagemClient);
    MensagemDTO dto = MensagemDTO.builder().build();
    SearchRequestDTO request = SearchRequestDTO.builder().build();
    EnvioMensagemRequestDTO envio = mock(EnvioMensagemRequestDTO.class);
    EnvioMensagemResponseDTO respostaEnvio = mock(EnvioMensagemResponseDTO.class);
    when(mensagemClient.save(dto)).thenReturn(dto);
    when(mensagemClient.find(1L)).thenReturn(dto);
    when(mensagemClient.count(any())).thenReturn(2);
    when(mensagemClient.findAll(request)).thenReturn(Page.empty());
    when(mensagemClient.enviar(dto)).thenReturn(dto);
    when(mensagemClient.enviarEmMassa(envio)).thenReturn(respostaEnvio);
    when(mensagemClient.enviarBatch(1L, 2L)).thenReturn("ok");

    assertThat(adapter.save(dto)).isSameAs(dto);
    adapter.delete(1L);
    assertThat(adapter.count(request)).isEqualTo(2);
    assertThat(adapter.findAll(request)).isEmpty();
    assertThat(adapter.enviar(dto)).isSameAs(dto);
    assertThat(adapter.enviarEmMassa(envio)).isSameAs(respostaEnvio);
    assertThat(adapter.enviarBatch(1L, 2L)).isEqualTo("ok");
    verify(mensagemClient).delete(1L);
  }

  @Test
  @DisplayName("ModeloMensagemUseCaseFeignAdapter delega todas as operações")
  void modeloAdapter_deveDelegar() {
    ModeloMensagemUseCaseFeignAdapter adapter =
        new ModeloMensagemUseCaseFeignAdapter(modeloMensagemClient);
    ModeloMensagemDTO dto = ModeloMensagemDTO.builder().build();
    SearchRequestDTO request = SearchRequestDTO.builder().build();
    when(modeloMensagemClient.save(dto)).thenReturn(dto);
    when(modeloMensagemClient.find(1L)).thenReturn(dto);
    when(modeloMensagemClient.count(any())).thenReturn(1);
    when(modeloMensagemClient.findAll(request)).thenReturn(Page.empty());
    when(modeloMensagemClient.aplicarTemplate(1L, Map.of("k", "v"))).thenReturn("texto");

    assertThat(adapter.save(dto)).isSameAs(dto);
    adapter.delete(1L);
    assertThat(adapter.count(request)).isEqualTo(1);
    assertThat(adapter.findAll(request)).isEmpty();
    assertThat(adapter.aplicarTemplate(1L, Map.of("k", "v"))).isEqualTo("texto");
    adapter.enviarParaGrupo(1L, 2L);
    adapter.enviarParaContato(1L, 3L);

    verify(modeloMensagemClient).delete(1L);
    verify(modeloMensagemClient).enviarParaGrupo(1L, 2L);
    verify(modeloMensagemClient).enviarParaContato(1L, 3L);
  }
}
