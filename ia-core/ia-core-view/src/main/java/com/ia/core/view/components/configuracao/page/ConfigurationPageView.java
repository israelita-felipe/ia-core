package com.ia.core.view.components.configuracao.page;

import com.ia.core.service.configuracao.dto.ConfiguracaoSistemaDTO;
import com.ia.core.view.components.dialog.factory.ViewFactory;
import com.ia.core.view.components.form.FormView;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.tabs.TabSheet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Página principal de configurações do sistema.
 * <p>
 * Exibe abas para cada módulo com configurações, organizadas por categoria.
 * Segue o padrão MVVM (ADR-008) com CoreConfigurationViewModel.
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
    protected List<FormLayout.ResponsiveStep> createResponsiveSteps() {
        return Arrays
            .asList(step(ScreenSize.XSM, xsm()));
    }

    @Override
    public void createLayout() {
        TabSheet tabSheet = createTabSheet();
        tabSheet.setSizeFull();

        // Obtém todos os módulos e cria uma aba para cada um
        List<String> modulos = getViewModel().getModulosConfiguracao();

        for (String modulo : modulos) {
            ConfigurationTabView<T> aba = new ConfigurationTabView<>(getViewModel().createConfigurationTabViewModel(modulo), getViewFactory());
            createTab(tabSheet, $(modulo), aba);
        }
        add(tabSheet);
        add(new Button($("configuracoes.salvar"), e -> {
            try {
                getViewModel().save();
                getUI().ifPresent(ui -> ui.getPage().reload());
            } catch (Exception ex) {
                handleError(ex);
            }
        }));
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
