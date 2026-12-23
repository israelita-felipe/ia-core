package com.ia.core.security.view.log.operation.page;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes dos métodos padrão de {@link HasViewHistoryAction}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("HasViewHistoryAction")
class HasViewHistoryActionTest {

  @Test
  @DisplayName("executa antes, ação e depois na ordem")
  void deveExecutarNaOrdem() {
    List<String> chamadas = new ArrayList<>();
    HasViewHistoryAction<String> action = new HasViewHistoryAction<>() {
      @Override
      public void beforeViewHistory(String item) {
        chamadas.add("antes:" + item);
      }

      @Override
      public void viewHistoryAction(String item) {
        chamadas.add("acao:" + item);
      }

      @Override
      public void afterViewHistory(String item) {
        chamadas.add("depois:" + item);
      }
    };

    action.viewHistory("item");

    assertThat(chamadas).containsExactly("antes:item", "acao:item", "depois:item");
  }

  @Test
  @DisplayName("métodos padrão não fazem nada")
  void metodosPadraoNaoDevemFazerNada() {
    List<String> chamadas = new ArrayList<>();
    HasViewHistoryAction<String> action = new HasViewHistoryAction<>() {
      @Override
      public void viewHistoryAction(String item) {
        chamadas.add(item);
      }
    };

    action.beforeViewHistory("x");
    action.afterViewHistory("x");
    action.viewHistory("x");

    assertThat(chamadas).containsExactly("x");
  }
}
