package com.ia.core.llm.service.model.acp;

import com.ia.core.service.dto.DTO;
import org.junit.jupiter.api.DisplayName;

/**
 * Testes para a classe AcpError.
 */
@DisplayName("Testes de AcpError")
class AcpErrorDTOTestCore extends com.ia.test.dto.CoreDTOUnitTest<AcpError> {

  @Override
  protected Class<?> getDtoInterface() {
    return DTO.class;
  }

  @org.junit.jupiter.api.Test
  @DisplayName("Deve criar AcpError com builder e todos os campos")
  void deveCriarComBuilder() {
    // Arrange & Act
    AcpError dto = AcpError.builder()
        .codigo("INVALID_REQUEST")
        .mensagem("Requisição inválida: campo texto é obrigatório")
        .detalhe("Validation failed: texto must not be blank")
        .build();

    // Assert
    org.assertj.core.api.Assertions.assertThat(dto).isNotNull();
    org.assertj.core.api.Assertions.assertThat(dto.getCodigo()).isEqualTo("INVALID_REQUEST");
    org.assertj.core.api.Assertions.assertThat(dto.getMensagem()).isEqualTo("Requisição inválida: campo texto é obrigatório");
    org.assertj.core.api.Assertions.assertThat(dto.getDetalhe()).isEqualTo("Validation failed: texto must not be blank");
  }

  @org.junit.jupiter.api.Test
  @DisplayName("Deve criar AcpError apenas com campos obrigatórios")
  void deveCriarComCamposObrigatorios() {
    // Arrange & Act
    AcpError dto = AcpError.builder()
        .codigo("MODEL_UNAVAILABLE")
        .mensagem("Modelo indisponível no momento")
        .build();

    // Assert
    org.assertj.core.api.Assertions.assertThat(dto).isNotNull();
    org.assertj.core.api.Assertions.assertThat(dto.getCodigo()).isEqualTo("MODEL_UNAVAILABLE");
    org.assertj.core.api.Assertions.assertThat(dto.getMensagem()).isEqualTo("Modelo indisponível no momento");
    org.assertj.core.api.Assertions.assertThat(dto.getDetalhe()).isNull();
  }

  @org.junit.jupiter.api.Test
  @DisplayName("Deve clonar objeto corretamente")
  void deveClonarObjeto() {
    // Arrange
    AcpError original = AcpError.builder()
        .codigo("RATE_LIMIT_EXCEEDED")
        .mensagem("Limite de requisições excedido")
        .detalhe("Retry after 60 seconds")
        .build();

    // Act
    AcpError clone = original.cloneObject();

    // Assert
    org.assertj.core.api.Assertions.assertThat(clone).isNotNull();
    org.assertj.core.api.Assertions.assertThat(clone.getCodigo()).isEqualTo(original.getCodigo());
    org.assertj.core.api.Assertions.assertThat(clone.getMensagem()).isEqualTo(original.getMensagem());
    org.assertj.core.api.Assertions.assertThat(clone.getDetalhe()).isEqualTo(original.getDetalhe());
    org.assertj.core.api.Assertions.assertThat(clone).isNotSameAs(original);
  }

  @org.junit.jupiter.api.Test
  @DisplayName("Deve copiar objeto zerando id e version")
  void deveCopiarObjeto() {
    // Arrange
    AcpError original = AcpError.builder()
        .codigo("INTERNAL_ERROR")
        .mensagem("Erro interno do servidor")
        .detalhe("Stack trace completo aqui...")
        .build();
    original.setId(789L);
    original.setVersion(2L);

    // Act
    AcpError copy = original.copyObject();

    // Assert
    org.assertj.core.api.Assertions.assertThat(copy.getCodigo()).isEqualTo(original.getCodigo());
    org.assertj.core.api.Assertions.assertThat(copy.getMensagem()).isEqualTo(original.getMensagem());
    org.assertj.core.api.Assertions.assertThat(copy.getDetalhe()).isEqualTo(original.getDetalhe());
    org.assertj.core.api.Assertions.assertThat(copy.getId()).isNull();
    org.assertj.core.api.Assertions.assertThat(copy.getVersion()).isEqualTo(com.ia.core.model.HasVersion.DEFAULT_VERSION);
  }

  @org.junit.jupiter.api.Test
  @DisplayName("toString não deve expor detalhe técnico")
  void toStringNaoDeveExporDetalheTecnico() {
    // Arrange
    AcpError dto = AcpError.builder()
        .codigo("AUTH_FAILED")
        .mensagem("Falha na autenticação")
        .detalhe("Invalid API key: sk-1234567890abcdef - full stack trace here")
        .build();

    // Act
    String toString = dto.toString();

    // Assert
    org.assertj.core.api.Assertions.assertThat(toString).contains("AUTH_FAILED");
    org.assertj.core.api.Assertions.assertThat(toString).contains("Falha na autenticação");
    org.assertj.core.api.Assertions.assertThat(toString).doesNotContain("sk-1234567890abcdef");
    org.assertj.core.api.Assertions.assertThat(toString).doesNotContain("stack trace");
    org.assertj.core.api.Assertions.assertThat(toString).doesNotContain("Invalid API key");
  }

  @org.junit.jupiter.api.Test
  @DisplayName("CAMPOS.values() deve conter todos os campos da classe")
  void camposValuesDeveConterTodosCampos() {
    // Act
    java.util.Set<String> campos = AcpError.CAMPOS.values();

    // Assert
    org.assertj.core.api.Assertions.assertThat(campos).contains(
        "codigo",
        "mensagem",
        "detalhe",
        "id",
        "version"
    );
    // Verificar que é imutável
    org.assertj.core.api.Assertions.assertThatThrownBy(() -> campos.add("novoCampo"))
        .isInstanceOf(UnsupportedOperationException.class);
  }
}