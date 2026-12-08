package com.ia.core.llm.service.model.acp;

import com.ia.core.service.dto.DTO;
import org.junit.jupiter.api.DisplayName;

/**
 * Testes para a classe AcpChatResponse.
 */
@DisplayName("Testes de AcpChatResponse")
class AcpChatResponseDTOTestCore extends com.ia.test.dto.CoreDTOUnitTest<AcpChatResponse> {

  @Override
  protected Class<?> getDtoInterface() {
    return DTO.class;
  }

  @org.junit.jupiter.api.Test
  @DisplayName("Deve criar AcpChatResponse com builder e todos os campos")
  void deveCriarComBuilder() {
    // Arrange & Act
    AcpChatResponse dto = AcpChatResponse.builder()
        .resposta("Olá! Tudo bem? Como posso ajudar?")
        .sessionId("sessao-123")
        .modelo("gpt-4")
        .tempoExecucao(1500L)
        .build();

    // Assert
    org.assertj.core.api.Assertions.assertThat(dto).isNotNull();
    org.assertj.core.api.Assertions.assertThat(dto.getResposta()).isEqualTo("Olá! Tudo bem? Como posso ajudar?");
    org.assertj.core.api.Assertions.assertThat(dto.getSessionId()).isEqualTo("sessao-123");
    org.assertj.core.api.Assertions.assertThat(dto.getModelo()).isEqualTo("gpt-4");
    org.assertj.core.api.Assertions.assertThat(dto.getTempoExecucao()).isEqualTo(1500L);
  }

  @org.junit.jupiter.api.Test
  @DisplayName("Deve clonar objeto corretamente")
  void deveClonarObjeto() {
    // Arrange
    AcpChatResponse original = AcpChatResponse.builder()
        .resposta("Resposta original")
        .sessionId("sessao-clone")
        .modelo("llama3")
        .tempoExecucao(2000L)
        .build();

    // Act
    AcpChatResponse clone = original.cloneObject();

    // Assert
    org.assertj.core.api.Assertions.assertThat(clone).isNotNull();
    org.assertj.core.api.Assertions.assertThat(clone.getResposta()).isEqualTo(original.getResposta());
    org.assertj.core.api.Assertions.assertThat(clone.getSessionId()).isEqualTo(original.getSessionId());
    org.assertj.core.api.Assertions.assertThat(clone.getModelo()).isEqualTo(original.getModelo());
    org.assertj.core.api.Assertions.assertThat(clone.getTempoExecucao()).isEqualTo(original.getTempoExecucao());
    org.assertj.core.api.Assertions.assertThat(clone).isNotSameAs(original);
  }

  @org.junit.jupiter.api.Test
  @DisplayName("Deve copiar objeto zerando id e version")
  void deveCopiarObjeto() {
    // Arrange
    AcpChatResponse original = AcpChatResponse.builder()
        .resposta("Resposta para copy")
        .sessionId("sessao-copy")
        .modelo("claude-3")
        .tempoExecucao(1000L)
        .build();
    original.setId(456L);
    original.setVersion(3L);

    // Act
    AcpChatResponse copy = original.copyObject();

    // Assert
    org.assertj.core.api.Assertions.assertThat(copy.getResposta()).isEqualTo(original.getResposta());
    org.assertj.core.api.Assertions.assertThat(copy.getSessionId()).isEqualTo(original.getSessionId());
    org.assertj.core.api.Assertions.assertThat(copy.getModelo()).isEqualTo(original.getModelo());
    org.assertj.core.api.Assertions.assertThat(copy.getTempoExecucao()).isEqualTo(original.getTempoExecucao());
    org.assertj.core.api.Assertions.assertThat(copy.getId()).isNull();
    org.assertj.core.api.Assertions.assertThat(copy.getVersion()).isEqualTo(com.ia.core.model.HasVersion.DEFAULT_VERSION);
  }

  @org.junit.jupiter.api.Test
  @DisplayName("toString não deve expor resposta completa")
  void toStringNaoDeveExporRespostaCompleta() {
    // Arrange
    AcpChatResponse dto = AcpChatResponse.builder()
        .resposta("Resposta muito longa que pode conter informações sensíveis como CPF 123.456.789-00")
        .sessionId("sessao-segura")
        .modelo("gpt-4")
        .tempoExecucao(1234L)
        .build();

    // Act
    String toString = dto.toString();

    // Assert
    org.assertj.core.api.Assertions.assertThat(toString).contains("sessao-segura");
    org.assertj.core.api.Assertions.assertThat(toString).contains("gpt-4");
    org.assertj.core.api.Assertions.assertThat(toString).contains("1234ms");
    org.assertj.core.api.Assertions.assertThat(toString).doesNotContain("Resposta muito longa");
    org.assertj.core.api.Assertions.assertThat(toString).doesNotContain("CPF");
    org.assertj.core.api.Assertions.assertThat(toString).doesNotContain("123.456.789-00");
  }

  @org.junit.jupiter.api.Test
  @DisplayName("CAMPOS.values() deve conter todos os campos da classe")
  void camposValuesDeveConterTodosCampos() {
    // Act
    java.util.Set<String> campos = AcpChatResponse.CAMPOS.values();

    // Assert
    org.assertj.core.api.Assertions.assertThat(campos).contains(
        "resposta",
        "sessionId",
        "modelo",
        "tempoExecucao",
        "id",
        "version"
    );
    // Verificar que é imutável
    org.assertj.core.api.Assertions.assertThatThrownBy(() -> campos.add("novoCampo"))
        .isInstanceOf(UnsupportedOperationException.class);
  }
}