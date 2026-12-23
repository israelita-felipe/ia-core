package com.ia.core.owl.service.axioma.adapter;

import com.ia.core.owl.model.axiom.Axioma;
import com.ia.core.owl.service.axioma.AxiomaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AxiomaJpaRepositoryAdapterTest {

  @Mock
  private AxiomaRepository jpaRepository;

  @InjectMocks
  private AxiomaJpaRepositoryAdapter adapter;

  private Axioma axioma() {
    return Axioma.builder().id(1L).uri("http://example.com/A").expressao("Class: ex:A").build();
  }

  @Test
  @DisplayName("delega as operações CRUD ao repositório JPA")
  void delegaCrud() {
    Axioma axioma = axioma();
    when(jpaRepository.findAll()).thenReturn(List.of(axioma));
    when(jpaRepository.findById(1L)).thenReturn(Optional.of(axioma));
    when(jpaRepository.save(axioma)).thenReturn(axioma);
    when(jpaRepository.existsById(1L)).thenReturn(true);
    when(jpaRepository.count()).thenReturn(1L);

    assertThat(adapter.findAll()).containsExactly(axioma);
    assertThat(adapter.findById(1L)).contains(axioma);
    assertThat(adapter.save(axioma)).isSameAs(axioma);
    assertThat(adapter.existsById(1L)).isTrue();
    assertThat(adapter.count()).isEqualTo(1L);

    adapter.deleteById(1L);
    verify(jpaRepository).deleteById(1L);
    assertThat(adapter.getJpaRepository()).isSameAs(jpaRepository);
  }

  @Test
  @DisplayName("delega a consulta de axiomas ativos ao repositório JPA")
  void delegaConsultaAtivos() {
    Axioma axioma = axioma();
    when(jpaRepository.findByAtivoTrue()).thenReturn(List.of(axioma));

    assertThat(adapter.findAtivos()).containsExactly(axioma);
  }
}
