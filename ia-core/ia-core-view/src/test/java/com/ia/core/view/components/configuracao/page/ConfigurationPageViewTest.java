package com.ia.core.view.components.configuracao.page;

import com.ia.core.model.configuracao.ConfiguracaoSistema;
import com.ia.core.model.configuracao.TipoConfiguracao;
import com.ia.core.service.configuracao.dto.ConfiguracaoSistemaDTO;
import com.ia.core.view.CoreVaadinViewBase;
import com.ia.core.view.components.configuracao.ConfigurationManager;
import com.ia.core.view.properties.IaTabSheet;
import com.ia.core.view.usecase.UseCase;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.listbox.ListBox;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.di.Instantiator;
import com.vaadin.flow.i18n.I18NProvider;
import com.vaadin.flow.server.VaadinService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Testes de {@link ConfigurationPageView}: até 7 módulos usa abas com conteúdo
 * sob demanda; acima de 7 usa navegação lateral (VIW_020 / A-04, A-11), sem
 * perder configurações do modelo que o salvar percorre.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("ConfigurationPageView")
class ConfigurationPageViewTest extends CoreVaadinViewBase {

  /**
   * Tradutor de identidade (retorna a própria chave).
   */
  private static final I18NProvider TRANSLATOR = new I18NProvider() {
    @Override
    public List<Locale> getProvidedLocales() {
      return List.of(Locale.ENGLISH);
    }

    @Override
    public String getTranslation(String key, Locale locale, Object... params) {
      return key;
    }
  };

  private ConfigurationManager<ConfiguracaoSistemaDTO<ConfiguracaoSistema>> manager;

  @SuppressWarnings("unchecked")
  @BeforeEach
  void setUpManager() {
    manager = mock(ConfigurationManager.class);
    VaadinService service = mock(VaadinService.class);
    Instantiator instantiator = mock(Instantiator.class);
    when(service.getInstantiator()).thenReturn(instantiator);
    when(instantiator.getI18NProvider()).thenReturn(TRANSLATOR);
    mockedVaadinService.when(VaadinService::getCurrent).thenReturn(service);
  }

  @Test
  @UseCase(id = "UC-085", scenario = "Hierarquia de abas",
    businessRules = {"VIW_020"})
  @DisplayName("até 7 módulos usa abas com chave por módulo e conteúdo lazy")
  void ateSeteModulosUsaAbas() {
    when(manager.getModulosConfiguracao())
        .thenReturn(List.of("security", "quartz"));
    when(manager.getConfiguracoesModulo("security"))
        .thenReturn(List.of(configuracao("security")));
    when(manager.getConfiguracoesModulo("quartz"))
        .thenReturn(List.of(configuracao("quartz")));

    TestConfigurationPageView view = novaPagina();

    var sheets = descendants(view, TabSheet.class);
    assertThat(sheets).hasSize(1);
    IaTabSheet sheet = (IaTabSheet) sheets.get(0);
    assertThat(sheet.getTabCount()).isEqualTo(2);
    // módulos ordenados: quartz antes de security
    assertThat(sheet.getSelectedKey()).contains("quartz");
    // o modelo da página tem todas as configurações, mesmo as de abas não abertas
    assertThat(view.getViewModel().getModel()).hasSize(2);
  }

  @Test
  @UseCase(id = "UC-085", scenario = "Hierarquia de abas",
    businessRules = {"VIW_020"})
  @DisplayName("acima de 7 módulos troca as abas por navegação lateral")
  void acimaDeSeteModulosUsaNavegacaoLateral() {
    List<String> modulos = IntStream.range(0, 8).mapToObj(i -> "modulo" + i)
        .toList();
    when(manager.getModulosConfiguracao()).thenReturn(modulos);
    when(manager.getConfiguracoesModulo(org.mockito.ArgumentMatchers.anyString()))
        .thenReturn(List.of());

    TestConfigurationPageView view = novaPagina();

    assertThat(descendants(view, TabSheet.class)).isEmpty();
    assertThat(descendants(view, ListBox.class)).hasSize(1);
    assertThat(view.getViewModel().getModel()).isEmpty();
  }

  /**
   * @return a página de configuração de teste adicionada à UI
   */
  private TestConfigurationPageView novaPagina() {
    TestConfigurationPageView view = new TestConfigurationPageView(
        new TestConfigurationPageViewModel(manager));
    addToUI(view);
    return view;
  }

  /**
   * @param modulo módulo da configuração
   * @return configuração booleana de teste
   */
  private ConfiguracaoSistemaDTO<ConfiguracaoSistema> configuracao(String modulo) {
    return ConfiguracaoSistemaDTO.<ConfiguracaoSistema>builder()
        .chave(modulo + ".chave")
        .valor("true")
        .modulo(modulo)
        .categoria("Geral")
        .tipo(TipoConfiguracao.BOOLEAN)
        .build();
  }

  /**
   * Coleta todos os descendentes de um tipo na árvore de componentes.
   *
   * @param root raiz da busca
   * @param type tipo procurado
   * @param <C>  tipo do componente
   * @return descendentes encontrados
   */
  private static <C extends Component> List<C> descendants(Component root,
                                                           Class<C> type) {
    List<C> result = new ArrayList<>();
    if (type.isInstance(root)) {
      result.add(type.cast(root));
    }
    root.getChildren().forEach(child -> result.addAll(descendants(child, type)));
    return result;
  }

  /**
   * Página concreta mínima de configuração.
   */
  private static class TestConfigurationPageView
      extends ConfigurationPageView<ConfiguracaoSistemaDTO<ConfiguracaoSistema>> {

    private static final long serialVersionUID = 1L;

    TestConfigurationPageView(
        ConfigurationPageViewModel<ConfiguracaoSistemaDTO<ConfiguracaoSistema>> viewModel) {
      super(viewModel, null);
    }
  }

  /**
   * View model concreto mínimo de configuração.
   */
  private static class TestConfigurationPageViewModel
      extends ConfigurationPageViewModel<ConfiguracaoSistemaDTO<ConfiguracaoSistema>> {

    private static final long serialVersionUID = 1L;

    TestConfigurationPageViewModel(
        ConfigurationManager<ConfiguracaoSistemaDTO<ConfiguracaoSistema>> manager) {
      super(new ConfigurationPageViewModelConfig<>(false, manager));
    }
  }
}
