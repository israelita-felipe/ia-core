package com.ia.core.llm.view;

import com.ia.core.llm.service.model.dialogo.DialogoRequestDTO;
import com.ia.core.llm.service.model.dialogo.DialogoResponseDTO;
import com.ia.core.llm.service.model.ontologia.OntologiaDTO;
import com.ia.core.llm.service.model.dialogo.DialogoUseCase;
import com.ia.core.llm.view.dialogo.DialogoManager;
import com.ia.core.llm.view.dialogo.DialogoManagerConfig;
import com.ia.core.llm.view.ontologia.OntologiaManager;
import com.ia.core.llm.view.ontologia.visualizador.OntologiaVisualizerViewModel;
import com.ia.core.llm.view.tool.ViewToolCatalog;
import com.ia.core.llm.view.validacao.ValidacaoManager;
import com.ia.core.llm.view.validacao.page.ValidacaoPageView;
import com.ia.core.llm.view.validacao.page.ValidacaoPageViewModel;
import com.ia.core.view.CoreVaadinViewBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;

/**
 * Testes de componentes e serviços da camada de view LLM.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Componentes da view LLM")
class LlmViewComponentsTest extends CoreVaadinViewBase {

  @Mock
  private DialogoManagerConfig dialogoManagerConfig;

  @Mock
  private DialogoUseCase dialogoUseCase;

  @Mock
  private ValidacaoManager validacaoManager;

  @Mock
  private OntologiaManager ontologiaManager;

  @Test
  @DisplayName("DialogoManager delega ao cliente")
  void dialogoManager_deveDelegarAoClient() {
    doReturn(dialogoUseCase).when(dialogoManagerConfig).getUseCase();
    DialogoManager manager = new DialogoManager(dialogoManagerConfig);
    DialogoRequestDTO request = DialogoRequestDTO.builder().texto("oi").sessionId("s").build();
    DialogoResponseDTO response = DialogoResponseDTO.builder().resposta("ok").build();
    when(dialogoUseCase.dialogar(request)).thenReturn(response);

    assertThat(manager.dialogar(request)).isSameAs(response);
  }

  @Test
  @DisplayName("ValidacaoPageView renderiza os componentes")
  void validacaoPageView_deveRenderizar() {
    ValidacaoPageView view = new ValidacaoPageView(validacaoManager);

    addToUI(view);

    assertThat(view.getComponentCount()).isPositive();
  }

  @Test
  @DisplayName("ValidacaoPageViewModel expõe estado somente leitura")
  void validacaoPageViewModel_deveExporEstado() {
    ValidacaoPageViewModel viewModel = new ValidacaoPageViewModel(validacaoManager);

    viewModel.validarOntologia();

    assertThat(viewModel.getResultadoAtual()).isNull();
    assertThat(viewModel.isReadOnly()).isTrue();
    viewModel.setReadOnly(false);
    assertThat(viewModel.isReadOnly()).isTrue();
  }

  @Test
  @DisplayName("OntologiaVisualizerViewModel carrega a ontologia do manager")
  void ontologiaVisualizerViewModel_deveCarregar() {
    OntologiaDTO dto = OntologiaDTO.builder().build();
    when(ontologiaManager.find(7L)).thenReturn(dto);
    OntologiaVisualizerViewModel viewModel = new OntologiaVisualizerViewModel(ontologiaManager);

    viewModel.carregarOntologia(7L);

    assertThat(viewModel.getOntologiaAtual()).isSameAs(dto);
    assertThat(viewModel.isReadOnly()).isTrue();
    viewModel.setReadOnly(false);
    assertThat(viewModel.isReadOnly()).isTrue();
  }

  @Test
  @DisplayName("ViewToolCatalog responde às tools de UI")
  void viewToolCatalog_deveResponderAsTools() {
    ViewToolCatalog catalog = new ViewToolCatalog();

    assertThat(catalog.navigateToAgent()).isNotBlank();
    assertThat(catalog.updateAgentStatus("ATIVO")).contains("ATIVO");
    assertThat(catalog.loadChatHistory("u1")).contains("u1");
    assertThat(catalog.showNotification("msg", "INFO")).contains("msg");
  }
}
