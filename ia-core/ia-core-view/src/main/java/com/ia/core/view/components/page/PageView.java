package com.ia.core.view.components.page;

import com.ia.core.model.filter.FieldType;
import com.ia.core.report.AbstractJasperReport.ExportType;
import com.ia.core.service.dto.filter.FilterProperty;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.translator.CoreApplicationTranslator;
import com.ia.core.view.components.IViewModel;
import com.ia.core.view.components.dialog.factory.ViewFactory;
import com.ia.core.view.components.editor.formEditor.FormEditorView;
import com.ia.core.view.components.editor.formEditor.IFormEditorView;
import com.ia.core.view.components.editor.formEditor.viewModel.IFormEditorViewModel;
import com.ia.core.view.components.editor.viewModel.IEditorViewModel.EditorAction;
import com.ia.core.view.components.filter.ISearchRequestView;
import com.ia.core.view.components.filter.SearchRequestView;
import com.ia.core.view.components.filter.viewModel.ISearchRequestViewModel;
import com.ia.core.view.components.form.IFormView;
import com.ia.core.view.components.form.viewModel.IFormViewModel;
import com.ia.core.view.components.list.IListView;
import com.ia.core.view.components.list.ListView;
import com.ia.core.view.components.page.viewModel.IPageViewModel;
import com.ia.core.view.components.page.viewModel.IPageViewModel.PageAction;
import com.ia.core.view.components.properties.HasHelp;
import com.ia.core.view.theme.DesignSystemApplier;
import com.ia.core.view.help.HelpOnlineComponent;
import com.ia.core.view.properties.HasTabSheetCreator;
import com.ia.core.view.properties.IaTabSheet;
import com.ia.core.view.utils.DataProviderFactory;
import com.ia.core.view.utils.Size;
import com.ia.core.view.utils.ViewSizeTokens;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasComponents;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.data.converter.Converter;
import com.vaadin.flow.data.provider.ConfigurableFilterDataProvider;
import com.vaadin.flow.data.provider.DataProvider;
import lombok.Getter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Abstração de uma página padrão
 *
 * @param <T> Tipo do dado da page
 * @author Israel Araújo
 */
public abstract class PageView<T extends Serializable>
    extends VerticalLayout
    implements IPageView<T>, HasTabSheetCreator, HasHelp {
    /**
     * Serial UID
     */
    private static final long serialVersionUID = -777141442460268806L;

    /**
     * Classe CSS da barra de ações simples usada quando a toolbar de abas é
     * desativada (página embutida em outra jornada).
     */
    public static final String INLINE_ACTION_BAR_CSS_CLASS = "ia-inline-actions";

    /**
     * {@link IPageViewModel} da view
     */
    @Getter
    private IPageViewModel<T> viewModel;

    /**
     * Fábrica genérica de visualização que encapsula as dialog factories
     */
    protected final ViewFactory viewFactory;

    /**
     * Mapa de botão x ação
     */
    private Map<PageAction<T>, Button> actionButtonsMap = new LinkedHashMap<>();

    /**
     * Mapa de grupos da barra de tarefas
     */
    private Map<String, HasComponents> tabGroupsMap = new LinkedHashMap<>();

    /**
     * Barra de tarefas
     */
    private TabSheet tabBar;

    /**
     * Barra de ações simples usada quando a toolbar de abas é desativada em
     * páginas embutidas em outra jornada (A-03).
     */
    private HorizontalLayout inlineActionBar;

    /**
     * Barra de pesquisa
     */
    @Getter
    private ISearchRequestView search;

    /**
     * Lista de dados
     */
    @Getter
    private IListView<T> listView;

    /**
     * Editor da página
     */
    @Getter
    private IFormEditorView<T> editorView;

    /**
     * Construtor padrão
     *
     * @param viewModel  {@link IPageViewModel}
     * @param viewFactory fábrica genérica de diálogos
     */
    public PageView(IPageViewModel<T> viewModel,
                    ViewFactory viewFactory) {
        setId(createId());
        this.viewModel = viewModel;
        this.viewFactory = viewFactory;
        this.createLayout();
        this.refreshButtons();
    }

    @Override
    public void addAction(PageAction<T> action) {
        Button button = createActionButton(action);
        actionButtonsMap.put(action, button);
    }

    @Override
    public void addActions(Collection<PageAction<T>> actions) {
        actions.forEach(this::addAction);
    }

    /**
     * @param object objeto a ser excluído
     * @return se o objeto pode ser excluído
     */
    protected boolean canDelete(T object) {
        var vm = getViewModel();
        return vm != null && vm.canDelete(object);
    }

    /**
     * @param object objeto a ser copiado
     * @return se o objeto pode ser copiado
     */
    protected boolean canCopy(T object) {
        var vm = getViewModel();
        return vm != null && vm.canCopy(object);
    }

    @Override
    public void afterCopy(T item) {
        IPageView.super.afterCopy(item);
    }

    /**
     * @param object objeto editado
     * @return se o objeto pode ser editado
     */
    protected boolean canEdit(T object) {
        var vm = getViewModel();
        return vm != null && vm.canEdit(object);
    }

    /**
     * @return se é possível inserir
     */
    protected boolean canInsert() {
        var vm = getViewModel();
        return vm != null && vm.canInsert();
    }

    /**
     * @param object Objeto a ser salvo
     * @return se é possível salvar o objeto
     */
    protected boolean canSave(T object) {
        var vm = getViewModel();
        return vm != null && vm.canSave(object);
    }

    /**
     * @param object Objeto a ser visualizado
     * @return se o objeto pode ser visualizado
     */
    protected boolean canView(T object) {
        var vm = getViewModel();
        return vm != null && vm.canView(object);
    }

    /**
     * @return se o objeto pode ser visualizado
     */
    protected boolean canPrint() {
        var vm = getViewModel();
        return vm != null && vm.canPrint();
    }

    @Override
    public T createAction() {
        if (getViewModel() == null) {
            handleError(new IllegalStateException("View model não disponível"));
            return null;
        }
        try {
            var editorViewModel = getViewModel().create();
            var newObject = editorViewModel.getModel();
            this.editorView = createEditorView(editorViewModel);
            this.editorView.setHeaderTitle($(newObject.getClass()));
            this.editorView.setSize(getEditorWidth(), getEditorHeight());
            return newObject;
        } catch (Exception e) {
            handleError(e);
            return null;
        }
    }

    @Override
    public void copyAction(T object) {
        if (getViewModel() == null) {
            handleError(new IllegalStateException("View model não disponível"));
            return;
        }
        try {
            var editorViewModel = getViewModel().copy(object);
            var newObject = editorViewModel.getModel();
            this.editorView = createEditorView(editorViewModel);
            this.editorView.setHeaderTitle($(newObject.getClass()));
            this.editorView.setSize(getEditorWidth(), getEditorHeight());
        } catch (Exception e) {
            handleError(e);
        }
    }

    /**
     * Cria um botão de ação dado uma {@link PageAction}
     *
     * @param action {@link PageAction} que executará a ação
     * @return {@link Button}
     */
    public Button createActionButton(PageAction<T> action) {
        Button actionButton = new Button(action.getLabel(),
            action.getIcon().create(), click -> {
            executePageAction(action);
        });
        // WCAG 4.1.2: botão somente com ícone precisa de nome acessível. O
        // tooltip não conta como nome; o label/descrição da ação é o nome.
        String accessibleName = getActionAccessibleName(action);
        if (actionButton.getText() == null || actionButton.getText().isBlank()) {
            actionButton.getElement().setAttribute("aria-label", accessibleName);
        }
        actionButton.setTooltipText(accessibleName);
        actionButton.addClassName("m-2xs");

        // Adiciona help ao botão se disponível
        if (action.getHelpDescription() != null) {
            setHelp(actionButton, action.getHelpDescription());
        }

        return actionButton;
    }

    /**
     * Nome acessível de um botão de ação: o label da ação, a descrição de
     * ajuda ou o rótulo padrão de ação.
     *
     * @param action ação da página
     * @return nome acessível não vazio
     */
    private String getActionAccessibleName(PageAction<T> action) {
        if (action.getLabel() != null && !action.getLabel().isBlank()) {
            return action.getLabel();
        }
        if (action.getHelpDescription() != null
            && !action.getHelpDescription().isBlank()) {
            return action.getHelpDescription();
        }
        return $(CoreApplicationTranslator.ACTION.DEFAULT_ACTION);
    }

    @Override
    public TabSheet createToolBar() {
        this.tabBar = createToolBarTabSheet();
        this.tabBar.setWidthFull();
        this.actionButtonsMap.entrySet().forEach(entry -> {
            String group = entry.getKey().getGroup();
            Button button = entry.getValue();
            addPageButton(group, button);
        });
        return this.tabBar;
    }

    /**
     * Cria um componente na toolbar
     *
     * @param group     grupo onde deve ser criado
     * @param component componente que deve ser adicionado
     */
    public void addToolBarComponent(String group, Component component) {
        IaTabSheet.requireActionContent(component);
        if (tabBar == null) {
            if (inlineActionBar != null) {
                inlineActionBar.add(component);
            }
            return;
        }
        HasComponents hasComponent = this.tabGroupsMap.get(group);
        if (hasComponent == null) {
            hasComponent = new FlexLayout();
            this.tabGroupsMap.put(group, hasComponent);
            createTab(tabBar, $(group), (Component) hasComponent);
        }
        hasComponent.add(component);
    }

    /**
     * Adiciona o botão na barra de tarefas
     *
     * @param group  grupo onde deve ser adicionado
     * @param button {@link Button} criado
     */
    public void addPageButton(String group, Button button) {
        addToolBarComponent(group, button);
    }

    /**
     * Cria a barra de botões no {@link VerticalLayout}
     *
     * @param dataWrapper {@link VerticalLayout} wrapper da aplicação
     */
    public void createButtonsBar(VerticalLayout dataWrapper) {
        if (isTabToolBarEnabled()) {
            dataWrapper.add(createToolBar());
        } else {
            dataWrapper.add(createInlineActionBar());
        }
    }

    /**
     * Indica se a toolbar de ações é exibida como {@link TabSheet}.
     *
     * <p>Uma página embutida em outra jornada (aba de formulário, seção de
     * diálogo) desativa a toolbar de abas: a jornada já tem a toolbar da página
     * externa e duas violam a unicidade (VIW_020 / A-03). As ações continuam
     * disponíveis na barra simples de {@link #createInlineActionBar()}.
     *
     * @return {@code true} por padrão
     */
    protected boolean isTabToolBarEnabled() {
        return true;
    }

    /**
     * Cria a barra de ações simples para páginas embutidas: os mesmos botões da
     * toolbar, em um {@link HorizontalLayout}, sem uma segunda {@link TabSheet}
     * (VIW_020 / A-03).
     *
     * @return barra de ações
     */
    protected HorizontalLayout createInlineActionBar() {
        HorizontalLayout bar = new HorizontalLayout();
        bar.addClassName(INLINE_ACTION_BAR_CSS_CLASS);
        bar.setPadding(false);
        bar.setMargin(false);
        bar.setSpacing(true);
        actionButtonsMap.values().forEach(bar::add);
        this.inlineActionBar = bar;
        return bar;
    }

    @Override
    public DataProvider<T, ?> createDataProvider() {
        if (viewModel == null) {
            throw new IllegalStateException("View model não disponível");
        }
        DataProvider<T, SearchRequestDTO> dataProvider = DataProviderFactory
            .createDataProviderFromManager(viewModel.getService());
        ConfigurableFilterDataProvider<T, Void, SearchRequestDTO> configurableFilter = dataProvider
            .withConfigurableFilter();
        configurableFilter
            .setFilter(viewModel.getSearchRequestViewModel().getModel());
        return configurableFilter;
    }

    /**
     * @return {@link VerticalLayout} contendo o wrapper da página
     */
    protected VerticalLayout createDataWrapper() {
        VerticalLayout dataWrapper = new VerticalLayout();
        dataWrapper.setPadding(false);
        createButtonsBar(dataWrapper);
        createListView(dataWrapper);
        return dataWrapper;
    }

    /**
     * Wrapper principal do página
     *
     * @param wrapper {@link HorizontalLayout}
     */
    protected void createDataWrapper(HorizontalLayout wrapper) {
        VerticalLayout dataWrapper = createDataWrapper();
        dataWrapper.setSizeFull();
        wrapper.add(dataWrapper);
    }

    /**
     * Cria as {@link EditorAction} do editor da página
     *
     * @return {@link Collection} de {@link EditorAction} da página
     */
    public Collection<EditorAction<T>> createDefaultEditorActions() {
        return Arrays.asList(createSaveAction());
    }

    @Override
    public Collection<PageAction<T>> createDefaultPageActions() {
        Collection<PageAction<T>> actions = new ArrayList<>();
        if (isNewButtonVisible()) {
            actions.add(createNewAction());
        }
        if (isEditButtonVisible()) {
            actions.add(createEditAction());
        }
        if (isCopyButtonVisible()) {
            actions.add(createCopyAction());
        }
        if (isViewButtonVisible()) {
            actions.add(createViewAction());
        }
        if (isDeleteButtonVisible()) {
            actions.add(createDeleteAction());
        }
        if (isPrintButtonVisible()) {
            actions.add(createPrintAction());
        }
        if (isFilterButtonVisible()) {
            actions.add(createFilterAction());
        }
        return actions;
    }

    /**
     * @return {@link PageAction} do botão de exclusão
     */
    public PageAction<T> createDeleteAction() {
        return PageAction.<T>builder().icon(VaadinIcon.TRASH)
            .enableFunction(this::canDelete).action(this::delete)
            .helpDescription($(CoreApplicationTranslator.HELP.PAGE_DELETE, $(getViewModelType())))
            .build();
    }

    /**
     * @return {@link PageAction} do botão editar
     */
    public PageAction<T> createEditAction() {
        return PageAction.<T>builder().icon(VaadinIcon.PENCIL)
            .enableFunction(this::canEdit).action(this::edit)
            .helpDescription($(CoreApplicationTranslator.HELP.PAGE_EDIT, $(getViewModelType())))
            .build();
    }

    /**
     * @return {@link PageAction} do botão copiar
     */
    public PageAction<T> createCopyAction() {
        return PageAction.<T>builder().icon(VaadinIcon.COPY)
            .enableFunction(this::canCopy).action(this::copy)
            .helpDescription($(CoreApplicationTranslator.HELP.PAGE_COPY, $(getViewModelType())))
            .build();
    }

    @Override
    public IFormEditorView<T> createEditorView(IFormEditorViewModel<T> editorViewModel) {
        FormEditorView<T> editorView = new FormEditorView<>(editorViewModel, viewFactory) {

            @Override
            public IFormView<T> createContentView(IViewModel<T> viewModel) {
                return createFormView((IFormViewModel<T>) viewModel);
            }

            @Override
            public Collection<EditorAction<T>> createDefaultEditorActions() {
                Collection<EditorAction<T>> actions = new ArrayList<>(PageView.this
                    .createDefaultEditorActions());
                actions.addAll(super.createDefaultEditorActions());
                return actions;
            }
        };
        editorView.addClosedListener(onClose -> {
            refreshAll();
        });
        editorView.show();
        return editorView;
    }

    /**
     * Cria o filtro no wrapper
     *
     * @param wrapper {@link HorizontalLayout}
     */
    protected void createFilter(HorizontalLayout wrapper) {
        var vm = getViewModel();
        if (vm == null) {
            handleError(new IllegalStateException("View model não disponível"));
            return;
        }
        search = createFilter(vm.getSearchRequestViewModel());
        search.setVisible(false);
        wrapper.add((Component) search);
    }

    @Override
    public ISearchRequestView createFilter(ISearchRequestViewModel searchViewModel) {
        return new SearchRequestView(searchViewModel) {
            /** UUID */
            private static final long serialVersionUID = 1279579319204324063L;

            @Override
            public void search() {
                try {
                    super.search();
                    listView.deselectAll();
                    listView.refreshAll();
                    refreshButtons();
                } catch (Exception e) {
                    handleError(e);
                }
            }

            @Override
            public HasValue<?, ?> createFilterRequestValorField(HasValue<?, ?> field,
                                                                FilterProperty key,
                                                                String label,
                                                                FieldType type) {
                return PageView.this.createFilterRequestValorField(field, key,
                    label, type);
            }

            @Override
            protected Converter<?, ?> createFilterRequestValorFilterConverter(Converter<?, ?> valorFieldConverter,
                                                                              FilterProperty key) {
                return PageView.this
                    .createFilterRequestValorFilterConverter(super.createFilterRequestValorFilterConverter(valorFieldConverter,
                            key),
                        key);
            }
        };
    }

    /**
     * Cria o conversor para o campo de valor do filtro
     *
     * @param filterRequestValorFilterConverter conversor do tipo para o modelo
     *                                          (GERALMENTE UTILIZADO PARA
     *                                          CONVERTER ENTIDADES PARA ID)
     * @param key                               chave do campo
     * @return {@link Converter}
     */
    public Converter<?, ?> createFilterRequestValorFilterConverter(Converter<?, ?> filterRequestValorFilterConverter,
                                                                   FilterProperty key) {
        return filterRequestValorFilterConverter;
    }

    /**
     * Cria o campo de valor do filtro
     *
     * @param field campo criado por padrão
     * @param key   {@link FilterProperty}
     * @param label etiqueta do campo
     * @param type  tipo do campo
     * @return {@link HasValue} para edição do valor
     */
    public HasValue<?, ?> createFilterRequestValorField(HasValue<?, ?> field,
                                                        FilterProperty key,
                                                        String label,
                                                        FieldType type) {
        return field;
    }

    /**
     * @return {@link PageAction} do botão filtrar
     */
    public PageAction<T> createFilterAction() {
        return PageAction.<T>builder().icon(VaadinIcon.FILTER)
            .enableFunction(object -> true)
            .group(CoreApplicationTranslator.FILTER).action(this::showFilter)
            .helpDescription($(CoreApplicationTranslator.HELP.PAGE_FILTER))
            .build();
    }

    /**
     * Criação do layout principal
     */
    protected void createLayout() {
        setSizeFull();
        // Aplica design system (MD3 / Lumo) à página sem alterar a estrutura existente
        DesignSystemApplier.applyToPage(this);
        addActions(createDefaultPageActions());
        HorizontalLayout wrapper = new HorizontalLayout();
        DesignSystemApplier.applyToPage(wrapper);
        createDataWrapper(wrapper);
        createFilter(wrapper);
        wrapper.setPadding(false);
        wrapper.setMargin(false);
        wrapper.setSizeFull();
        add(new HelpOnlineComponent(this, viewFactory != null ? viewFactory.help() : null));
        add(wrapper);
    }

    /**
     * Cria a lista de dados no wrapper da aplicação
     *
     * @param dataWrapper {@link VerticalLayout} wrapper da aplicação
     */
    public void createListView(VerticalLayout dataWrapper) {
        var vm = getViewModel();
        if (vm == null) {
            handleError(new IllegalStateException("View model não disponível"));
            return;
        }
        listView = createListView(vm.getListViewModel());
        listView.addItemClickListener(click -> {
            refreshButtons();
            vm.setSelected(click.getItem());
        });
        listView.setDataProvider(createDataProvider());
        dataWrapper.add(listView.cast(Component.class));
    }

    /**
     * @return {@link PageAction} do botão novo/criar
     */
    public PageAction<T> createNewAction() {
        return PageAction.<T>builder().icon(VaadinIcon.PLUS_CIRCLE)
            .enableFunction(object -> canInsert()).action(this::create)
            .helpDescription($(CoreApplicationTranslator.HELP.PAGE_NEW, $(getViewModelType())))
            .build();
    }

    /**
     * @return {@link EditorAction} com a ação de salvar
     */
    public EditorAction<T> createSaveAction() {
        return EditorAction.<T>builder().icon(VaadinIcon.CHECK)
            .label($(CoreApplicationTranslator.ACTION.SAVE)).enableFunction(this::canSave).action(this::save)
            .build();
    }

    /**
     * @return {@link PageAction} do botão visualizar
     */
    public PageAction<T> createViewAction() {
        return PageAction.<T>builder().icon(VaadinIcon.EYE)
            .enableFunction(this::canView).action(this::view)
            .helpDescription($(CoreApplicationTranslator.HELP.PAGE_VIEW, $(getViewModelType())))
            .build();
    }

    /**
     * @return {@link PageAction} do botão visualizar
     */
    public PageAction<T> createPrintAction() {
        return PageAction.<T>builder().icon(VaadinIcon.PRINT)
            .group(CoreApplicationTranslator.REPORTS)
            .enableFunction(object -> canPrint()).action(this::print)
            .helpDescription($(CoreApplicationTranslator.HELP.PAGE_PRINT, $(getViewModelType())))
            .build();
    }

    /**
     * Deleta o item selecionado
     */
    protected void delete() {
        var vm = getViewModel();
        if (vm == null) {
            handleError(new IllegalStateException("View model não disponível"));
            return;
        }
        var item = vm.getSelected();
        delete(item);
    }

    @Override
    public void deleteAction(T item) {
        var vm = getViewModel();
        if (vm == null) {
            handleError(new IllegalStateException("View model não disponível"));
            return;
        }
        confirm(() -> {
            try {
                vm.delete(item);
                vm.setSelected(null);
                showSucessMessage($(CoreApplicationTranslator.MESSAGE.DELETE_SUCCESS));
            } catch (Exception e) {
                handleError(e);
            } finally {
                this.listView.refreshAll();
            }
        }, $(CoreApplicationTranslator.ACTION.DELETE), $(CoreApplicationTranslator.MESSAGE.CONFIRM_DELETE));
    }

    /**
     * Edita o item selecionado
     */
    protected void edit() {
        var vm = getViewModel();
        if (vm == null) {
            handleError(new IllegalStateException("View model não disponível"));
            return;
        }
        T object = vm.getSelected();
        edit(object);
    }

    /**
     * Copia o item selecionado
     */
    protected void copy() {
        var vm = getViewModel();
        if (vm == null) {
            handleError(new IllegalStateException("View model não disponível"));
            return;
        }
        T object = vm.getSelected();
        copy(object);
    }

    /**
     * Ação de editar
     *
     * @param object objeto a ser editado
     */
    @Override
    public void editAction(T object) {
        var vm = getViewModel();
        if (vm == null) {
            handleError(new IllegalStateException("View model não disponível"));
            return;
        }
        try {
            IFormEditorViewModel<T> editorViewModel = vm.edit(object);
            this.editorView = createEditorView(editorViewModel);
            this.editorView.setHeaderTitle($(object.getClass()));
            this.editorView.setSize(getEditorWidth(), getEditorHeight());
        } catch (Exception e) {
            handleError(e);
        }
    }

    /**
     * Tamanho da altura do editor
     *
     * @return tamanho do token {@code --ia-size-editor-height}
     */
    protected Size getEditorHeight() {
        return ViewSizeTokens.editorHeight();
    }

    /**
     * Tamanho da largura do editor
     *
     * @return tamanho do token {@code --ia-size-editor-width}
     */
    protected Size getEditorWidth() {
        return ViewSizeTokens.editorWidth();
    }

    /**
     * Largura do editor com limite de viewport ({@code min(800px, 95vw)}).
     *
     * @return expressão CSS de largura responsiva
     */
    protected String getEditorWidthCss() {
        return ViewSizeTokens.editorWidthCss();
    }

    /**
     * Altura do editor com limite de viewport ({@code min(600px, 85vh)}).
     *
     * @return expressão CSS de altura responsiva
     */
    protected String getEditorHeightCss() {
        return ViewSizeTokens.editorHeightCss();
    }

    /**
     * Retorna o tipo do dado do view model, ou {@link Object} se o view model for null.
     *
     * @return tipo do dado ou {@link Object}
     */
    protected Class<T> getViewModelType() {
        var vm = getViewModel();
        if (vm == null) {
            throw new IllegalStateException("View model não disponível");
        }
        return vm.getType();
    }

    @Override
    public Locale getLocale() {
        return super.getLocale();
    }

    @Override
    public void handleError(Exception ex) {
        viewFactory.exception().show(ex);
    }

    @Override
    public void confirm(Runnable action, String title, String message) {
        viewFactory.confirm().show(action, title, message);
    }

    /**
     * @return se o botão de exclusão deverá ser exibido
     */
    @Override
    public boolean isDeleteButtonVisible() {
        var vm = getViewModel();
        return vm != null && !vm.isReadOnly();
    }

    /**
     * @return se o botão de editar deverá ser exibido
     */
    @Override
    public boolean isEditButtonVisible() {
        var vm = getViewModel();
        return vm != null && !vm.isReadOnly();
    }

    @Override
    public boolean isCopyButtonVisible() {
        var vm = getViewModel();
        return vm != null && !vm.isReadOnly();
    }

    /**
     * @return se o botão de filtro deverá ser exibido
     */
    public boolean isFilterButtonVisible() {
        return true;
    }

    /**
     * Se o botão de impressão deve ser exibido
     *
     * @return <code>true</code> por padrão.
     */
    public boolean isPrintButtonVisible() {
        return true;
    }

    /**
     * @return se o botão de novo/criar deverá ser exibido
     */
    @Override
    public boolean isNewButtonVisible() {
        var vm = getViewModel();
        return vm != null && !vm.isReadOnly();
    }

    /**
     * @return se o botão de visualização deverá ser exibido
     */
    @Override
    public boolean isViewButtonVisible() {
        return true;
    }

    @Override
    public boolean refreshAction(PageAction<T> action) {
        if (this.listView == null) {
            return false;
        }
        return action.getEnableFunction()
            .apply(this.listView.getSelectedItem());
    }

    /**
     * Atualiza o botão
     *
     * @param action {@link PageAction} a ser atualizada
     * @param button {@link Button} relativo a ação
     */
    public void refreshButton(PageAction<T> action, Button button) {
        boolean status = refreshAction(action);
        button.setEnabled(status);
    }

    @Override
    public void refreshButtons() {
        actionButtonsMap.entrySet().forEach(entry -> {
            refreshButton(entry.getKey(), entry.getValue());
        });
    }

    @Override
    public void saveAction(T object) {
        var vm = getViewModel();
        if (vm == null) {
            handleError(new IllegalStateException("View model não disponível"));
            return;
        }
        try {
            T salvo = null;
            T selected = vm.getSelected();
            if (selected == null) {
                salvo = vm.save(object);
            } else {
                salvo = vm.update(selected, object);
            }
            editorView.close();
            showSucessMessage($(CoreApplicationTranslator.MESSAGE.SAVE_SUCCESS));
        } catch (Exception e) {
            handleError(e);
        } finally {
            refreshAll();
        }
    }

    /**
     * realiza um refresh nos itens da página e nos botões
     */
    public void refreshAll() {
        if (this.listView != null) {
            this.listView.deselectAll();
            this.listView.refreshAll();
        }
        refreshButtons();
    }

    @Override
    public void showFilter() {
        if (this.search != null) {
            this.search.setVisible(!this.search.isVisible());
        }
    }

    /**
     * Visualiza o objeto selecionado
     */
    protected void view() {
        T object = getViewModel().getSelected();
        view(object);
    }

    /**
     * Imprime o conteúdo da lista atual.
     * <p>
     * Delega para {@link #printAction(IListView)} que é o método responsável
     * por gerar o relatório PDF via {@code ReportUtils}. Isso corrige o bug em
     * que {@code print(listView)} dependia da resolução de método default da
     * interface {@code HasPrintAction} e não acionava a geração do PDF.
     */
    protected void print() {
        printAction(listView);
    }

    @Override
    public void printAction(IListView<T> item) {
        var vm = getViewModel();
        if (vm == null) {
            handleError(new IllegalStateException("View model não disponível"));
            return;
        }
        if (viewFactory == null) {
            handleError(new IllegalStateException("ViewFactory não disponível"));
            return;
        }
        if (item == null) {
            handleError(new IllegalStateException("Lista de dados não disponível para impressão"));
            return;
        }
        Class<T> type = vm.getType();
        // IListView é implementado por ListView (que estende Grid), então o cast é seguro
        // em tempo de execução, já que createListView() retorna instâncias de ListView.
        viewFactory.reportUtils().openObjectArrayReport(getTranslator(), type,
            $(type.getName()), (ListView<?>) item,
            ExportType.PDF);
    }

    @Override
    public void viewAction(T object) {
        var vm = getViewModel();
        if (vm == null) {
            handleError(new IllegalStateException("View model não disponível"));
            return;
        }
        try {
            IFormEditorViewModel<T> editorViewModel = vm.view(object);
            this.editorView = createEditorView(editorViewModel);
            this.editorView.setHeaderTitle($(object.getClass()));
            this.editorView.setSize(getEditorWidth(), getEditorHeight());
        } catch (Exception e) {
            handleError(e);
        }
    }

    @Override
    public String getHelpTitle() {
        var vm = getViewModel();
        if (vm == null) {
            return $(CoreApplicationTranslator.VIEW.PAGE_LISTING_TITLE);
        }
        return $(CoreApplicationTranslator.VIEW.PAGE_LISTING, $(vm.getType()));
    }

    @Override
    public String getHelpDescription() {
        var vm = getViewModel();
        if (vm == null) {
            return $(CoreApplicationTranslator.VIEW.PAGE_LISTING_DESCRIPTION_DEFAULT);
        }
        Class<T> type = vm.getType();
        String typeName = $(type);
        String actionsDescription = buildActionsDescription();
        return $(CoreApplicationTranslator.VIEW.PAGE_LISTING_DESCRIPTION, typeName, actionsDescription);
    }

    /**
     * Constrói descrição das ações disponíveis na página.
     *
     * @return descrição das ações
     */
    private String buildActionsDescription() {
        StringBuilder sb = new StringBuilder($(CoreApplicationTranslator.HELP.PAGE_AVAILABLE_ACTIONS)).append(": ");
        if (isNewButtonVisible()) {
            sb.append($(CoreApplicationTranslator.ACTION.NEW)).append(", ");
        }
        if (isEditButtonVisible()) {
            sb.append($(CoreApplicationTranslator.ACTION.EDIT)).append(", ");
        }
        if (isCopyButtonVisible()) {
            sb.append($(CoreApplicationTranslator.ACTION.COPY)).append(", ");
        }
        if (isViewButtonVisible()) {
            sb.append($(CoreApplicationTranslator.ACTION.VIEW)).append(", ");
        }
        if (isDeleteButtonVisible()) {
            sb.append($(CoreApplicationTranslator.ACTION.DELETE)).append(", ");
        }
        if (isPrintButtonVisible()) {
            sb.append($(CoreApplicationTranslator.ACTION.PRINT)).append(", ");
        }
        if (isFilterButtonVisible()) {
            sb.append($(CoreApplicationTranslator.ACTION.FILTER)).append(", ");
        }
        // Remove última vírgula e espaço
        if (sb.length() > 2) {
            sb.setLength(sb.length() - 2);
        }
        sb.append(".");
        return sb.toString();
    }

}
