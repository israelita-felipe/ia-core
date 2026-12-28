package com.ia.core.security.service.model.log.operation;

import com.ia.core.security.model.functionality.OperationEnum;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("LogOperationDetailsDTO")
class LogOperationDetailsTest {

  @Test
  @DisplayName("Deve calcular diff de criação")
  void deveCalcularDiffDeCriacao() {
    LogOperationDTO operation = LogOperationDTO.builder()
        .userName("usuario")
        .userCode("USR")
        .type("User")
        .valueId(1L)
        .operation(OperationEnum.CREATE)
        .newValue("{\"name\":\"João\",\"enabled\":true}")
        .build();

    LogOperationDetailsDTO details = new LogOperationDetailsDTO(operation);

    assertThat(details.getAllProperties()).containsExactlyInAnyOrder("name", "enabled");
    assertThat(details.getDiffProperties()).containsExactlyInAnyOrder("name", "enabled");
    assertThat(details.getDiffNewValue()).containsEntry("name", "João").containsEntry("enabled", true);
    assertThat(details.getDiffOldValue()).isEmpty();
    assertThat(details.getItens()).hasSize(2);
  }

  @Test
  @DisplayName("Deve calcular diff de atualização")
  void deveCalcularDiffDeAtualizacao() {
    LogOperationDTO operation = LogOperationDTO.builder()
        .userName("usuario")
        .userCode("USR")
        .type("User")
        .valueId(1L)
        .operation(OperationEnum.UPDATE)
        .oldValue("{\"name\":\"João\",\"enabled\":true}")
        .newValue("{\"name\":\"José\",\"enabled\":true,\"email\":\"jose@example.com\"}")
        .build();

    LogOperationDetailsDTO details = new LogOperationDetailsDTO(operation);

    assertThat(details.getDiffProperties()).containsExactlyInAnyOrder("name", "email");
    assertThat(details.getDiffOldValue()).containsEntry("name", "João");
    assertThat(details.getDiffNewValue()).containsEntry("name", "José").containsEntry("email", "jose@example.com");
    assertThat(details.getItens()).extracting(OperationItemDetailsDTO::getProperty)
        .containsExactlyInAnyOrder("name", "email");
  }

  @Test
  @DisplayName("Deve calcular diff de exclusão")
  void deveCalcularDiffDeExclusao() {
    LogOperationDTO operation = LogOperationDTO.builder()
        .userName("usuario")
        .userCode("USR")
        .type("User")
        .valueId(1L)
        .operation(OperationEnum.DELETE)
        .oldValue("{\"name\":\"João\"}")
        .build();

    LogOperationDetailsDTO details = new LogOperationDetailsDTO(operation);

    assertThat(details.getDiffProperties()).containsExactly("name");
    assertThat(details.getDiffOldValue()).containsEntry("name", "João");
    assertThat(details.getDiffNewValue()).isEmpty();
  }

  @Test
  @DisplayName("Deve clonar detalhes")
  void deveClonarDetalhes() {
    LogOperationDTO operation = LogOperationDTO.builder()
        .userName("usuario")
        .userCode("USR")
        .type("User")
        .valueId(1L)
        .operation(OperationEnum.CREATE)
        .newValue("{\"name\":\"João\"}")
        .build();
    LogOperationDetailsDTO details = new LogOperationDetailsDTO(operation);

    LogOperationDetailsDTO cloned = details.cloneObject();

    assertThat(cloned).isNotSameAs(details);
    assertThat(cloned.getLogOperation()).isSameAs(details.getLogOperation());
  }

  @Test
  @DisplayName("Deve exibir propriedades lidas em operacao de leitura")
  void deveExibirPropriedadesLidasEmOperacaoDeLeitura() {
    LogOperationDTO operation = LogOperationDTO.builder()
        .userName("usuario")
        .userCode("USR")
        .type("User")
        .valueId(1L)
        .operation(OperationEnum.READ)
        .newValue("{\"name\":\"João\",\"email\":\"joao@example.com\"}")
        .build();

    LogOperationDetailsDTO details = new LogOperationDetailsDTO(operation);

    // Leitura: newValue preenchido com propriedades do DTO lido
    assertThat(details.getAllProperties()).containsExactlyInAnyOrder("name", "email");
    assertThat(details.getDiffProperties()).containsExactlyInAnyOrder("name", "email");
    assertThat(details.getDiffNewValue()).containsEntry("name", "João")
        .containsEntry("email", "joao@example.com");
    assertThat(details.getDiffOldValue()).isEmpty();
    assertThat(details.getItens()).extracting(OperationItemDetailsDTO::getProperty)
        .containsExactlyInAnyOrder("name", "email");
    assertThat(details.getItens()).extracting(OperationItemDetailsDTO::getOldValue)
        .containsExactlyInAnyOrder(null, null);
    assertThat(details.getItens()).extracting(OperationItemDetailsDTO::getNewValue)
        .containsExactlyInAnyOrder("João", "joao@example.com");
  }

  @Test
  @DisplayName("Deve exibir propriedades lidas em operacao de leitura de lista")
  void deveExibirPropriedadesLidasEmOperacaoDeLeituraDeLista() {
    LogOperationDTO operation = LogOperationDTO.builder()
        .userName("usuario")
        .userCode("USR")
        .type("User")
        .valueId(null)
        .operation(OperationEnum.READ)
        .newValue("[{\"name\":\"João\",\"email\":\"joao@example.com\"},{\"name\":\"Maria\",\"email\":\"maria@example.com\"}]")
        .build();

    LogOperationDetailsDTO details = new LogOperationDetailsDTO(operation);

    // Leitura de lista: newValue preenchido com cada item como propriedade [0], [1], etc.
    assertThat(details.getDiffProperties()).containsExactlyInAnyOrder("[0]", "[1]");
    assertThat(details.getDiffNewValue())
        .containsEntry("[0]", Map.of("name", "João", "email", "joao@example.com"))
        .containsEntry("[1]", Map.of("name", "Maria", "email", "maria@example.com"));
    assertThat(details.getDiffOldValue()).isEmpty();
    assertThat(details.getItens()).extracting(OperationItemDetailsDTO::getProperty)
        .containsExactlyInAnyOrder("[0]", "[1]");
    assertThat(details.getItens()).extracting(OperationItemDetailsDTO::getOldValue)
        .containsExactlyInAnyOrder(null, null);
    assertThat(details.getItens()).extracting(OperationItemDetailsDTO::getNewValue)
        .containsExactlyInAnyOrder(
            Map.of("name", "João", "email", "joao@example.com"),
            Map.of("name", "Maria", "email", "maria@example.com"));
  }
}
