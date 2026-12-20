package com.ia.core.service.dto.sort;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes para SortDirection.
 */
@DisplayName("SortDirection Tests")
class SortDirectionTest {

  @Nested
  @DisplayName("valores")
  class Valores {

    @Test
    @DisplayName("deve ter valores ASC e DESC")
    void testEnumValues() {
      assertThat(SortDirection.values()).containsExactly(SortDirection.ASC, SortDirection.DESC);
    }

    @Test
    @DisplayName("deve ter valor ASC")
    void testAscValue() {
      assertThat(SortDirection.ASC).isNotNull();
    }

    @Test
    @DisplayName("deve ter valor DESC")
    void testDescValue() {
      assertThat(SortDirection.DESC).isNotNull();
    }
  }

  @Nested
  @DisplayName("valueOf")
  class ValueOf {

    @Test
    @DisplayName("deve retornar ASC para string 'ASC'")
    void testValueOfAsc() {
      assertThat(SortDirection.valueOf("ASC")).isEqualTo(SortDirection.ASC);
    }

    @Test
    @DisplayName("deve retornar DESC para string 'DESC'")
    void testValueOfDesc() {
      assertThat(SortDirection.valueOf("DESC")).isEqualTo(SortDirection.DESC);
    }
  }

  @Nested
  @DisplayName("ordinal")
  class Ordinal {

    @Test
    @DisplayName("deve ter ordinal 0 para ASC")
    void testOrdinalAsc() {
      assertThat(SortDirection.ASC.ordinal()).isEqualTo(0);
    }

    @Test
    @DisplayName("deve ter ordinal 1 para DESC")
    void testOrdinalDesc() {
      assertThat(SortDirection.DESC.ordinal()).isEqualTo(1);
    }
  }

  @Nested
  @DisplayName("name")
  class Name {

    @Test
    @DisplayName("deve ter nome 'ASC' para ASC")
    void testNameAsc() {
      assertThat(SortDirection.ASC.name()).isEqualTo("ASC");
    }

    @Test
    @DisplayName("deve ter nome 'DESC' para DESC")
    void testNameDesc() {
      assertThat(SortDirection.DESC.name()).isEqualTo("DESC");
    }
  }
}
