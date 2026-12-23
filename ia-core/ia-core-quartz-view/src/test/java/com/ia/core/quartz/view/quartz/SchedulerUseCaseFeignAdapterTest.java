package com.ia.core.quartz.view.quartz;

import com.ia.core.quartz.service.model.scheduler.dto.SchedulerConfigDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.quartz.SchedulerException;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes do adapter Feign do caso de uso do Scheduler.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SchedulerUseCaseFeignAdapter")
class SchedulerUseCaseFeignAdapterTest {

  @Mock
  private QuartzClient client;

  private SchedulerUseCaseFeignAdapter adapter;

  /**
   * Cria o adapter sobre o cliente mockado.
   */
  @BeforeEach
  void setUp() {
    adapter = new SchedulerUseCaseFeignAdapter(client);
  }

  @Test
  @DisplayName("delega as operações do scheduler ao cliente")
  void operacoesDoScheduler_devemDelegar() throws SchedulerException {
    List<SchedulerConfigDTO> ativos = List.of(SchedulerConfigDTO.builder().build());
    Map<String, String> classes = Map.of("com.ia.core.Job", "Job");
    when(client.findAtivos()).thenReturn(ativos);
    when(client.getAvaliableJobClasses()).thenReturn(classes);

    assertThat(adapter.findAtivos()).isSameAs(ativos);
    assertThat(adapter.getAvaliableJobClasses()).isSameAs(classes);
    adapter.verificarAtualizacoes();
    adapter.iniciarJobs();

    verify(client).verificarAtualizacoes();
    verify(client).iniciarJobs();
  }

  @Test
  @DisplayName("delega as operações CRUD e de validação ao cliente")
  void operacoesCrud_devemDelegar() {
    SchedulerConfigDTO dto = SchedulerConfigDTO.builder().build();
    SearchRequestDTO request = SearchRequestDTO.builder().build();
    Page<SchedulerConfigDTO> page = Page.empty();
    when(client.save(dto)).thenReturn(dto);
    when(client.find(1L)).thenReturn(dto);
    when(client.count(request)).thenReturn(2);
    when(client.findAll(request)).thenReturn(page);
    when(client.validate(dto)).thenReturn(List.of("erro"));

    assertThat(adapter.save(dto)).isSameAs(dto);
    assertThat(adapter.find(1L)).isSameAs(dto);
    assertThat(adapter.count(request)).isEqualTo(2);
    assertThat(adapter.findAll(request)).isSameAs(page);
    assertThat(adapter.validate(dto)).containsExactly("erro");
    adapter.delete(1L);

    verify(client).delete(1L);
  }
}
