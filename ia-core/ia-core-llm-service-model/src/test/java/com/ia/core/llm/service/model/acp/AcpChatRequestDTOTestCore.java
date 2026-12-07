package com.ia.core.llm.service.model.acp;

import com.ia.core.service.dto.DTO;
import org.junit.jupiter.api.DisplayName;

/**
 * Testes para a classe AcpChatRequest.
 */
@DisplayName("Testes de AcpChatRequest")
class AcpChatRequestDTOTestCore extends com.ia.test.dto.CoreDTOUnitTest<AcpChatRequest> {

  @Override
  protected Class<?> getDtoInterface() {
    return DTO.class;
  }

  @org.junit.jupiter.api.Test
  @DisplayName("Deve criar AcpChatRequest com builder e todos os campos")
  void deveCriarComBuilder() {
    // Arrange & Act
    AcpChatRequest dto = AcpChatRequest.builder()
        .texto("Olá, como vai?")
        .sessionId("sessao-123")
        .modelo("gpt-4")
        .temperatura(0.7)
        .maxTokens(2048)
        .skills(java.util.List.of("skill1", "skill2"))
        .tools(java.util.List.of("tool1", "tool2"))
        .build();

    // Assert
    org.assertj.core.api.Assertions.assertThat(dto).isNotNull();
    org.assertj.core.api.Assertions.assertThat(dto.getTexto()).isEqualTo("Olá, como vai?");
    org.assertj.core.api.Assertions.assertThat(dto.getSessionId()).isEqualTo("sessao-123");
    org.assertj.core.api.Assertions.assertThat(dto.getModelo()).isEqualTo("gpt-4");
    org.assertj.core.api.Assertions.assertThat(dto.getTemperatura()).isEqualTo(0.7);
    org.assertj.core.api.Assertions.assertThat(dto.getMaxTokens()).isEqualTo(2048);
    org.assertj.core.api.Assertions.assertThat(dto.getSkills()).containsExactly("skill1", "skill2");
    org.assertj.core.api.Assertions.assertThat(dto.getTools()).containsExactly("tool1", "tool2");
  }

  @org.junit.jupiter.api.Test
  @DisplayName("Deve criar AcpChatRequest apenas com campos obrigatórios")
  void deveCriarComCamposObrigatorios() {
    // Arrange & Act
    AcpChatRequest dto = AcpChatRequest.builder()
        .texto("Mensagem obrigatória")
        .sessionId("sessao-456")
        .build();

    // Assert
    org.assertj.core.api.Assertions.assertThat(dto).isNotNull();
    org.assertj.core.api.Assertions.assertThat(dto.getTexto()).isEqualTo("Mensagem obrigatória");
    org.assertj.core.api.Assertions.assertThat(dto.getSessionId()).isEqualTo("sessao-456");
    org.assertj.core.api.Assertions.assertThat(dto.getModelo()).isNull();
    org.assertj.core.api.Assertions.assertThat(dto.getTemperatura()).isNull();
    org.assertj.core.api.Assertions.assertThat(dto.getMaxTokens()).isNull();
    org.assertj.core.api.Assertions.assertThat(dto.getSkills()).isEmpty();
    org.assertj.core.api.Assertions.assertThat(dto.getTools()).isEmpty();
  }

  @org.junit.jupiter.api.Test
  @DisplayName("Deve clonar objeto corretamente")
  void deveClonarObjeto() {
    // Arrange
    AcpChatRequest original = AcpChatRequest.builder()
        .texto("Texto original")
        .sessionId("sessao-clone")
        .modelo("llama3")
        .temperatura(0.5)
        .maxTokens(1024)
        .skills(java.util.List.of("skill-a"))
        .tools(java.util.List.of("tool-a"))
        .build();

    // Act
    AcpChatRequest clone = original.cloneObject();

    // Assert
    org.assertj.core.api.Assertions.assertThat(clone).isNotNull();
    org.assertj.core.api.Assertions.assertThat(clone.getTexto()).isEqualTo(original.getTexto());
    org.assertj.core.api.Assertions.assertThat(clone.getSessionId()).isEqualTo(original.getSessionId());
    org.assertj.core.api.Assertions.assertThat(clone.getModelo()).isEqualTo(original.getModelo());
    org.assertj.core.api.Assertions.assertThat(clone.getTemperatura()).isEqualTo(original.getTemperatura());
    org.assertj.core.api.Assertions.assertThat(clone.getMaxTokens()).isEqualTo(original.getMaxTokens());
    org.assertj.core.api.Assertions.assertThat(clone.getSkills()).containsExactlyElementsOf(original.getSkills());
    org.assertj.core.api.Assertions.assertThat(clone.getTools()).containsExactlyElementsOf(original.getTools());
    org.assertj.core.api.Assertions.assertThat(clone).isNotSameAs(original);
    org.assertj.core.api.Assertions.assertThat(clone.getSkills()).isNotSameAs(original.getSkills());
    org.assertj.core.api.Assertions.assertThat(clone.getTools()).isNotSameAs(original.getTools());
  }

  @org.junit.jupiter.api.Test
  @DisplayName("Deve copiar objeto zerando id e version")
  void deveCopiarObjeto() {
    // Arrange
    AcpChatRequest original = AcpChatRequest.builder()
        .texto("Texto para copy")
        .sessionId("sessao-copy")
        .build();
    original.setId(123L);
    original.setVersion(5L);

    // Act
    AcpChatRequest copy = original.copyObject();

    // Assert
    org.assertj.core.api.Assertions.assertThat(copy.getTexto()).isEqualTo(original.getTexto());
    org.assertj.core.api.Assertions.assertThat(copy.getSessionId()).isEqualTo(original.getSessionId());
    org.assertj.core.api.Assertions.assertThat(copy.getId()).isNull();
    org.assertj.core.api.Assertions.assertThat(copy.getVersion()).isEqualTo(com.ia.core.model.HasVersion.DEFAULT_VERSION);
  }

  @org.junit.jupiter.api.Test
  @DisplayName("toString não deve expor texto sensível")
  void toStringNaoDeveExporTextoSensivel() {
    // Arrange
    AcpChatRequest dto = AcpChatRequest.builder()
        .texto("Texto sensível com senha: 123456")
        .sessionId("sessao-segura")
        .modelo("gpt-4")
        .build();

    // Act
    String toString = dto.toString();

    // Assert
    org.assertj.core.api.Assertions.assertThat(toString).contains("sessao-segura");
    org.assertj.core.api.Assertions.assertThat(toString).contains("gpt-4");
    org.assertj.core.api.Assertions.assertThat(toString).doesNotContain("Texto sensível");
    org.assertj.core.api.Assertions.assertThat(toString).doesNotContain("senha");
    org.assertj.core.api.Assertions.assertThat(toString).doesNotContain("123456");
  }

  @org.junit.jupiter.api.Test
  @DisplayName("CAMPOS.values() deve conter todos os campos da classe")
  void camposValuesDeveConterTodosCampos() {
    // Act
    java.util.Set<String> campos = AcpChatRequest.CAMPOS.values();

    // Assert
    org.assertj.core.api.Assertions.assertThat(campos).contains(
        "texto",
        "sessionId",
        "modelo",
        "temperatura",
        "maxTokens",
        "skills",
        "tools",
        "id",
        "version"
    );
    // Verificar que é imutável
    org.assertj.core.api.Assertions.assertThatThrownBy(() -> campos.add("novoCampo"))
        .isInstanceOf(UnsupportedOperationException.class);
  }
}