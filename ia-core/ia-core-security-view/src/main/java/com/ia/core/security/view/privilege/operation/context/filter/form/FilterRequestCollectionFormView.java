package com.ia.core.security.view.privilege.operation.context.filter.form;

import com.ia.core.model.filter.FieldType;
import com.ia.core.security.service.model.privilege.PrivilegeOperationContextTranslator;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.filter.OperatorDTO;
import com.ia.core.view.components.form.FormView;
import com.ia.core.view.components.form.viewModel.IFormViewModel;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ItemLabelGenerator;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.ia.core.view.components.dialog.factory.ViewFactory;

/**
 * View de formulário para filtros de requisição de contexto de operação de privilégio.
 *
 * <p>Implementa o padrão MVVM para gerenciamento do formulário
 * de filtros de requisição, incluindo o campo de seleção de filtro
 * e o campo de seleção de valor. O tipo de campo de valor é dinâmico
 * e baseado no FieldType do filtro selecionado.</p>
 *
 * @author Israel Araújo
 * @since 1.0
 * @see FilterRequestCollectionFormViewModel
 */
public class FilterRequestCollectionFormView
    extends FormView<FilterRequestDTO> {

    private static final long serialVersionUID = 1L;

    private ComboBox<FilterRequestDTO> filterField;
    private Component valueField;

    /**
     * Constrói uma nova instância da view de formulário de filtros de requisição.
     *
     * @param viewModel o view model do formulário (não pode ser null)
     */
    public FilterRequestCollectionFormView(IFormViewModel<FilterRequestDTO> viewModel, ViewFactory viewFactory) {
        super(viewModel, viewFactory);
    }

    @Override
    public void createLayout() {
        super.createLayout();
        createFilterField();
        createValueField();
    }

    /**
     * Cria o campo de combobox para seleção do filtro de requisição.
     *
     * <p>O campo exibe os filtros disponíveis com rótulos formatados
     * como "[chave] [não] [operador]" e atualiza o modelo quando o valor muda.
     * Também recria o campo de valor baseado no FieldType selecionado.</p>
     */
    private void createFilterField() {
        filterField = createComboBox(
            $(PrivilegeOperationContextTranslator.CONTEXT_KEY),
            $(PrivilegeOperationContextTranslator.HELP.CONTEXT_KEY),
            getViewModel().getContextFilters(),
            createFilterLabelGenerator());
        filterField.addValueChangeListener(event -> {
            FilterRequestDTO selected = event.getValue();
            if (selected != null) {
                getViewModel().getModel().setKey(selected.getKey());
                getViewModel().getModel().setOperator(selected.getOperator());
                getViewModel().getModel().setFieldType(selected.getFieldType());
                getViewModel().getModel().setNegate(selected.isNegate());
                recreateValueField(selected.getFieldType());
            }
        });
        add(filterField, 6);
    }

    /**
     * Cria o campo de valor inicial baseado no FieldType padrão.
     *
     * <p>Se não houver filtro selecionado, cria um TextField padrão.</p>
     */
    private void createValueField() {
        FieldType fieldType = getViewModel().getModel().getFieldType();
        valueField = createValueFieldForType(fieldType);
        add(valueField, 6);
    }

    /**
     * Recria o campo de valor baseado no FieldType especificado.
     *
     * <p>Remove o campo de valor existente e cria um novo campo
     * apropriado para o tipo de dado.</p>
     *
     * @param fieldType o tipo de campo para criar
     */
    private void recreateValueField(FieldType fieldType) {
        if (valueField != null) {
            remove(valueField);
        }
        valueField = createValueFieldForType(fieldType);
        add(valueField, 6);
    }

    /**
     * Cria o campo de valor apropriado para o FieldType especificado.
     *
     * <p>Mapeia cada FieldType para um componente Vaadin específico:
     * <ul>
     *   <li>BOOLEAN -> Checkbox</li>
     *   <li>DATE -> DatePicker</li>
     *   <li>TIME -> TimePicker</li>
     *   <li>DATE_TIME -> DateTimePicker</li>
     *   <li>STRING -> TextField</li>
     *   <li>LONG -> TextField com padrão de inteiros</li>
     *   <li>INTEGER -> TextField com padrão de inteiros</li>
     *   <li>DOUBLE -> TextField com padrão numérico</li>
     *   <li>ENUM -> ComboBox com data provider</li>
     *   <li>OBJECT -> ComboBox com data provider</li>
     *   <li>CHAR -> TextField</li>
     * </ul>
     *
     * @param fieldType o tipo de campo
     * @return o componente Vaadin apropriado
     */
    private Component createValueFieldForType(FieldType fieldType) {
        if (fieldType == null) {
            return createTextFieldValue();
        }

        return switch (fieldType) {
            case BOOLEAN -> createBooleanValue();
            case DATE -> createDateValue();
            case TIME -> createTimeValue();
            case DATE_TIME -> createDateTimeValue();
            case STRING -> createTextFieldValue();
            case LONG -> createLongValue();
            case INTEGER -> createIntegerValue();
            case DOUBLE -> createDoubleValue();
            case ENUM -> createEnumValue();
            case OBJECT -> createObjectValue();
            case CHAR -> createCharValue();
        };
    }

    /**
     * Cria um campo Checkbox para valores booleanos.
     *
     * @return Checkbox configurado
     */
    private Component createBooleanValue() {
        Checkbox checkbox = createCheckBoxField(
            $(PrivilegeOperationContextTranslator.VALUES),
            $(PrivilegeOperationContextTranslator.HELP.VALUES));
        checkbox.addValueChangeListener(event -> {
            Boolean value = event.getValue();
            getViewModel().getModel().setValue(value != null ? value.toString() : null);
        });
        return checkbox;
    }

    /**
     * Cria um campo DatePicker para valores de data.
     *
     * @return DatePicker configurado
     */
    private Component createDateValue() {
        DatePicker datePicker = createDateField(
            $(PrivilegeOperationContextTranslator.VALUES),
            $(PrivilegeOperationContextTranslator.HELP.VALUES));
        datePicker.addValueChangeListener(event -> {
            String value = event.getValue() != null ? event.getValue().toString() : null;
            getViewModel().getModel().setValue(value);
        });
        return datePicker;
    }

    /**
     * Cria um campo TimePicker para valores de tempo.
     *
     * @return TimePicker configurado
     */
    private Component createTimeValue() {
        TimePicker timePicker = createTimeField(
            $(PrivilegeOperationContextTranslator.VALUES),
            $(PrivilegeOperationContextTranslator.HELP.VALUES));
        timePicker.addValueChangeListener(event -> {
            String value = event.getValue() != null ? event.getValue().toString() : null;
            getViewModel().getModel().setValue(value);
        });
        return timePicker;
    }

    /**
     * Cria um campo DateTimePicker para valores de data e tempo.
     *
     * @return DateTimePicker configurado
     */
    private Component createDateTimeValue() {
        DateTimePicker dateTimePicker = createDateTimePickerField(
            $(PrivilegeOperationContextTranslator.VALUES),
            $(PrivilegeOperationContextTranslator.HELP.VALUES));
        dateTimePicker.addValueChangeListener(event -> {
            String value = event.getValue() != null ? event.getValue().toString() : null;
            getViewModel().getModel().setValue(value);
        });
        return dateTimePicker;
    }

    /**
     * Cria um campo TextField para valores de texto.
     *
     * @return TextField configurado
     */
    private Component createTextFieldValue() {
        TextField textField = createTextField(
            $(PrivilegeOperationContextTranslator.VALUES),
            $(PrivilegeOperationContextTranslator.HELP.VALUES));
        textField.addValueChangeListener(event -> {
            String value = event.getValue();
            getViewModel().getModel().setValue(value);
        });
        return textField;
    }

    /**
     * Cria um campo TextField para valores long.
     *
     * @return TextField configurado com padrão de inteiros
     */
    private Component createLongValue() {
        TextField textField = createInteiroTextField(
            $(PrivilegeOperationContextTranslator.VALUES),
            $(PrivilegeOperationContextTranslator.HELP.VALUES));
        textField.addValueChangeListener(event -> {
            String value = event.getValue();
            getViewModel().getModel().setValue(value);
        });
        return textField;
    }

    /**
     * Cria um campo TextField para valores inteiros.
     *
     * @return TextField configurado com padrão de inteiros
     */
    private Component createIntegerValue() {
        TextField textField = createInteiroTextField(
            $(PrivilegeOperationContextTranslator.VALUES),
            $(PrivilegeOperationContextTranslator.HELP.VALUES));
        textField.addValueChangeListener(event -> {
            String value = event.getValue();
            getViewModel().getModel().setValue(value);
        });
        return textField;
    }

    /**
     * Cria um campo TextField para valores double.
     *
     * @return TextField configurado com padrão numérico
     */
    private Component createDoubleValue() {
        TextField textField = createNumeroTextField(
            $(PrivilegeOperationContextTranslator.VALUES),
            $(PrivilegeOperationContextTranslator.HELP.VALUES));
        textField.addValueChangeListener(event -> {
            String value = event.getValue();
            getViewModel().getModel().setValue(value);
        });
        return textField;
    }

    /**
     * Cria um campo ComboBox para valores de enum.
     *
     * @return ComboBox configurado com data provider
     */
    private Component createEnumValue() {
        ComboBox<String> comboBox = createComboBox(
            $(PrivilegeOperationContextTranslator.VALUES),
            $(PrivilegeOperationContextTranslator.HELP.VALUES),
            getViewModel().getValueDataProvider());
        comboBox.addValueChangeListener(event -> {
            String value = event.getValue();
            getViewModel().getModel().setValue(value);
        });
        return comboBox;
    }

    /**
     * Cria um campo ComboBox para valores de objeto.
     *
     * @return ComboBox configurado com data provider
     */
    private Component createObjectValue() {
        ComboBox<String> comboBox = createComboBox(
            $(PrivilegeOperationContextTranslator.VALUES),
            $(PrivilegeOperationContextTranslator.HELP.VALUES),
            getViewModel().getValueDataProvider());
        comboBox.addValueChangeListener(event -> {
            String value = event.getValue();
            getViewModel().getModel().setValue(value);
        });
        return comboBox;
    }

    /**
     * Cria um campo TextField para valores de caractere.
     *
     * @return TextField configurado com limite de 1 caractere
     */
    private Component createCharValue() {
        TextField textField = createTextField(
            $(PrivilegeOperationContextTranslator.VALUES),
            $(PrivilegeOperationContextTranslator.HELP.VALUES));
        textField.setMaxLength(1);
        textField.addValueChangeListener(event -> {
            String value = event.getValue();
            getViewModel().getModel().setValue(value);
        });
        return textField;
    }

    /**
     * Cria o gerador de rótulos para os itens do combobox de filtro.
     *
     * <p>O rótulo é formatado como "[chave] [não] [operador]" quando
     * o filtro é negado, ou "[chave] [operador]" quando não é negado.</p>
     *
     * @return o gerador de rótulos para filtros de requisição
     */
    private ItemLabelGenerator<FilterRequestDTO> createFilterLabelGenerator() {
        return filter -> {
            if (filter == null) {
                return "";
            }
            StringBuilder sb = new StringBuilder();
            sb.append("[").append(filter.getKey()).append("]");
            if (filter.isNegate()) {
                sb.append(" [não]");
            }
            sb.append(" [").append(getOperatorLabel(filter.getOperator())).append("]");
            return sb.toString();
        };
    }

    /**
     * Retorna o rótulo legível do operador de filtro.
     *
     * @param operator o operador de filtro (pode ser null)
     * @return o rótulo do operador em português
     */
    private String getOperatorLabel(OperatorDTO operator) {
        if (operator == null) {
            return "";
        }
        return switch (operator) {
            case EQUAL -> "é igual a";
            case NOT_EQUAL -> "é diferente de";
            case LIKE -> "contém";
            case IN -> "está em";
            case GREATER_THAN -> "maior que";
            case GREATER_THAN_OR_EQUAL_TO -> "maior ou igual a";
            case LESS_THAN -> "menor que";
            case LESS_THAN_OR_EQUAL_TO -> "menor ou igual a";
        };
    }

    /**
     * Retorna o view model desta view, tipado como {@link FilterRequestCollectionFormViewModel}.
     *
     * @return o view model do formulário de filtros de requisição
     */
    @Override
    public FilterRequestCollectionFormViewModel getViewModel() {
        return (FilterRequestCollectionFormViewModel) super.getViewModel();
    }
}
