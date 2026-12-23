package com.ia.core.llm.service.skill.adapter;

import com.ia.core.llm.model.skill.Skill;
import com.ia.core.llm.model.skill.SkillTipo;
import com.ia.core.llm.service.skill.SkillRepository;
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
class SkillJpaRepositoryAdapterTest {

  @Mock
  private SkillRepository jpaRepository;

  @InjectMocks
  private SkillJpaRepositoryAdapter adapter;

  private Skill skill() {
    return Skill.builder().id(1L).identificador("ONTOLOGY_BUILDER").titulo("Ontology Builder").build();
  }

  @Test
  @DisplayName("delega as operações CRUD ao repositório JPA")
  void delegaCrud() {
    Skill skill = skill();
    when(jpaRepository.findAll()).thenReturn(List.of(skill));
    when(jpaRepository.findById(1L)).thenReturn(Optional.of(skill));
    when(jpaRepository.save(skill)).thenReturn(skill);
    when(jpaRepository.existsById(1L)).thenReturn(true);
    when(jpaRepository.count()).thenReturn(1L);

    assertThat(adapter.findAll()).containsExactly(skill);
    assertThat(adapter.findById(1L)).contains(skill);
    assertThat(adapter.save(skill)).isSameAs(skill);
    assertThat(adapter.existsById(1L)).isTrue();
    assertThat(adapter.count()).isEqualTo(1L);

    adapter.deleteById(1L);
    verify(jpaRepository).deleteById(1L);
    assertThat(adapter.getJpaRepository()).isSameAs(jpaRepository);
  }

  @Test
  @DisplayName("delega as consultas específicas ao repositório JPA")
  void delegaConsultasEspecificas() {
    Skill skill = skill();
    when(jpaRepository.findByTipo(SkillTipo.ONTOLOGY_BUILDER)).thenReturn(List.of(skill));
    when(jpaRepository.findByAtivoTrue()).thenReturn(List.of(skill));

    assertThat(adapter.findByTipo(SkillTipo.ONTOLOGY_BUILDER)).containsExactly(skill);
    assertThat(adapter.findAtivos()).containsExactly(skill);
  }
}
