package com.ia.core.llm.model.agente;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes do {@link ApiKeyEncryptionConverter}: cifragem em repouso do token do
 * provider.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("Cifragem da chave do agente")
class ApiKeyEncryptionConverterTest {

  private static final String PROPRIEDADE = "ia-core.llm.api-key.chave";
  private static final String CHAVE = Base64.getEncoder()
      .encodeToString("0123456789abcdef0123456789abcdef".getBytes());

  private final ApiKeyEncryptionConverter converter = new ApiKeyEncryptionConverter();

  @BeforeEach
  void setUp() {
    System.setProperty(PROPRIEDADE, CHAVE);
  }

  @AfterEach
  void tearDown() {
    System.clearProperty(PROPRIEDADE);
  }

  @Test
  @DisplayName("cifra e decifra o token (round-trip)")
  void deveCifrarEDecifrar() {
    String token = "oc_sk_token_de_teste_123";

    String noBanco = converter.convertToDatabaseColumn(token);

    assertThat(noBanco).startsWith("enc:").doesNotContain(token);
    assertThat(converter.convertToEntityAttribute(noBanco)).isEqualTo(token);
  }

  @Test
  @DisplayName("sem chave configurada, mantém o valor (compatibilidade)")
  void semChave_deveManterValor() {
    System.clearProperty(PROPRIEDADE);

    assertThat(converter.convertToDatabaseColumn("token")).isEqualTo("token");
    assertThat(converter.convertToEntityAttribute("token")).isEqualTo("token");
  }

  @Test
  @DisplayName("valor legado sem prefixo é lido sem alteração")
  void valorLegado_deveSerLidoSemAlteracao() {
    assertThat(converter.convertToEntityAttribute("token-legado")).isEqualTo("token-legado");
  }

  @Test
  @DisplayName("valor cifrado sem chave disponível falha")
  void cifradoSemChave_deveFalhar() {
    String noBanco = converter.convertToDatabaseColumn("token");
    System.clearProperty(PROPRIEDADE);

    assertThatThrownBy(() -> converter.convertToEntityAttribute(noBanco))
        .isInstanceOf(IllegalStateException.class);
  }
}
