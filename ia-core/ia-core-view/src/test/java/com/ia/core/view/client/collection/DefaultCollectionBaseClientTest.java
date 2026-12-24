package com.ia.core.view.client.collection;

import com.ia.core.service.dto.request.SearchRequestDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de {@link DefaultCollectionBaseClient}: contagem e paginação sobre a
 * coleção em memória, inclusive quando {@code getData()} retorna nulo.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("DefaultCollectionBaseClient")
class DefaultCollectionBaseClientTest {

  private final List<String> data =
    new ArrayList<>(List.of("a", "b", "c", "d", "e"));

  private final DefaultCollectionBaseClient<String> client =
    new DefaultCollectionBaseClient<>() {
      @Override
      public Collection<String> getData() {
        return data;
      }

      @Override
      public Long getId(String object) {
        return (long) data.indexOf(object);
      }
    };

  private final DefaultCollectionBaseClient<String> emptyClient =
    new DefaultCollectionBaseClient<>() {
      @Override
      public Collection<String> getData() {
        return null;
      }

      @Override
      public Long getId(String object) {
        return null;
      }
    };

  @Test
  @DisplayName("count conta os itens da coleção")
  void countCountsItems() {
    assertThat(client.count(null)).isEqualTo(5);
    assertThat(client.count(SearchRequestDTO.builder().build())).isEqualTo(5);
  }

  @Test
  @DisplayName("count com getData nulo retorna zero em vez de NPE")
  void countWithNullDataReturnsZero() {
    assertThat(emptyClient.count(null)).isZero();
    assertThat(emptyClient.count(SearchRequestDTO.builder().build())).isZero();
  }

  @Test
  @DisplayName("findAll pagina pelo tamanho da página, não por início + tamanho")
  void findAllPagesBySize() {
    assertThat(client.findAll(SearchRequestDTO.builder().page(0).size(2).build())
      .getContent()).containsExactly("a", "b");
    assertThat(client.findAll(SearchRequestDTO.builder().page(1).size(2).build())
      .getContent()).containsExactly("c", "d");
    assertThat(client.findAll(SearchRequestDTO.builder().page(2).size(2).build())
      .getContent()).containsExactly("e");
  }

  @Test
  @DisplayName("findAll com getData nulo retorna página vazia em vez de NPE")
  void findAllWithNullDataReturnsEmptyPage() {
    assertThat(emptyClient.findAll(SearchRequestDTO.builder().build())
      .getContent()).isEmpty();
  }
}
