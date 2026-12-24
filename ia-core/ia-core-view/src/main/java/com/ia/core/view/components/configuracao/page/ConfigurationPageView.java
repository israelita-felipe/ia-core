package com.ia.core.view.components.configuracao.page;

import com.ia.core.service.configuracao.dto.ConfiguracaoSistemaDTO;
import com.ia.core.view.components.dialog.factory.ViewFactory;
import com.ia.core.view.components.form.FormView;
import com.ia.core.view.properties.IaTabSheet;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.listbox.ListBox;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Página principal de configurações do sistema.
 * <p>
 * Exibe os módulos com configurações por navegação de abas (até 7 módulos) ou
 * lista lateral (acima de 7, VIW_020 / A-04), com o conteúdo de cada módulo
 * criado sob demanda na primeira seleção (A-11). Segue o padrão MVVM (ADR-008)
 * com CoreConfigurationViewModel.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public abstract class ConfigurationPageView<T extends ConfiguracaoSistemaDTO<?>> extends FormView<ArrayList<T>> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ConfigurationPageView.class);

    /**
     * Rota padrão
     */
    public static final String DEFAULT_ROUTE = "configuracoes";

    /**
     * Número máximo de abas de um nível (VIW_020 / A-04).
     */
    static final int MAX_TABS = 7;

    /**
     * Navegação por abas, usada até {@link #MAX_TABS} módulos.
     */
    private IaTabSheet tabSheet;

    /**
     * Navegação lateral, usada acima de {@link #MAX_TABS} módulos.
     */
    private ListBox<String> moduleNavigation;

    /**
     * Painel da navegação lateral.
     */
    private Div moduleContent;

    /**
     * Módulo selecionado, preservado entre recriações da navegação (A-11).
     */
    private String selectedModule;

    /**
     * View model de cada módulo, criado uma única vez por módulo: o modelo da
     * página precisa de todas as configurações para o salvar, mesmo que a aba
     * nunca seja aberta. Inicializado no {@link #createLayout()}, que roda
     * durante o construtor da classe base.
     */
    private Map<String, ConfigurationTabViewModel<T>> tabViewModels;

    /**
     * Conteúdo já criado de cada módulo (lazy, uma única vez).
     */
    private Map<String, ConfigurationTabView<T>> tabContents;

    /**
     * Construtor padrão.
     *
     * @param viewModel   configuração do view model
     * @param viewFactory fábrica genérica de diálogos
     */
    public ConfigurationPageView(ConfigurationPageViewModel<T> viewModel,
                                 ViewFactory viewFactory) {
        super(viewModel, viewFactory);
    }

    @Override
    public void createLayout() {
        if (tabViewModels == null) {
            tabViewModels = new LinkedHashMap<>();
            tabContents = new LinkedHashMap<>();
        }
        List<String> modulos = new ArrayList<>(getViewModel().getModulosConfiguracao());
        modulos.sort(String.CASE_INSENSITIVE_ORDER);

        for (String modulo : modulos) {
            tabViewModels.computeIfAbsent(modulo,
                name -> getViewModel().createConfigurationTabViewModel(name));
        }

        if (modulos.size() <= MAX_TABS) {
            createTabNavigation(modulos);
        } else {
            createListNavigation(modulos);
        }

        add(new Button($("configuracoes.salvar"), e -> {
            try {
                getViewModel().save();
                getUI().ifPresent(ui -> ui.getPage().reload());
            } catch (Exception ex) {
                handleError(ex);
            }
        }));
    }

    /**
     * Navegação por abas para até {@link #MAX_TABS} módulos, com conteúdo lazy
     * e chave estável por módulo (A-04, A-11).
     *
     * @param modulos módulos disponíveis
     */
    private void createTabNavigation(List<String> modulos) {
        tabSheet = createTabSheet();
        tabSheet.setSizeFull();
        for (String modulo : modulos) {
            createLazyTab(tabSheet, modulo, $(modulo), () -> getTabContent(modulo));
        }
        add(tabSheet, maxColumnSize());
    }

    /**
     * Navegação lateral (lista + painel) usada quando há mais de
     * {@link #MAX_TABS} módulos, substituindo as abas (A-04).
     *
     * @param modulos módulos disponíveis
     */
    private void createListNavigation(List<String> modulos) {
        moduleNavigation = new ListBox<>();
        moduleNavigation.setItems(modulos);
        moduleNavigation.setWidth("16em");
        moduleContent = new Div();
        moduleContent.setSizeFull();
        moduleNavigation.addValueChangeListener(event -> showModule(event.getValue()));

        HorizontalLayout layout = new HorizontalLayout(moduleNavigation,
                                                      moduleContent);
        layout.setWidthFull();
        layout.setPadding(false);
        layout.setMargin(false);
        add(layout, maxColumnSize());

        if (selectedModule != null && modulos.contains(selectedModule)) {
            moduleNavigation.setValue(selectedModule);
        } else {
            moduleNavigation.setValue(modulos.getFirst());
        }
    }

    /**
     * Mostra o conteúdo do módulo selecionado, criando-o na primeira seleção.
     *
     * @param modulo módulo selecionado
     */
    private void showModule(String modulo) {
        if (modulo == null) {
            return;
        }
        selectedModule = modulo;
        moduleContent.removeAll();
        moduleContent.add(getTabContent(modulo));
    }

    /**
     * Conteúdo de um módulo, criado uma única vez.
     *
     * @param modulo módulo
     * @return view de configuração do módulo
     */
    private ConfigurationTabView<T> getTabContent(String modulo) {
        return tabContents.computeIfAbsent(modulo,
            name -> new ConfigurationTabView<>(tabViewModels.get(name),
                                                getViewFactory()));
    }

    @Override
    public String getHelpDescription() {
        return "Página de configurações do sistema. Permite visualizar e editar configurações por módulo.";
    }

    @Override
    public String getHelpTitle() {
        return "Configurações";
    }

    @Override
    public ConfigurationPageViewModel<T> getViewModel() {
        return super.getViewModel().cast();
    }
}
