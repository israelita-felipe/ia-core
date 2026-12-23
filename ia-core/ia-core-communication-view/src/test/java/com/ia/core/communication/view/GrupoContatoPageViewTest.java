package com.ia.core.communication.view;

import com.ia.core.communication.service.model.grupocontato.dto.GrupoContatoDTO;
import com.ia.core.communication.view.grupocontato.GrupoContatoManager;
import com.ia.core.communication.view.grupocontato.form.GrupoContatoFormViewModel;
import com.ia.core.communication.view.grupocontato.page.GrupoContatoPageView;
import com.ia.core.communication.view.grupocontato.page.GrupoContatoPageViewModel;
import com.ia.core.communication.view.grupocontato.page.GrupoContatoPageViewModelConfig;
import com.ia.core.communication.view.support.CommunicationViewTestSupport;
import com.ia.core.view.components.page.viewModel.IPageViewModel.PageAction;
import com.ia.core.view.manager.DefaultBaseManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes da página de GrupoContato.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Página de GrupoContato")
class GrupoContatoPageViewTest extends CommunicationViewTestSupport {

  @Mock
  private DefaultBaseManager<GrupoContatoDTO> service;
  @Mock
  private GrupoContatoManager grupoContatoManager;

  private GrupoContatoPageViewModel viewModel;
  private GrupoContatoPageView view;

  @BeforeEach
  void setUp() {
    viewModel = new GrupoContatoPageViewModel(
        new GrupoContatoPageViewModelConfig(service, grupoContatoManager));
    view = new GrupoContatoPageView(viewModel, viewFactory);
    addToUI(view);
  }

  @Test
  @DisplayName("constrói a página com lista, filtro e ações")
  void deveConstruirPagina() {
    assertThat(view.getViewModel()).isSameAs(viewModel);
    assertThat(view.getListView()).isNotNull();
    assertThat(view.getSearch()).isNotNull();
    assertThat(view.getChildren()).isNotEmpty();
    assertThat(view.getHelpTitle()).isNotBlank();
    assertThat(view.getHelpDescription()).isNotBlank();
  }

  @Test
  @DisplayName("ações padrão incluem visualizar e imprimir")
  void deveCriarAcoesPadrao() {
    assertThat(view.createDefaultPageActions())
        .extracting(PageAction::getIcon)
        .containsExactly(com.vaadin.flow.component.icon.VaadinIcon.EYE,
            com.vaadin.flow.component.icon.VaadinIcon.PRINT);
  }

  @Test
  @DisplayName("viewAction abre o editor de um item")
  void viewAction_deveAbrirEditor() {
    GrupoContatoDTO item = GrupoContatoDTO.builder().id(1L).nome("Grupo").build();

    view.viewAction(item);

    assertThat(view.getEditorView()).isNotNull();
  }

  @Test
  @DisplayName("imprimir delega ao relatório")
  void imprimir_deveDelegarAoRelatorio() {
    view.printAction(view.getListView());
  }
}
