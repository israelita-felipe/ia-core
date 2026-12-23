package com.ia.core.communication.service.mensagem;

import com.ia.core.communication.model.mensagem.StatusMensagem;
import com.ia.core.communication.model.mensagem.TipoCanal;
import com.ia.core.communication.service.estrategia.EstrategiaEnvio;
import com.ia.core.communication.service.estrategia.EstrategiaEnvioFactory;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Testes de {@link MensagemSender}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MensagemSender")
class MensagemSenderTest {

  @Mock
  private EstrategiaEnvioFactory estrategiaEnvioFactory;
  @Mock
  private MensagemProvider mensagemProvider;

  private List<StatusMensagem> statusSalvos;
  private Function<MensagemDTO, MensagemDTO> saveFunction;

  @BeforeEach
  void setUp() {
    statusSalvos = new ArrayList<>();
    saveFunction = dto -> {
      statusSalvos.add(dto.getStatusMensagem());
      return dto;
    };
  }

  private static MensagemDTO mensagem() {
    return MensagemDTO.builder()
        .telefoneDestinatario("destino")
        .corpoMensagem("corpo")
        .tipoCanal(TipoCanal.EMAIL)
        .build();
  }

  private EstrategiaEnvio estrategiaQueRetorna(ResultadoEnvio resultado) {
    return new EstrategiaEnvio(mensagemProvider) {
      @Override
      protected void validar(MensagemDTO dto) {
        // sem validação no fake
      }

      @Override
      protected ResultadoEnvio enviar(MensagemDTO dto) {
        return resultado;
      }

      @Override
      protected MensagemDTO processarResultado(MensagemDTO dto, ResultadoEnvio envio) {
        dto.setStatusMensagem(envio.isSucesso() ? StatusMensagem.ENVIADA : StatusMensagem.FALHA);
        dto.setMotivoFalha(envio.getErro());
        return dto;
      }
    };
  }

  private EstrategiaEnvio estrategiaComErro() {
    return new EstrategiaEnvio(mensagemProvider) {
      @Override
      protected void validar(MensagemDTO dto) {
        // sem validação no fake
      }

      @Override
      protected ResultadoEnvio enviar(MensagemDTO dto) {
        throw new IllegalStateException("falha no provedor");
      }

      @Override
      protected MensagemDTO processarResultado(MensagemDTO dto, ResultadoEnvio resultado) {
        return dto;
      }
    };
  }

  @Nested
  @DisplayName("Sem estratégia")
  class SemEstrategia {

    @Test
    @DisplayName("deve marcar falha quando factory é nula")
    void deveMarcarFalhaSemFactory() {
      MensagemSender sender = new MensagemSender(null, saveFunction);

      MensagemDTO resultado = sender.enviar(mensagem());

      assertThat(resultado.getStatusMensagem()).isEqualTo(StatusMensagem.FALHA);
      assertThat(resultado.getMotivoFalha()).contains("EstrategiaEnvioFactory");
    }

    @Test
    @DisplayName("deve marcar falha quando canal é inválido")
    void deveMarcarFalhaCanalInvalido() {
      when(estrategiaEnvioFactory.criarEstrategia(any()))
          .thenThrow(new IllegalArgumentException("canal inválido"));
      MensagemSender sender = new MensagemSender(estrategiaEnvioFactory, saveFunction);

      MensagemDTO resultado = sender.enviar(mensagem());

      assertThat(resultado.getStatusMensagem()).isEqualTo(StatusMensagem.FALHA);
      assertThat(resultado.getMotivoFalha()).isEqualTo("canal inválido");
    }

    @Test
    @DisplayName("deve marcar falha quando a preparação lança exceção")
    void deveMarcarFalhaAoPreparar() {
      when(estrategiaEnvioFactory.criarEstrategia(any()))
          .thenThrow(new IllegalStateException("erro inesperado"));
      MensagemSender sender = new MensagemSender(estrategiaEnvioFactory, saveFunction);

      MensagemDTO resultado = sender.enviar(mensagem());

      assertThat(resultado.getStatusMensagem()).isEqualTo(StatusMensagem.FALHA);
      assertThat(resultado.getMotivoFalha()).isEqualTo("erro inesperado");
    }
  }

  @Nested
  @DisplayName("Com estratégia")
  class ComEstrategia {

    @Test
    @DisplayName("deve salvar como PENDENTE antes e ENVIADA depois")
    void deveSalvarComoPendenteAntes() {
      when(estrategiaEnvioFactory.criarEstrategia(any()))
          .thenReturn(estrategiaQueRetorna(ResultadoEnvio.sucesso("ID")));
      MensagemSender sender = new MensagemSender(estrategiaEnvioFactory, saveFunction);

      MensagemDTO resultado = sender.enviar(mensagem());

      assertThat(statusSalvos).containsExactly(StatusMensagem.PENDENTE, StatusMensagem.ENVIADA);
      assertThat(resultado.getStatusMensagem()).isEqualTo(StatusMensagem.ENVIADA);
    }

    @Test
    @DisplayName("deve marcar falha quando a estratégia lança exceção")
    void deveMarcarFalhaNaEstrategia() {
      when(estrategiaEnvioFactory.criarEstrategia(any())).thenReturn(estrategiaComErro());
      MensagemSender sender = new MensagemSender(estrategiaEnvioFactory, saveFunction);

      MensagemDTO resultado = sender.enviar(mensagem());

      assertThat(resultado.getStatusMensagem()).isEqualTo(StatusMensagem.FALHA);
      assertThat(resultado.getMotivoFalha()).isEqualTo("falha no provedor");
      assertThat(statusSalvos).containsExactly(StatusMensagem.PENDENTE, StatusMensagem.FALHA);
    }
  }
}
