package com.ia.core.quartz.view.quartz.list;

import com.ia.core.quartz.model.periodicidade.Frequencia;
import com.ia.core.quartz.service.model.periodicidade.dto.PeriodicidadeDTO;
import com.ia.core.quartz.service.model.recorrencia.dto.RecorrenciaDTO;
import com.ia.core.quartz.service.model.scheduler.dto.SchedulerConfigDTO;
import com.ia.core.quartz.view.QuartzVaadinViewTestBase;
import com.ia.core.view.components.list.viewModel.ListViewModel;
import com.ia.core.view.components.list.viewModel.ListViewModelConfig;
import com.vaadin.flow.component.UI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes da lista de configurações do scheduler.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@DisplayName("SchedulerConfigListView")
class SchedulerConfigListViewTest extends QuartzVaadinViewTestBase {

  private SchedulerConfigListView view;

  @BeforeEach
  void setUp() {
    ListViewModel<SchedulerConfigDTO> viewModel = new ListViewModel<>(
        new ListViewModelConfig<>(false)) {
      @Override
      public Class<SchedulerConfigDTO> getType() {
        return SchedulerConfigDTO.class;
      }
    };
    view = new SchedulerConfigListView(viewModel);
    UI.getCurrent().add(view);
  }

  @Test
  @DisplayName("cria as colunas da lista")
  void deveCriarColunas() {
    assertThat(view.getColumns()).hasSizeGreaterThanOrEqualTo(2);
  }

  @Test
  @DisplayName("formata periodicidade nula")
  void formatPeriodicidade_nula_deveRetornarVazio() {
    assertThat(view.formatPeriodicidade(null)).isEmpty();
  }

  @Test
  @DisplayName("formata periodicidade ativa sem regra")
  void formatPeriodicidade_ativaSemRegra_deveExibirAtivo() {
    assertThat(view.formatPeriodicidade(PeriodicidadeDTO.builder()
        .ativo(Boolean.TRUE).regra(null).build())).isEqualTo("Ativo: Sim");
  }

  @Test
  @DisplayName("formata periodicidade inativa com frequência")
  void formatPeriodicidade_inativaComRegra_deveExibirFrequencia() {
    String texto = view.formatPeriodicidade(PeriodicidadeDTO.builder()
        .ativo(Boolean.FALSE)
        .regra(RecorrenciaDTO.builder().frequency(Frequencia.MENSALMENTE)
            .build())
        .build());

    assertThat(texto).isEqualTo("Ativo: Não, Frequencia: MENSALMENTE");
  }

  @Test
  @DisplayName("ativo nulo é exibido como Não")
  void formatPeriodicidade_ativoNulo_deveExibirNao() {
    assertThat(view.formatPeriodicidade(PeriodicidadeDTO.builder()
        .ativo(null).regra(null).build())).isEqualTo("Ativo: Não");
  }
}
