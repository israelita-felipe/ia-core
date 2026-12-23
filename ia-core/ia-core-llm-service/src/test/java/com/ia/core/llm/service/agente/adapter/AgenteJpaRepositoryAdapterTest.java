package com.ia.core.llm.service.agente.adapter;

import com.ia.core.llm.model.agente.Agente;
import com.ia.core.llm.service.agente.AgenteRepository;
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
class AgenteJpaRepositoryAdapterTest {

  @Mock
  private AgenteRepository jpaRepository;

  @InjectMocks
  private AgenteJpaRepositoryAdapter adapter;

  private Agente agente() {
    return Agente.builder().id(1L).identificador("agente-1").titulo("Agente 1").build();
  }

  @Test
  @DisplayName("delega as operações CRUD ao repositório JPA")
  void delegaCrud() {
    Agente agente = agente();
    when(jpaRepository.findAll()).thenReturn(List.of(agente));
    when(jpaRepository.findById(1L)).thenReturn(Optional.of(agente));
    when(jpaRepository.save(agente)).thenReturn(agente);
    when(jpaRepository.existsById(1L)).thenReturn(true);
    when(jpaRepository.count()).thenReturn(1L);

    assertThat(adapter.findAll()).containsExactly(agente);
    assertThat(adapter.findById(1L)).contains(agente);
    assertThat(adapter.save(agente)).isSameAs(agente);
    assertThat(adapter.existsById(1L)).isTrue();
    assertThat(adapter.count()).isEqualTo(1L);

    adapter.deleteById(1L);
    verify(jpaRepository).deleteById(1L);
    assertThat(adapter.getJpaRepository()).isSameAs(jpaRepository);
  }

  @Test
  @DisplayName("delega as consultas específicas ao repositório JPA")
  void delegaConsultasEspecificas() {
    Agente agente = agente();
    when(jpaRepository.findByIdentificador("agente-1")).thenReturn(Optional.of(agente));
    when(jpaRepository.findByAtivoTrue()).thenReturn(List.of(agente));

    assertThat(adapter.findByIdentificador("agente-1")).contains(agente);
    assertThat(adapter.findAtivos()).containsExactly(agente);
  }
}
