package com.ia.core.quartz.view.job.form;

import com.ia.core.quartz.service.model.job.dto.QuartzJobDTO;
import com.ia.core.quartz.service.model.job.dto.QuartzJobTriggerDTO;
import com.ia.core.quartz.view.QuartzVaadinViewTestBase;
import com.ia.core.quartz.view.job.QuartzJobManager;
import com.ia.core.view.properties.IaTabSheet;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.TextArea;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes do formulário de Jobs do Quartz.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("QuartzJobFormView")
class QuartzJobFormViewTest extends QuartzVaadinViewTestBase {

  @Mock
  private QuartzJobManager quartzJobManager;

  private QuartzJobFormViewModel viewModel;
  private QuartzJobFormView view;

  @BeforeEach
  void setUp() {
    viewModel = new QuartzJobFormViewModel(
        new QuartzJobFormViewModelConfig(false, quartzJobManager));
    QuartzJobDTO job = QuartzJobDTO.builder()
        .jobName("job")
        .jobGroup("grupo")
        .description("descrição")
        .jobClassName("com.ia.core.Job")
        .durable(true)
        .requestsRecovery(true)
        .jobData(Map.of("chave", "valor"))
        .jobState("NORMAL")
        .numberOfExecutions(3)
        .lastExecutionTime(LocalDateTime.of(2026, 1, 1, 10, 0))
        .nextExecutionTime(LocalDateTime.of(2026, 1, 2, 10, 0))
        .build();
    when(quartzJobManager.findTriggersOfJob("job", "grupo"))
        .thenReturn(List.of(QuartzJobTriggerDTO.builder().build()));
    viewModel.setModel(job);
    view = new QuartzJobFormView(viewModel, null);
    UI.getCurrent().add(view);
  }

  @Test
  @DisplayName("cria as abas e os campos ligados ao modelo")
  void deveCriarAbasECampos() {
    assertThat(view.getChildren()).isNotEmpty();
    assertThat(view.getViewModel()).isSameAs(viewModel);
    verify(quartzJobManager).findTriggersOfJob("job", "grupo");
    assertThat(viewModel.getTriggers()).hasSize(1);
  }

  @Test
  @DisplayName("modelo sem nome ou grupo não carrega triggers")
  void modeloIncompleto_naoCarregaTriggers() {
    QuartzJobDTO semNome = QuartzJobDTO.builder().jobGroup("grupo").build();

    viewModel.setModel(semNome);

    assertThat(viewModel.getTriggers()).hasSize(1);
  }

  @Test
  @DisplayName("modelo nulo não carrega triggers")
  void modeloNulo_naoCarregaTriggers() {
    QuartzJobFormViewModel standalone = new QuartzJobFormViewModel(
        new QuartzJobFormViewModelConfig(false, quartzJobManager));

    standalone.setModel(null);

    assertThat(standalone.getModel()).isNull();
    assertThat(standalone.getTriggers()).isNull();
  }

  @Test
  @DisplayName("área de dados do job usa a classe de altura fluida")
  void areaDadosJobUsaAlturaFluida() {
    TabSheet tabSheet = descendants(view, TabSheet.class).get(0);
    Component dataTab = tabSheet.getComponent(tabSheet.getTabAt(2));

    assertThat(descendants(dataTab, TextArea.class))
        .anyMatch(area -> area.getClassNames().contains("job-data-text-area"));
  }

  @Test
  @DisplayName("somente leitura é refletido no view model")
  void readOnly_deveRefletir() {
    viewModel.setReadOnly(true);

    assertThat(viewModel.isReadOnly()).isTrue();
  }

  @Test
  @DisplayName("abas têm chaves estáveis e a seleção é preservada na recriação")
  void abasDevemPreservarSelecao() {
    IaTabSheet sheet = (IaTabSheet) descendants(view, TabSheet.class).get(0);
    assertThat(sheet.getSelectedKey()).contains(QuartzJobFormView.JOB_TAB);

    sheet.setSelectedTab(sheet.getTabAt(1));
    assertThat(sheet.getSelectedKey()).contains(QuartzJobFormView.STATE_TAB);

    sheet.removeAll();
    sheet.addTab(QuartzJobFormView.JOB_TAB, "Job", new Div());
    sheet.addTab(QuartzJobFormView.STATE_TAB, "Estado", new Div());
    sheet.addTab(QuartzJobFormView.DATA_TAB, "Dados", new Div());

    assertThat(sheet.getSelectedKey()).contains(QuartzJobFormView.STATE_TAB);
  }

  private static <C extends Component> List<C> descendants(Component root, Class<C> type) {
    List<C> result = new ArrayList<>();
    if (type.isInstance(root)) {
      result.add(type.cast(root));
    }
    root.getChildren().forEach(child -> result.addAll(descendants(child, type)));
    return result;
  }
}
