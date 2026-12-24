package com.ia.core.view.components.form;

import com.ia.core.service.translator.CoreApplicationTranslator;
import com.ia.core.view.components.dialog.factory.ViewFactory;
import com.ia.core.view.components.form.viewModel.IFormViewModel;
import com.ia.core.view.components.properties.HasColorPickerCreator;
import com.ia.core.view.components.properties.HasHelp;
import com.ia.core.view.theme.DesignSystemApplier;
import com.ia.core.view.help.HelpOnlineComponent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasComponents;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.customfield.CustomField;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.formlayout.FormLayout.ResponsiveStep;
import com.vaadin.flow.component.orderedlayout.ThemableLayout;
import com.vaadin.flow.data.binder.Binder;

import java.io.Serializable;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Implementação padrão de um formulário
 *
 * @param <T> Tipo do objeto do formulário
 * @author Israel Araújo
 */
@Tag("form-view")
public abstract class FormView<T extends Serializable>
    extends CustomField<T>
    implements IFormView<T>,
    com.ia.core.view.components.properties.HasDateTimeCreator,
    HasColorPickerCreator, ThemableLayout, HasHelp {
    /**
     * Serial UID
     */
    private static final long serialVersionUID = -4513191796912403800L;

    /**
     * Layout principal
     */
    private FormLayout layout = createFormLayout();
    /**
     * Binder
     */
    @SuppressWarnings("rawtypes")
    private Binder binder;
    /**
     * Fábrica genérica de visualização que encapsula todas as dialog factories
     */
    protected final ViewFactory viewFactory;

    /**
     * Construtor padrão.
     *
     * @param viewModel   {@link IFormViewModel}
     * @param viewFactory fábrica genérica de diálogos
     */
    public FormView(IFormViewModel<T> viewModel,
                    ViewFactory viewFactory) {
        this.binder = createBinder(viewModel);
        setId(createId());
        this.viewFactory = viewFactory;
        super.add(new HelpOnlineComponent(this, viewFactory != null ? viewFactory.help() : null));
        super.add(layout);
        setSizeFull();
        // Aplica design system (MD3 / Lumo) ao formulário sem alterar a estrutura existente
        DesignSystemApplier.applyToForm(this);
        DesignSystemApplier.applyToForm(layout);
        createLayout();
        viewModel.addPropertyChangeListener(onChange -> {
            refreshFields();
        });
        refreshFields();
    }

    /**
     * Retorna a fábrica genérica de visualização.
     *
     * @return {@link ViewFactory}
     */
    protected ViewFactory getViewFactory() {
        return viewFactory;
    }

    @Override
    public void add(Component... components) {
        add(this.layout, components);
    }

    /**
     * Adiciona o componente no {@link #layout} com o colspan indicado
     *
     * @param component {@link Component} a ser adicionado
     * @param colspan   colspan desejado
     */
    public void add(Component component, int colspan) {
        add(this.layout, component, colspan);
    }

    /**
     * Adiciona o componente no {@link #layout} com o colspan indicado
     *
     * @param container {@link FormLayout} container onde será adicionado
     * @param component {@link Component} a ser adicionado
     * @param colspan   colspan desejado
     */
    public void add(FormLayout container, Component component, int colspan) {
        container.add(component, colspan);
    }

    /**
     * Adiciona os componentes no {@link HasComponents} de container
     *
     * @param container  {@link HasComponents}
     * @param components Componentes a serem adicionados no container
     */
    public void add(HasComponents container, Component... components) {
        container.add(components);
    }

    /**
     * Cria o binder do view model.
     * <p>
     * O bean do binder é o view model e a propriedade {@code model} é
     * genérica (tipo apagado em execução), por isso o
     * {@link com.vaadin.flow.data.binder.BeanValidationBinder} padrão não
     * enxerga as anotações do DTO. O {@link FormModelBinder} resolve o tipo do
     * modelo e aplica {@code asRequired}/{@link jakarta.validation.Validator}
     * por binding.
     *
     * @param viewModel {@link IFormViewModel}
     * @return {@link Binder}
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    protected Binder<?> createBinder(IFormViewModel<T> viewModel) {
        var type = viewModel.getClass();
        Binder binder = new FormModelBinder(type);
        binder.setBean(viewModel);
        binder.setReadOnly(viewModel.isReadOnly());
        return binder;
    }

    /**
     * @return {@link FormLayout} que será utilizado para composição deste
     * componente
     */
    protected FormLayout createFormLayout() {
        FormLayout formLayout = new FormLayout();
        formLayout.setResponsiveSteps(createResponsiveSteps());
        formLayout.setSizeFull();
        return formLayout;
    }

    /**
     * Cria o layout principal
     */
    public void createLayout() {
    }

    /**
     * Passos responsivos do formulário: 1/2/4/6/6 colunas.
     * <p>
     * O {@link FormLayout} mede a largura do próprio formulário (não a
     * viewport), então os passos respondem ao contêiner em que a view está
     * embutida (aba, diálogo, editor) - o comportamento de container query
     * exigido por B-05/D-17.
     *
     * @return coleção de {@link ResponsiveStep} baseados no tamanho da tela.
     */
    protected List<ResponsiveStep> createResponsiveSteps() {
        return Arrays
            .asList(step(ScreenSize.XSM, xsm()), step(ScreenSize.SM, sm()),
                step(ScreenSize.MD, md()), step(ScreenSize.LG, lg()),
                step(ScreenSize.XLG, xlg()));
    }

    @Override
    protected T generateModelValue() {
        return getViewModel().getModel();
    }

    @SuppressWarnings("unchecked")
    @Override
    public Binder<IFormViewModel<T>> getBinder() {
        return this.binder;
    }

    @Override
    public Locale getLocale() {
        return super.getLocale();
    }

    /**
     * Get the list of {@link ResponsiveStep}s used to configure this layout.
     *
     * @return the list of {@link ResponsiveStep}s used to configure this layout
     * @see ResponsiveStep
     */
    public List<ResponsiveStep> getResponsiveSteps() {
        return this.layout.getResponsiveSteps();
    }

    /**
     * @return quantidade de colunas para tamanho largo
     */
    protected int lg() {
        return 6;
    }

    /**
     * @return quantidade de colunas para tamanho médio
     */
    protected int md() {
        return 4;
    }

    @Override
    public void refreshFields() {
        var readOnly = getViewModel().isReadOnly();
        setReadOnly(readOnly);
        var binder = getBinder();
        binder.setReadOnly(readOnly);
        binder.refreshFields();
    }

    @Override
    public void remove(Component... components) {
        this.layout.remove(components);
    }

    @Override
    protected void setPresentationValue(T newPresentationValue) {
        getViewModel().setModel(newPresentationValue);
    }

    /**
     * @return quantidade de colunas para tamanho pequeno
     */
    protected int sm() {
        return 2;
    }

    /**
     * @return quantidade de colunas para tamanho extra largo
     */
    protected int xlg() {
        return 6;
    }

    /**
     * @return quantidade de colunas para tamanho extra pequeno
     */
    protected int xsm() {
        return 1;
    }

    @Override
    public String getModelPrefix() {
        return getViewModel().getModelPrefix();
    }

    @Override
    public String getHelpTitle() {
        return $(CoreApplicationTranslator.VIEW.FORM_EDITING, $(getViewModel().getModel().getClass()));
    }

    @Override
    public String getHelpDescription() {
        return $(CoreApplicationTranslator.VIEW.FORM_EDITING_DESCRIPTION,
            $(getViewModel().getModel().getClass()));
    }

    @Override
    public boolean isReadOnly() {
        return getViewModel().isReadOnly();
    }
}
