package com.ia.core.quartz.view.quartz.form;

import com.ia.core.quartz.service.model.scheduler.dto.SchedulerConfigDTO;
import com.ia.core.quartz.view.QuartzVaadinViewTestBase;
import com.ia.core.quartz.view.quartz.QuartzManager;
import com.ia.core.quartz.view.quartz.triggers.page.SchedulerConfigTriggerCollectionPageView;
import com.ia.core.view.components.page.PageView;
import com.ia.core.view.properties.IaTabSheet;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.tabs.TabSheet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes do formulário de configuração do scheduler.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SchedulerConfigFormView")
class SchedulerConfigFormViewTest extends QuartzVaadinViewTestBase {

  @Mock
  private QuartzManager quartzManager;

  private SchedulerConfigFormViewModel viewModel;
  private SchedulerConfigFormView view;

  @BeforeEach
  void setUp() {
    when(quartzManager.getAvaliableJobClasses())
        .thenReturn(Map.of("com.ia.core.Job", "Job"));
    viewModel = new SchedulerConfigFormViewModel(
        new SchedulerConfigFormViewModelConfig(false, quartzManager));
    viewModel.setModel(SchedulerConfigDTO.builder()
        .jobClassName("com.ia.core.Job")
        .build());
    view = new SchedulerConfigFormView(viewModel, null);
    UI.getCurrent().add(view);
  }

  @Test
  @DisplayName("cria as abas, a periodicidade e a página de triggers")
  void deveCriarEstruturaCompleta() {
    assertThat(view.getChildren()).isNotEmpty();
    assertThat(view.getViewModel()).isSameAs(viewModel);
    assertThat(viewModel.getPeriodicidadeFormViewModel()).isNotNull();
    assertThat(viewModel.getSchedulerConfigTriggerCollectionPageViewModel())
        .isNotNull();
    verify(quartzManager).getAvaliableJobClasses();
  }

  @Test
  @DisplayName("somente leitura propaga para periodicidade e triggers")
  void readOnly_devePropagar() {
    viewModel.setReadOnly(true);

    assertThat(viewModel.isReadOnly()).isTrue();
    assertThat(viewModel.getPeriodicidadeFormViewModel().isReadOnly())
        .isTrue();
    assertThat(viewModel.getSchedulerConfigTriggerCollectionPageViewModel()
        .isReadOnly()).isTrue();
  }

  @Test
  @DisplayName("modelo nulo não propaga periodicidade")
  void modeloNulo_naoPropaga() {
    SchedulerConfigFormViewModel standalone = new SchedulerConfigFormViewModel(
        new SchedulerConfigFormViewModelConfig(false, quartzManager));

    standalone.setModel(null);

    assertThat(standalone.getModel()).isNull();
  }

  @Test
  @DisplayName("a única TabSheet é a de periodicidade, com um eixo e a principal primeiro")
  void deveTerSomenteAbasDePeriodicidade() {
    var sheets = descendantsOf(view, TabSheet.class);

    assertThat(sheets).hasSize(1);
    IaTabSheet sheet = (IaTabSheet) sheets.get(0);
    assertThat(sheet.getTabCount()).isEqualTo(3);
    assertThat(sheet.getSelectedKey()).contains("basic");
  }

  @Test
  @DisplayName("triggers usam barra de ações simples em vez de segunda toolbar")
  void triggersDevemUsarBarraDeAcoesSimples() {
    assertThat(descendantsOf(view, SchedulerConfigTriggerCollectionPageView.class))
        .hasSize(1);
    assertThat(descendantsOf(view, TabSheet.class)).hasSize(1);
    assertThat(descendantsOf(view, HorizontalLayout.class))
        .anyMatch(bar -> bar.getClassNames()
            .contains(PageView.INLINE_ACTION_BAR_CSS_CLASS));
  }

  @Test
  @DisplayName("seções identificam job, triggers e periodicidade")
  void secoesDevemIdentificarConteudos() {
    assertThat(descendantsOf(view, H3.class))
        .extracting(H3::getText)
        .containsExactly("quartz.job", "scheduler.config.trigger.tab",
                         "periodicidade");
  }
}
