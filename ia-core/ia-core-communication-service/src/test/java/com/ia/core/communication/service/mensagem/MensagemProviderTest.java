package com.ia.core.communication.service.mensagem;

import com.ia.core.communication.model.mensagem.TipoCanal;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes do contrato default de {@link MensagemProvider}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("MensagemProvider")
class MensagemProviderTest {

  private final MensagemProvider provider = new MensagemProvider() {
    @Override
    public ResultadoEnvio enviar(MensagemDTO mensagem) {
      return ResultadoEnvio.sucesso(mensagem != null ? mensagem.getCredenciais() : null);
    }

    @Override
    public boolean validarWebhook(String payload, String signature) {
      return false;
    }
  };

  private static MensagemDTO mensagem() {
    return MensagemDTO.builder()
        .telefoneDestinatario("destino")
        .tipoCanal(TipoCanal.EMAIL)
        .build();
  }

  @Test
  @DisplayName("deve injetar credenciais e delegar para enviar")
  void deveInjetarCredenciais() {
    MensagemDTO mensagem = mensagem();

    ResultadoEnvio resultado = provider.enviar(mensagem, "{\"token\":\"x\"}");

    assertThat(mensagem.getCredenciais()).isEqualTo("{\"token\":\"x\"}");
    assertThat(resultado.getMessageId()).isEqualTo("{\"token\":\"x\"}");
  }

  @Test
  @DisplayName("não deve injetar credenciais nulas ou em branco")
  void naoDeveInjetarCredenciaisInvalidas() {
    MensagemDTO mensagem = mensagem();

    provider.enviar(mensagem, null);
    assertThat(mensagem.getCredenciais()).isNull();

    provider.enviar(mensagem, "  ");
    assertThat(mensagem.getCredenciais()).isNull();
  }

  @Test
  @DisplayName("deve aceitar mensagem nula sem lançar exceção")
  void deveAceitarMensagemNula() {
    ResultadoEnvio resultado = provider.enviar(null, "credenciais");

    assertThat(resultado.isSucesso()).isTrue();
    assertThat(resultado.getMessageId()).isNull();
  }

  @Test
  @DisplayName("validarWebhook é responsabilidade da implementação")
  void validarWebhook() {
    assertThat(provider.validarWebhook("payload", "assinatura")).isFalse();
  }
}
