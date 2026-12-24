package com.ia.core.communication.view;

import com.ia.core.communication.service.model.contatomensagem.dto.ContatoMensagemDTO;
import com.ia.core.communication.service.model.grupocontato.dto.GrupoContatoDTO;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import com.ia.core.communication.service.model.modelomensagem.dto.ModeloMensagemDTO;
import com.ia.core.communication.service.model.modelomensagem.dto.ProcessadorVariaveis;
import com.ia.core.communication.view.contatomensagem.ContatoMensagemManager;
import com.ia.core.communication.view.contatomensagem.page.ContatoMensagemPageView;
import com.ia.core.communication.view.contatomensagem.page.ContatoMensagemPageViewModel;
import com.ia.core.communication.view.contatomensagem.page.ContatoMensagemPageViewModelConfig;
import com.ia.core.communication.view.grupocontato.GrupoContatoManager;
import com.ia.core.communication.view.grupocontato.page.GrupoContatoPageView;
import com.ia.core.communication.view.grupocontato.page.GrupoContatoPageViewModel;
import com.ia.core.communication.view.grupocontato.page.GrupoContatoPageViewModelConfig;
import com.ia.core.communication.view.mensagem.MensagemManager;
import com.ia.core.communication.view.mensagem.page.MensagemPageView;
import com.ia.core.communication.view.mensagem.page.MensagemPageViewModel;
import com.ia.core.communication.view.mensagem.page.MensagemPageViewModelConfig;
import com.ia.core.communication.view.modelomensagem.ModeloMensagemManager;
import com.ia.core.communication.view.modelomensagem.page.ModeloMensagemPageView;
import com.ia.core.communication.view.modelomensagem.page.ModeloMensagemPageViewModel;
import com.ia.core.communication.view.modelomensagem.page.ModeloMensagemPageViewModelConfig;
import com.ia.core.communication.view.support.CommunicationViewTestSupport;
import com.ia.core.view.components.dialog.confirm.ConfirmDialogViewFactory;
import com.ia.core.view.components.dialog.exception.ExceptionDialogViewFactory;
import com.ia.core.view.components.dialog.factory.ViewFactory;
import com.ia.core.view.components.dialog.frame.FrameDialogViewFactory;
import com.ia.core.view.components.dialog.information.InformationDialogViewFactory;
import com.ia.core.view.components.page.viewModel.IPageViewModel.PageAction;
import com.ia.core.view.help.dialog.HelpDialogViewFactory;
import com.ia.core.view.manager.DefaultBaseManager;
import com.ia.core.view.translator.CoreViewTranslator;
import com.ia.core.view.utils.ReportUtils;
import com.vaadin.flow.component.UI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes das páginas (PageViews) de comunicação e de suas ações.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Páginas da view de comunicação")
class CommunicationPageViewsTest extends CommunicationViewTestSupport {

  @Mock
  private DefaultBaseManager<MensagemDTO> mensagemService;
  @Mock
  private DefaultBaseManager<ModeloMensagemDTO> modeloService;
  @Mock
  private DefaultBaseManager<GrupoContatoDTO> grupoService;
  @Mock
  private DefaultBaseManager<ContatoMensagemDTO> contatoService;
  @Mock
  private MensagemManager mensagemManager;
  @Mock
  private ModeloMensagemManager modeloMensagemManager;
  @Mock
  private GrupoContatoManager grupoContatoManager;
  @Mock
  private ContatoMensagemManager contatoMensagemManager;

  private MensagemPageView mensagemView;
  private MensagemPageViewModel mensagemViewModel;
  private ModeloMensagemPageView modeloView;
  private ModeloMensagemPageViewModel modeloViewModel;
  private TestableModeloMensagemPageView testableModeloView;
  private GrupoContatoPageView grupoView;
  private ContatoMensagemPageView contatoView;

  /** Subclasse que expõe os métodos protegidos da página de modelo de mensagem. */
  static class TestableModeloMensagemPageView extends ModeloMensagemPageView {

    TestableModeloMensagemPageView(ModeloMensagemPageViewModel viewModel, ViewFactory viewFactory) {
      super(viewModel, viewFactory);
    }

    void selecionarGrupo(ModeloMensagemDTO modelo) {
      selecionarGrupoParaEnvio(modelo);
    }

    void selecionarContato(ModeloMensagemDTO modelo) {
      selecionarContatoParaEnvio(modelo);
    }

    void enviarGrupo(ModeloMensagemDTO modelo, GrupoContatoDTO grupo) {
      enviarParaGrupo(modelo, grupo);
    }

    void enviarContato(ModeloMensagemDTO modelo, ContatoMensagemDTO contato) {
      enviarParaContato(modelo, contato);
    }

    boolean podeEnviarGrupo(ModeloMensagemDTO modelo) {
      return canEnviarParaGrupo(modelo);
    }

    boolean podeEnviarContato(ModeloMensagemDTO modelo) {
      return canEnviarParaContato(modelo);
    }

    ModeloMensagemManager manager() {
      return getModeloMensagemManager();
    }

    GrupoContatoManager grupoManager() {
      return getGrupoContatoManager();
    }

    ContatoMensagemManager contatoManager() {
      return getContatoMensagemManager();
    }
  }

  @BeforeEach
  void setUp() {
    // Confirmação que executa a ação, simulando o clique em "Sim" no diálogo.
    ConfirmDialogViewFactory confirmando = new ConfirmDialogViewFactory() {
      @Override
      public void show(Runnable action, String title, String message) {
        action.run();
      }
    };
    viewFactory = new ViewFactory(mock(InformationDialogViewFactory.class),
        mock(FrameDialogViewFactory.class),
        mock(ExceptionDialogViewFactory.class),
        confirmando,
        mock(HelpDialogViewFactory.class),
        mock(ReportUtils.class));

    mensagemViewModel = new MensagemPageViewModel(
        new MensagemPageViewModelConfig(mensagemService, mensagemManager,
            new ProcessadorVariaveis()));
    mensagemView = new MensagemPageView(mensagemViewModel, viewFactory);
    addToUI(mensagemView);

    modeloViewModel = new ModeloMensagemPageViewModel(
        new ModeloMensagemPageViewModelConfig(modeloService, modeloMensagemManager,
            grupoContatoManager, contatoMensagemManager));
    modeloView = new ModeloMensagemPageView(modeloViewModel, viewFactory);
    addToUI(modeloView);
    testableModeloView = new TestableModeloMensagemPageView(modeloViewModel, viewFactory);
    addToUI(testableModeloView);

    grupoView = new GrupoContatoPageView(
        new GrupoContatoPageViewModel(new GrupoContatoPageViewModelConfig(grupoService,
            grupoContatoManager)), viewFactory);
    addToUI(grupoView);

    contatoView = new ContatoMensagemPageView(
        new ContatoMensagemPageViewModel(new ContatoMensagemPageViewModelConfig(contatoService,
            contatoMensagemManager)), viewFactory);
    addToUI(contatoView);
  }

  @Test
  @DisplayName("MensagemPageView esconde as ações de novo e editar e envia mensagem")
  void mensagemPageView_deveEnviar() {
    assertThat(mensagemView.isNewButtonVisible()).isFalse();
    assertThat(mensagemView.isEditButtonVisible()).isFalse();
    MensagemDTO dto = MensagemDTO.builder().id(1L).build();

    PageAction<MensagemDTO> action = mensagemView.createEnviarMensagemAction();
    assertThat(action.getEnableFunction().apply(null)).isFalse();
    assertThat(action.getEnableFunction().apply(dto)).isTrue();

    action.getAction().run();
    mensagemViewModel.setSelected(dto);
    action.getAction().run();

    verify(mensagemManager).enviar(dto);
  }

  @Test
  @DisplayName("MensagemPageView executa as ações padrão da página")
  void mensagemPageView_deveExecutarAcoes() {
    MensagemDTO dto = MensagemDTO.builder().id(1L).build();

    mensagemView.createAction();
    mensagemView.copyAction(dto);
    mensagemView.editAction(dto);
    mensagemView.viewAction(dto);
    mensagemView.saveAction(dto);
    mensagemView.deleteAction(dto);
    mensagemView.showFilter();
    mensagemView.showFilter();
    mensagemView.refreshAll();

    verify(mensagemService, org.mockito.Mockito.atLeastOnce()).delete(1L);
    assertThat(mensagemView.getEditorView()).isNotNull();
  }

  @Test
  @DisplayName("MensagemPageView trata erro do serviço sem quebrar")
  void mensagemPageView_deveTratarErro() {
    MensagemDTO dto = MensagemDTO.builder().id(1L).build();
    doThrow(new IllegalStateException("falha")).when(mensagemService).delete(anyLong());

    mensagemView.deleteAction(dto);
    mensagemView.refreshAll();
  }

  @Test
  @DisplayName("ModeloMensagemPageView envia para grupo e contato")
  void modeloMensagemPageView_deveEnviarParaGrupoEContato() {
    ModeloMensagemDTO modelo = ModeloMensagemDTO.builder().id(1L).ativo(true).build();
    GrupoContatoDTO grupo = GrupoContatoDTO.builder().id(2L).build();
    ContatoMensagemDTO contato = ContatoMensagemDTO.builder().id(3L).build();

    assertThat(testableModeloView.podeEnviarGrupo(null)).isFalse();
    assertThat(testableModeloView.podeEnviarGrupo(ModeloMensagemDTO.builder().ativo(false).build()))
        .isFalse();
    assertThat(testableModeloView.podeEnviarGrupo(modelo)).isTrue();
    assertThat(testableModeloView.podeEnviarContato(modelo)).isTrue();

    testableModeloView.selecionarGrupo(null);
    testableModeloView.selecionarContato(null);
    testableModeloView.selecionarGrupo(modelo);
    testableModeloView.selecionarContato(modelo);
    testableModeloView.enviarGrupo(modelo, grupo);
    testableModeloView.enviarContato(modelo, contato);
    testableModeloView.enviarGrupo(null, grupo);
    testableModeloView.enviarContato(modelo, null);

    verify(modeloMensagemManager).enviarParaGrupo(1L, 2L);
    verify(modeloMensagemManager).enviarParaContato(1L, 3L);
    assertThat(testableModeloView.manager()).isSameAs(modeloMensagemManager);
    assertThat(testableModeloView.grupoManager()).isSameAs(grupoContatoManager);
    assertThat(testableModeloView.contatoManager()).isSameAs(contatoMensagemManager);
  }

  @Test
  @DisplayName("ModeloMensagemPageView executa as ações padrão da página")
  void modeloMensagemPageView_deveExecutarAcoes() {
    ModeloMensagemDTO dto = ModeloMensagemDTO.builder().id(1L).ativo(true).build();

    modeloView.createAction();
    modeloView.copyAction(dto);
    modeloView.editAction(dto);
    modeloView.viewAction(dto);
    modeloView.saveAction(dto);
    modeloView.deleteAction(dto);
    modeloView.refreshAll();

    assertThat(modeloView.createDefaultPageActions()).hasSizeGreaterThan(4);
    assertThat(modeloView.getEditorView()).isNotNull();
    verify(modeloService, org.mockito.Mockito.atLeastOnce()).delete(1L);
  }

  @Test
  @DisplayName("GrupoContatoPageView executa as ações padrão da página")
  void grupoContatoPageView_deveExecutarAcoes() {
    GrupoContatoDTO dto = GrupoContatoDTO.builder().id(1L).build();

    grupoView.viewAction(dto);
    grupoView.printAction(grupoView.getListView());
    grupoView.refreshAll();

    assertThat(grupoView.getEditorView()).isNotNull();
  }

  @Test
  @DisplayName("ContatoMensagemPageView executa as ações padrão da página")
  void contatoMensagemPageView_deveExecutarAcoes() {
    ContatoMensagemDTO dto = ContatoMensagemDTO.builder().id(1L).build();

    contatoView.viewAction(dto);
    contatoView.refreshAll();

    assertThat(contatoView.getEditorView()).isNotNull();
    assertThat(contatoView.getListView()).isNotNull();
  }

  @Test
  @DisplayName("Páginas tratam exceção ao abrir o editor de item inexistente")
  void pagina_deveTratarExcecaoAoEditar() {
    MensagemDTO dto = MensagemDTO.builder().id(1L).build();
    when(mensagemService.update(any(), any())).thenThrow(new IllegalStateException("falha"));

    mensagemView.editAction(dto);

    assertThat(mensagemView.getViewModel().getSelected()).isNotNull();
  }

  @Test
  @DisplayName("Ações de página desabilitam sem item selecionado")
  void acoes_devemDesabilitarSemSelecao() {
    mensagemViewModel.setSelected(null);
    mensagemView.getListView().deselectAll();
    mensagemView.refreshButtons();

    PageAction<MensagemDTO> nova = mensagemView.createNewAction();
    assertThat(nova.getEnableFunction().apply(MensagemDTO.builder().build())).isTrue();
  }

  @Test
  @DisplayName("getHelpTitle e getHelpDescription descrevem a página")
  void help_deveDescreverPagina() {
    assertThat(mensagemView.getHelpTitle()).isNotBlank();
    // Atualização de expectativa pela mudança de i18n (T-032): usa o bundle real
    // em pt-BR para validar o texto traduzido no lugar do literal hardcoded.
    UI.getCurrent().setLocale(Locale.of("pt", "BR"));
    when(vaadinService.getInstantiator().getI18NProvider())
        .thenReturn(new CoreViewTranslator("i18n/translations_service_model"));
    assertThat(mensagemView.getHelpDescription()).contains("Operações disponíveis");
    assertThat(contatoView.getHelpDescription()).isNotBlank();
    assertThat(grupoView.getHelpDescription()).isNotBlank();
  }

  @Test
  @DisplayName("Criação de editor trata erro do serviço")
  void criarEditor_deveTratarErro() {
    doThrow(new IllegalStateException("falha")).when(mensagemService).save(any());

    MensagemDTO criado = mensagemView.createAction();
    mensagemView.saveAction(criado);

    assertThat(criado).isNotNull();
  }

  @Test
  @DisplayName("View models de página criam e copiam objetos")
  void viewModels_devemCriarECopiar() {
    MensagemDTO mensagem = MensagemDTO.builder().id(9L).build();
    assertThat(mensagemViewModel.getId(mensagem)).isEqualTo(9L);
    assertThat(mensagemViewModel.createNewObject()).isNotNull();
    assertThat(mensagemViewModel.getType()).isEqualTo(MensagemDTO.class);
    assertThat(mensagemViewModel.cloneObject(null)).isNull();
    assertThat(mensagemViewModel.copyObject(null)).isNull();
    assertThat(mensagemViewModel.cloneObject(mensagem)).isNotNull();
    assertThat(mensagemViewModel.copyObject(mensagem)).isNotNull();
    assertThat(mensagemViewModel.getConfig()).isNotNull();
    assertThat(mensagemViewModel.getSearchRequestViewModel().getModel()).isNotNull();

    GrupoContatoDTO grupo = GrupoContatoDTO.builder().id(3L).build();
    assertThat(grupoView.getViewModel().getId(grupo)).isEqualTo(3L);
    assertThat(grupoView.getViewModel().createNewObject()).isNotNull();
    assertThat(grupoView.getViewModel().cloneObject(null)).isNull();
    assertThat(grupoView.getViewModel().copyObject(grupo)).isNotNull();
    assertThat(grupoView.getViewModel().getType()).isEqualTo(GrupoContatoDTO.class);

    ContatoMensagemDTO contato = ContatoMensagemDTO.builder().id(4L).build();
    assertThat(contatoView.getViewModel().getId(contato)).isEqualTo(4L);
    assertThat(contatoView.getViewModel().createNewObject()).isNotNull();
    assertThat(contatoView.getViewModel().copyObject(null)).isNull();
    assertThat(contatoView.getViewModel().cloneObject(contato)).isNotNull();
    assertThat(contatoView.getViewModel().getType()).isEqualTo(ContatoMensagemDTO.class);

    ModeloMensagemDTO modelo = ModeloMensagemDTO.builder().id(5L).build();
    assertThat(modeloViewModel.getId(modelo)).isEqualTo(5L);
    assertThat(modeloViewModel.createNewObject()).isNotNull();
    assertThat(modeloViewModel.cloneObject(null)).isNull();
    assertThat(modeloViewModel.copyObject(null)).isNull();
    assertThat(modeloViewModel.copyObject(modelo)).isNotNull();
    assertThat(modeloViewModel.getType()).isEqualTo(ModeloMensagemDTO.class);
    assertThat(modeloViewModel.getConfig().getModeloMensagemManager())
        .isSameAs(modeloMensagemManager);
    assertThat(modeloViewModel.getSearchRequestViewModel().getModel()).isNotNull();
  }
}
