package com.ia.core.communication.view;

import com.ia.core.communication.model.mensagem.StatusMensagem;
import com.ia.core.communication.model.mensagem.TipoCanal;
import com.ia.core.communication.service.model.contatomensagem.dto.ContatoMensagemDTO;
import com.ia.core.communication.service.model.grupocontato.dto.GrupoContatoDTO;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import com.ia.core.communication.service.model.modelomensagem.dto.ModeloMensagemDTO;
import com.ia.core.communication.service.model.modelomensagem.dto.ProcessadorVariaveis;
import com.ia.core.communication.view.contatomensagem.ContatoMensagemManager;
import com.ia.core.communication.view.contatomensagem.form.ContatoMensagemFormView;
import com.ia.core.communication.view.contatomensagem.form.ContatoMensagemFormViewModel;
import com.ia.core.communication.view.contatomensagem.form.ContatoMensagemFormViewModelConfig;
import com.ia.core.communication.view.grupocontato.GrupoContatoManager;
import com.ia.core.communication.view.grupocontato.form.GrupoContatoFormView;
import com.ia.core.communication.view.grupocontato.form.GrupoContatoFormViewModel;
import com.ia.core.communication.view.grupocontato.form.GrupoContatoFormViewModelConfig;
import com.ia.core.communication.view.mensagem.MensagemManager;
import com.ia.core.communication.view.mensagem.component.VariableSidebarComponent;
import com.ia.core.communication.view.mensagem.form.MensagemFormView;
import com.ia.core.communication.view.mensagem.form.MensagemFormViewModel;
import com.ia.core.communication.view.mensagem.form.MensagemFormViewModelConfig;
import com.ia.core.communication.view.modelomensagem.ModeloMensagemManager;
import com.ia.core.communication.view.modelomensagem.form.ModeloMensagemFormView;
import com.ia.core.communication.view.modelomensagem.form.ModeloMensagemFormViewModel;
import com.ia.core.communication.view.modelomensagem.form.ModeloMensagemFormViewModelConfig;
import com.ia.core.communication.view.support.CommunicationViewTestSupport;
import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ComponentUtil;
import com.vaadin.flow.component.badge.Badge;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.textfield.TextArea;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Testes dos formulários (FormViews) e de seus view models.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Formulários da view de comunicação")
class CommunicationFormViewsTest extends CommunicationViewTestSupport {

  @Mock
  private MensagemManager mensagemManager;
  @Mock
  private ModeloMensagemManager modeloMensagemManager;
  @Mock
  private GrupoContatoManager grupoContatoManager;
  @Mock
  private ContatoMensagemManager contatoMensagemManager;

  private static MensagemDTO mensagemPreenchida() {
    return MensagemDTO.builder()
        .telefoneDestinatario("+5551999999999")
        .nomeDestinatario("Ana")
        .corpoMensagem("Olá")
        .tipoCanal(TipoCanal.WHATSAPP)
        .statusMensagem(StatusMensagem.PENDENTE)
        .build();
  }

  private static ModeloMensagemDTO modeloPreenchido() {
    return ModeloMensagemDTO.builder()
        .nome("Boas-vindas")
        .descricao("Modelo de boas-vindas")
        .corpoModelo("Olá")
        .tipoCanal(TipoCanal.WHATSAPP)
        .ativo(true)
        .build();
  }

  @Test
  @DisplayName("MensagemFormView constrói os campos e insere variáveis no corpo")
  void mensagemFormView_deveConstruirEInserirVariavel() {
    MensagemFormViewModel viewModel = new MensagemFormViewModel(
        new MensagemFormViewModelConfig(false, mensagemManager, new ProcessadorVariaveis()));
    viewModel.setModel(mensagemPreenchida());

    MensagemFormView view = new MensagemFormView(viewModel, viewFactory);
    addToUI(view);

    assertThat(view.getViewModel()).isSameAs(viewModel);
    assertThat(view.getResponsiveSteps()).isNotEmpty();
    assertThat(view.getHelpTitle()).isNotBlank();
    assertThat(view.getHelpDescription()).isNotBlank();

    TextArea corpo = (TextArea) view.getBinder().getBinding("model.corpoMensagem")
        .orElseThrow().getField();
    VariableSidebarComponent sidebar = (VariableSidebarComponent) findComponents(view,
        VariableSidebarComponent.class).get(0);
    List<String> chaves = chavesDaSidebar(sidebar);
    sidebar.getChildren().map(component -> (Div) component)
        .forEach(container -> ComponentUtil.fireEvent(container, new ClickEvent<>(container)));

    assertThat(corpo.getValue()).isEqualTo("Olá" + String.join("", chaves));
    assertThat(viewModel.getVariaveisDisponiveis()).isNotEmpty();
  }

  @Test
  @DisplayName("MensagemFormViewModel processa variáveis do template")
  void mensagemFormViewModel_deveProcessarVariaveis() {
    MensagemFormViewModel viewModel = new MensagemFormViewModel(
        new MensagemFormViewModelConfig(false, mensagemManager, new ProcessadorVariaveis()));
    viewModel.setModel(MensagemDTO.builder()
        .nomeDestinatario("Ana")
        .build());

    String processado = viewModel.processarVariaveis("Olá {{nome}}");

    assertThat(processado).isEqualTo("Olá Ana");
    assertThat(viewModel.getMensagemManager()).isSameAs(mensagemManager);
    assertThat(viewModel.getConfig().getProcessadorVariaveis())
        .isInstanceOf(ProcessadorVariaveis.class);
  }

  @Test
  @DisplayName("MensagemFormViewModel sem modelo retorna variáveis vazias")
  void mensagemFormViewModel_semModelo_retornaVazio() {
    MensagemFormViewModel viewModel = new MensagemFormViewModel(
        new MensagemFormViewModelConfig(false, mensagemManager, new ProcessadorVariaveis()));

    assertThat(viewModel.getVariaveisDisponiveis()).isEmpty();
  }

  @Test
  @DisplayName("ModeloMensagemFormView constrói os campos e insere variáveis no corpo")
  void modeloMensagemFormView_deveConstruirEInserirVariavel() {
    ModeloMensagemFormViewModel viewModel = new ModeloMensagemFormViewModel(
        new ModeloMensagemFormViewModelConfig(false, modeloMensagemManager));
    viewModel.setModel(modeloPreenchido());

    ModeloMensagemFormView view = new ModeloMensagemFormView(viewModel, viewFactory);
    addToUI(view);

    assertThat(view.getViewModel()).isSameAs(viewModel);
    assertThat(view.getHelpTitle()).isNotBlank();

    TextArea corpo = (TextArea) view.getBinder().getBinding("model.corpoModelo")
        .orElseThrow().getField();
    VariableSidebarComponent sidebar = findComponents(view,
        VariableSidebarComponent.class).get(0);
    List<String> chaves = chavesDaSidebar(sidebar);
    sidebar.getChildren().map(component -> (Div) component)
        .forEach(container -> ComponentUtil.fireEvent(container, new ClickEvent<>(container)));

    assertThat(corpo.getValue()).isEqualTo("Olá" + String.join("", chaves));
    assertThat(viewModel.getVariaveisDisponiveis()).isNotEmpty();
    assertThat(viewModel.getModeloMensagemManager()).isSameAs(modeloMensagemManager);
  }

  @Test
  @DisplayName("ModeloMensagemFormViewModel sem modelo retorna variáveis vazias")
  void modeloMensagemFormViewModel_semModelo_retornaVazio() {
    ModeloMensagemFormViewModel viewModel = new ModeloMensagemFormViewModel(
        new ModeloMensagemFormViewModelConfig(false, modeloMensagemManager));

    assertThat(viewModel.getVariaveisDisponiveis()).isEmpty();
  }

  @Test
  @DisplayName("GrupoContatoFormView constrói os campos")
  void grupoContatoFormView_deveConstruir() {
    GrupoContatoFormViewModel viewModel = new GrupoContatoFormViewModel(
        new GrupoContatoFormViewModelConfig(false, grupoContatoManager));
    viewModel.setModel(GrupoContatoDTO.builder().nome("Grupo").descricao("Desc").ativo(true).build());

    GrupoContatoFormView view = new GrupoContatoFormView(viewModel, viewFactory);
    addToUI(view);

    assertThat(view.getViewModel()).isSameAs(viewModel);
    assertThat(view.getBinder().getBinding("model.nome")).isPresent();
    assertThat(view.getBinder().getBinding("model.descricao")).isPresent();
    assertThat(view.getBinder().getBinding("model.ativo")).isPresent();
    assertThat(viewModel.getGrupoContatoManager()).isSameAs(grupoContatoManager);
  }

  @Test
  @DisplayName("ContatoMensagemFormView constrói os campos")
  void contatoMensagemFormView_deveConstruir() {
    ContatoMensagemFormViewModel viewModel = new ContatoMensagemFormViewModel(
        new ContatoMensagemFormViewModelConfig(false, contatoMensagemManager));
    viewModel.setModel(ContatoMensagemDTO.builder().nome("Maria").telefone("+55")
        .grupoContato(GrupoContatoDTO.builder().nome("Grupo A").build()).build());

    ContatoMensagemFormView view = new ContatoMensagemFormView(viewModel, viewFactory);
    addToUI(view);

    assertThat(view.getViewModel()).isSameAs(viewModel);
    assertThat(view.getBinder().getBinding("model.telefone")).isPresent();
    assertThat(view.getBinder().getBinding("model.nome")).isPresent();
    assertThat(view.getBinder().getBinding("model.grupoContato").orElseThrow()
        .getField().getValue()).isEqualTo("Grupo A");
    assertThat(viewModel.getContatoMensagemManager()).isSameAs(contatoMensagemManager);
  }

  @Test
  @DisplayName("ContatoMensagemFormView tolera contato sem grupo")
  void contatoMensagemFormView_semGrupo_deveConstruir() {
    ContatoMensagemFormViewModel viewModel = new ContatoMensagemFormViewModel(
        new ContatoMensagemFormViewModelConfig(false, contatoMensagemManager));
    viewModel.setModel(ContatoMensagemDTO.builder().nome("Maria").build());

    ContatoMensagemFormView view = new ContatoMensagemFormView(viewModel, viewFactory);
    addToUI(view);

    assertThat(view.getBinder().getBinding("model.grupoContato").orElseThrow()
        .getField().getValue()).isEqualTo("");
  }

  @Test
  @DisplayName("FormViews em modo somente leitura refletem o estado do view model")
  void formView_somenteLeitura_deveRefletir() {
    GrupoContatoFormViewModel viewModel = new GrupoContatoFormViewModel(
        new GrupoContatoFormViewModelConfig(true, grupoContatoManager));
    viewModel.setModel(GrupoContatoDTO.builder().nome("Grupo").build());

    GrupoContatoFormView view = new GrupoContatoFormView(viewModel, viewFactory);
    addToUI(view);

    assertThat(view.isReadOnly()).isTrue();
    assertThat(view.getBinder().getBinding("model.nome").orElseThrow().getField().isReadOnly())
        .isTrue();
  }

  @Test
  @DisplayName("ModeloMensagemFormViewModel expõe o manager da configuração")
  void modeloMensagemFormViewModel_deveExporConfig() {
    when(modeloMensagemManager.getFunctionalityTypeName()).thenReturn("modeloMensagem");
    ModeloMensagemFormViewModel viewModel = new ModeloMensagemFormViewModel(
        new ModeloMensagemFormViewModelConfig(true, modeloMensagemManager));

    assertThat(viewModel.getConfig().isReadOnly()).isTrue();
    assertThat(viewModel.getConfig().getModeloMensagemManager()).isSameAs(modeloMensagemManager);
  }

  /**
   * Lê as chaves exibidas nos badges da sidebar, na ordem em que aparecem.
   *
   * @param sidebar componente da sidebar
   * @return chaves das variáveis exibidas
   */
  private static List<String> chavesDaSidebar(VariableSidebarComponent sidebar) {
    return sidebar.getChildren()
        .map(component -> (Div) component)
        .map(div -> (Badge) div.getChildren().findFirst().orElseThrow())
        .map(Badge::getText)
        .toList();
  }

  /**
   * Localiza componentes de um tipo na árvore do componente informado.
   *
   * @param root raiz da busca
   * @param type tipo desejado
   * @param <T>  tipo do componente
   * @return componentes encontrados
   */
  protected static <T extends Component> List<T> findComponents(Component root, Class<T> type) {
    List<T> found = new ArrayList<>();
    root.getChildren().forEach(child -> {
      if (type.isInstance(child)) {
        found.add(type.cast(child));
      }
      found.addAll(findComponents(child, type));
    });
    return found;
  }
}
