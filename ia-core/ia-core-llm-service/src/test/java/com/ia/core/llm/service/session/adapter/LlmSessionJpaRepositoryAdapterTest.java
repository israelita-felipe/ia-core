package com.ia.core.llm.service.session.adapter;

import com.ia.core.llm.model.session.LlmSession;
import com.ia.core.llm.model.session.LlmSessionRepository;
import com.ia.core.llm.model.session.LlmSessionStatus;
import com.ia.core.llm.model.session.SessionType;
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
class LlmSessionJpaRepositoryAdapterTest {

  @Mock
  private LlmSessionRepository jpaRepository;

  @InjectMocks
  private LlmSessionJpaRepositoryAdapter adapter;

  private LlmSession sessao() {
    return LlmSession.builder()
        .id(1L)
        .sessionId("sid")
        .tipoSessao(SessionType.CHAT)
        .usuarioId("u")
        .status(LlmSessionStatus.ATIVA)
        .build();
  }

  @Test
  @DisplayName("delega as operações CRUD ao repositório JPA")
  void delegaCrud() {
    LlmSession sessao = sessao();
    when(jpaRepository.findAll()).thenReturn(List.of(sessao));
    when(jpaRepository.findById(1L)).thenReturn(Optional.of(sessao));
    when(jpaRepository.save(sessao)).thenReturn(sessao);
    when(jpaRepository.existsById(1L)).thenReturn(true);
    when(jpaRepository.count()).thenReturn(1L);

    assertThat(adapter.findAll()).containsExactly(sessao);
    assertThat(adapter.findById(1L)).contains(sessao);
    assertThat(adapter.save(sessao)).isSameAs(sessao);
    assertThat(adapter.existsById(1L)).isTrue();
    assertThat(adapter.count()).isEqualTo(1L);

    adapter.deleteById(1L);
    verify(jpaRepository).deleteById(1L);
  }

  @Test
  @DisplayName("delega as consultas específicas ao repositório JPA")
  void delegaConsultasEspecificas() {
    LlmSession sessao = sessao();
    when(jpaRepository.findBySessionId("sid")).thenReturn(Optional.of(sessao));
    when(jpaRepository.findByUsuarioId("u")).thenReturn(List.of(sessao));
    when(jpaRepository.findByStatus(LlmSessionStatus.ATIVA)).thenReturn(List.of(sessao));
    when(jpaRepository.existsBySessionId("sid")).thenReturn(true);

    assertThat(adapter.findBySessionId("sid")).contains(sessao);
    assertThat(adapter.findByUsuarioId("u")).containsExactly(sessao);
    assertThat(adapter.findByStatus(LlmSessionStatus.ATIVA)).containsExactly(sessao);
    assertThat(adapter.existsBySessionId("sid")).isTrue();
  }
}
