package com.ia.core.security.view.privilege.operation.context.form;

import com.ia.core.security.service.model.privilege.PrivilegeOperationContextDTO;
import com.ia.core.security.service.model.privilege.PrivilegeOperationContextTranslator;
import com.ia.core.security.view.privilege.operation.context.filter.page.FilterRequestCollectionPageView;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.view.components.dialog.confirm.ConfirmDialogViewFactory;
import com.ia.core.view.components.dialog.exception.ExceptionDialogViewFactory;
import com.ia.core.view.components.dialog.exception.ExceptionViewFactory;
import com.ia.core.view.components.dialog.factory.ViewFactory;
import com.ia.core.view.components.dialog.frame.FrameDialogViewFactory;
import com.ia.core.view.components.dialog.information.InformationDialogViewFactory;
import com.ia.core.view.components.form.FormView;
import com.ia.core.view.components.form.viewModel.IFormViewModel;
import com.ia.core.view.help.dialog.HelpDialogViewFactory;
import com.ia.core.view.utils.ReportUtils;
import com.vaadin.flow.component.ItemLabelGenerator;
import com.vaadin.flow.component.combobox.ComboBox;

/**
 * View de formulário para contexto de operação de privilégio.
 *
 * <p>Implementa o padrão MVVM para gerenciamento do formulário de contexto
 * de operação de privilégio, incluindo o campo de chave de contexto e
 * a página de coleção de filtros de requisição.</p>
 *
 * <p>Principais responsabilidades:
 * <ul>
 *   <li>Renderizar o campo de seleção de chave de contexto</li>
 *   <li>Gerenciar a página de coleção de filtros de requisição</li>
 *   <li>Propagar mudanças de modelo e estado somente leitura para componentes filhos</li>
 * </ul></p>
 *
 * @author Israel Araújo
 * @since 1.0
 * @see PrivilegeOperationContextFormViewModel
 * @see FilterRequestCollectionPageView
 */
public class PrivilegeOperationContextFormView
        extends FormView<PrivilegeOperationContextDTO> {
    /**
     * Serial UUID
     */
    private static final long serialVersionUID = 650617024016045875L;

    private FilterRequestCollectionPageView filterCollectionPageView;

    /**
     * Constrói uma nova instância da view de formulário de contexto de operação de privilégio.
     *
     * @param viewModel o view model do formulário (não pode ser null)
     */
    public PrivilegeOperationContextFormView(IFormViewModel<PrivilegeOperationContextDTO> viewModel, ViewFactory viewFactory) {
        super(viewModel, viewFactory);
    }

    @Override
    public void createLayout() {
        super.createLayout();
        var contextKeyField = createContextKeyField($(PrivilegeOperationContextTranslator.CONTEXT_KEY),
                $(PrivilegeOperationContextTranslator.HELP.CONTEXT_KEY),
                FilterRequestDTO::toString);
        createFilterCollectionPageView(contextKeyField);
    }

    /**
     * Cria e adiciona a página de coleção de filtros de requisição ao layout do formulário.
     *
     * <p>A página de coleção é configurada com o view model obtido do view model do formulário.
     * Um listener é registrado no campo de chave de contexto para propagar a chave do filtro
     * selecionado para o view model da página de coleção.</p>
     *
     * @param contextKeyField o campo de chave de contexto usado para filtrar os itens da coleção
     */
    private void createFilterCollectionPageView(ComboBox<FilterRequestDTO> contextKeyField) {
        var pageViewModel = getViewModel().getFilterRequestCollectionPageViewModel();
        filterCollectionPageView = new FilterRequestCollectionPageView(pageViewModel,
                new ViewFactory(
                    new InformationDialogViewFactory(),
                    new FrameDialogViewFactory(),
                    new ExceptionDialogViewFactory(),
                    new ConfirmDialogViewFactory(),
                    new HelpDialogViewFactory(),
                    new ReportUtils(new FrameDialogViewFactory())));
        contextKeyField.addValueChangeListener(event -> {
            var filter = event.getValue();
            if (filter != null) {
                pageViewModel.setContextKey(filter.getKey());
            }
        });
        add(filterCollectionPageView, 12);
    }

    /**
     * Cria o campo de combobox para seleção da chave de contexto do filtro.
     *
     * <p>O campo exibe os filtros de contexto disponíveis e atualiza o modelo
     * com a chave do filtro selecionado quando o valor muda.</p>
     *
     * @param label          o rótulo do campo (não pode ser null)
     * @param help           o texto de ajuda do campo (não pode ser null)
     * @param labelGenerator o gerador de rótulos para os itens do combobox (não pode ser null)
     * @return o {@link ComboBox} criado para a chave de contexto
     */
    public ComboBox<FilterRequestDTO> createContextKeyField(String label, String help,
                                                            ItemLabelGenerator<FilterRequestDTO> labelGenerator) {
        ComboBox<FilterRequestDTO> field = createComboBox(label, help,
                getViewModel().getContextFilters(),
                labelGenerator);
        field.addValueChangeListener(event -> {
            getViewModel().getModel().setContextKey(event.getValue().getKey());
        });
        add(field, 6);
        return field;
    }

    /**
     * Retorna o view model desta view, tipado como {@link PrivilegeOperationContextFormViewModel}.
     *
     * @return o view model do formulário de contexto de operação de privilégio
     */
    @Override
    public PrivilegeOperationContextFormViewModel getViewModel() {
        return (PrivilegeOperationContextFormViewModel) super.getViewModel();
    }
}
