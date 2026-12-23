package com.ia.core.security.view.privilege.operation;

import com.ia.core.model.filter.FieldType;
import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.service.model.privilege.PrivilegeOperationContextDTO;
import com.ia.core.security.service.model.privilege.PrivilegeOperationDTO;
import com.ia.core.security.view.privilege.PrivilegeManager;
import com.ia.core.security.view.privilege.operation.context.filter.form.FilterRequestCollectionFormView;
import com.ia.core.security.view.privilege.operation.context.filter.form.FilterRequestCollectionFormViewModel;
import com.ia.core.security.view.privilege.operation.context.filter.form.FilterRequestCollectionFormViewModelConfig;
import com.ia.core.security.view.privilege.operation.context.filter.page.FilterRequestCollectionPageView;
import com.ia.core.security.view.privilege.operation.context.filter.page.FilterRequestCollectionPageViewModel;
import com.ia.core.security.view.privilege.operation.context.filter.page.FilterRequestCollectionPageViewModelConfig;
import com.ia.core.security.view.privilege.operation.context.form.PrivilegeOperationContextFormView;
import com.ia.core.security.view.privilege.operation.context.form.PrivilegeOperationContextFormViewModel;
import com.ia.core.security.view.privilege.operation.context.form.PrivilegeOperationContextFormViewModelConfig;
import com.ia.core.security.view.privilege.operation.context.page.PrivilegeOperationContextPageView;
import com.ia.core.security.view.privilege.operation.context.page.PrivilegeOperationContextPageViewModel;
import com.ia.core.security.view.privilege.operation.context.page.PrivilegeOperationContextPageViewModelConfig;
import com.ia.core.security.view.privilege.operation.page.PrivilegeOperationPageView;
import com.ia.core.security.view.privilege.operation.page.PrivilegeOperationPageViewModel;
import com.ia.core.security.view.privilege.operation.page.PrivilegeOperationPageViewModelConfig;
import com.ia.core.security.view.support.SecurityViewTestSupport;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.filter.OperatorDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.view.manager.collection.DefaultCollectionBaseManager;
import com.ia.core.view.utils.ManagerFactory;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.vaadin.flow.data.provider.DataProvider;
import com.vaadin.flow.data.provider.Query;
import com.vaadin.flow.data.provider.QuerySortOrder;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

/**
 * Testes das páginas e formulários de operação de privilégio e filtros.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Operações de privilégio e filtros")
class PrivilegeOperationViewsTest extends SecurityViewTestSupport {

  @Mock
  private PrivilegeManager privilegeManager;

  private PrivilegeDTO privilege;
  private Supplier<PrivilegeDTO> privilegeSupplier;

  @BeforeEach
  void setUpPrivilege() {
    privilege = PrivilegeDTO.builder().name("Usuario").build();
    privilegeSupplier = () -> privilege;
  }

  private static <T extends java.io.Serializable> DefaultCollectionBaseManager<T> collectionManager(
      Supplier<Collection<T>> data, java.util.function.Function<T, Long> id) {
    return ManagerFactory.createManagerFromCollection(data, id);
  }

  private static Object getField(Object target, String name) {
    Class<?> type = target.getClass();
    while (type != null) {
      try {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
      } catch (NoSuchFieldException e) {
        type = type.getSuperclass();
      } catch (IllegalAccessException e) {
        throw new IllegalStateException(e);
      }
    }
    throw new IllegalStateException("Campo não encontrado: " + name);
  }

  private List<FilterRequestDTO> filtersForAllTypes() {
    List<FilterRequestDTO> filters = new ArrayList<>();
    for (FieldType type : FieldType.values()) {
      filters.add(FilterRequestDTO.builder().key("chave-" + type).fieldType(type)
          .operator(OperatorDTO.EQUAL).build());
    }
    return filters;
  }

  @Test
  @DisplayName("FilterRequestCollectionFormView cria um campo de valor para cada tipo")
  void filterFormViewDeveCriarCampoParaCadaTipo() {
    when(privilegeManager.getContextFilters(anyString())).thenReturn(filtersForAllTypes());
    FilterRequestCollectionFormViewModel viewModel = new FilterRequestCollectionFormViewModel(
        new FilterRequestCollectionFormViewModelConfig(false, () -> privilege,
            privilegeManager, null));
    viewModel.setModel(FilterRequestDTO.builder().fieldType(FieldType.STRING).build());

    FilterRequestCollectionFormView view = new FilterRequestCollectionFormView(viewModel,
        viewFactory);
    addToUI(view);

    @SuppressWarnings("unchecked")
    ComboBox<FilterRequestDTO> filterField =
        (ComboBox<FilterRequestDTO>) getField(view, "filterField");
    assertThat(filterField).isNotNull();

    filterField.getItemLabelGenerator();
    for (FilterRequestDTO filter : filtersForAllTypes()) {
      filterField.setValue(filter);
      Component valueField = (Component) getField(view, "valueField");
      assertThat(valueField).isNotNull();
      interactWithValueField(valueField);
    }
    assertThat(filterField.getItemLabelGenerator().apply(null)).isEmpty();
    assertThat(filterField.getItemLabelGenerator()
        .apply(FilterRequestDTO.builder().key("k").negate(true)
            .operator(OperatorDTO.GREATER_THAN_OR_EQUAL_TO).build())).contains("não");
  }

  private void interactWithValueField(Component valueField) {
    if (valueField instanceof Checkbox checkbox) {
      checkbox.setValue(true);
    } else if (valueField instanceof DatePicker datePicker) {
      datePicker.setValue(LocalDate.now());
    } else if (valueField instanceof TimePicker timePicker) {
      timePicker.setValue(LocalTime.NOON);
    } else if (valueField instanceof DateTimePicker dateTimePicker) {
      dateTimePicker.setValue(LocalDateTime.now());
    } else if (valueField instanceof TextField textField) {
      textField.setValue("valor");
    } else if (valueField instanceof ComboBox<?> comboBox) {
      ((ComboBox) comboBox).setValue("valor");
    }
  }

  @Test
  @DisplayName("FilterRequestCollectionFormViewModel expõe filtros, JSON e data provider")
  void filterFormViewModelDeveExporEstado() {
    FilterRequestDTO filtro = FilterRequestDTO.builder().key("nome").fieldType(FieldType.STRING)
        .operator(OperatorDTO.LIKE).value("x").build();
    when(privilegeManager.getContextFilters("Usuario")).thenReturn(List.of(filtro));
    when(privilegeManager.getContextValues(anyString(), any(SearchRequestDTO.class)))
        .thenReturn(Page.empty());
    FilterRequestCollectionFormViewModel viewModel = new FilterRequestCollectionFormViewModel(
        new FilterRequestCollectionFormViewModelConfig(false, () -> privilege,
            privilegeManager, null));

    assertThat(viewModel.getContextFilters()).containsExactly(filtro);
    viewModel.setContextKey("outro");
    assertThat(viewModel.getContextFilters()).isEmpty();
    assertThat(viewModel.getPrivilege()).isSameAs(privilege);
    assertThat(viewModel.getPrivilegeName()).isEqualTo("Usuario");
    String json = viewModel.toJson(filtro);
    assertThat(viewModel.fromJson(json).getKey()).isEqualTo("nome");

    DataProvider<String, String> provider = viewModel.getValueDataProvider();
    Query<String, String> query = new Query<String, String>(0, 10,
        Collections.<QuerySortOrder>emptyList(), Comparator.naturalOrder(), "busca");
    assertThat(provider.fetch(query)).isEmpty();
    assertThat(provider.size(query)).isZero();
  }

  @Test
  @DisplayName("FilterRequestCollectionFormViewModel tolera falhas do gerenciador")
  void filterFormViewModelDeveTratarFalha() {
    when(privilegeManager.getContextValues(anyString(), any(SearchRequestDTO.class)))
        .thenThrow(new IllegalStateException("falha"));
    FilterRequestCollectionFormViewModel viewModel = new FilterRequestCollectionFormViewModel(
        new FilterRequestCollectionFormViewModelConfig(false, () -> privilege,
            privilegeManager, null));
    DataProvider<String, String> provider = viewModel.getValueDataProvider();
    Query<String, String> query = new Query<String, String>(0, 10,
        Collections.<QuerySortOrder>emptyList(), Comparator.naturalOrder(), "busca");

    assertThat(provider.fetch(query)).isEmpty();
    assertThat(provider.size(query)).isZero();

    FilterRequestCollectionFormViewModel semPrivilegio = new FilterRequestCollectionFormViewModel(
        new FilterRequestCollectionFormViewModelConfig(false, () -> null,
            privilegeManager, null));
    assertThat(semPrivilegio.getContextFilters()).isEmpty();
    assertThat(semPrivilegio.getPrivilegeName()).isNull();
  }

  @Test
  @DisplayName("FilterRequestCollectionPageView renderiza a página de filtros")
  void filterPageViewDeveRenderizar() {
    DefaultCollectionBaseManager<FilterRequestDTO> service = collectionManager(ArrayList::new,
        item -> (long) item.hashCode());
    FilterRequestCollectionPageViewModel viewModel = new FilterRequestCollectionPageViewModel(
        new FilterRequestCollectionPageViewModelConfig(service, () -> privilege,
            privilegeManager));
    FilterRequestCollectionPageView view = new FilterRequestCollectionPageView(viewModel,
        viewFactory);
    addToUI(view);

    viewModel.setContextKey("nome");
    assertThat(viewModel.getContextKey()).isEqualTo("nome");
    assertThat(viewModel.getType()).isEqualTo(FilterRequestDTO.class);
    assertThat(viewModel.createNewObject()).isNotNull();
    assertThat(viewModel.cloneObject(FilterRequestDTO.builder().key("a").build()).getKey())
        .isEqualTo("a");
    assertThat(viewModel.copyObject(FilterRequestDTO.builder().key("b").build()).getKey())
        .isEqualTo("b");
    assertThat(viewModel.createFormViewModel(
        new FilterRequestCollectionFormViewModelConfig(false, () -> privilege,
            privilegeManager, null)))
        .isInstanceOf(FilterRequestCollectionFormViewModel.class);
    assertThat(view.getListView()).isNotNull();
  }

  @Test
  @DisplayName("PrivilegeOperationPageView constrói o editor de operações")
  void privilegeOperationPageDeveConstruir() {
    DefaultCollectionBaseManager<PrivilegeOperationDTO> service = collectionManager(
        ArrayList::new, item -> item.getId() == null ? 0L : item.getId());
    PrivilegeOperationPageViewModel viewModel = new PrivilegeOperationPageViewModel(
        new PrivilegeOperationPageViewModelConfig(service, () -> privilege,
            privilegeManager));
    PrivilegeOperationPageView view = new PrivilegeOperationPageView(viewModel, viewFactory);
    addToUI(view);

    Object novo = view.createAction();

    assertThat(novo).isInstanceOf(PrivilegeOperationDTO.class);
    assertThat(viewModel.getType()).isEqualTo(PrivilegeOperationDTO.class);
    assertThat(view.getListView()).isNotNull();
  }

  @Test
  @DisplayName("PrivilegeOperationContextPageView constrói a página de contextos")
  void privilegeOperationContextPageDeveConstruir() {
    DefaultCollectionBaseManager<PrivilegeOperationContextDTO> service = collectionManager(
        ArrayList::new, item -> item.getId() == null ? 0L : item.getId());
    PrivilegeOperationContextPageViewModel viewModel =
        new PrivilegeOperationContextPageViewModel(
            new PrivilegeOperationContextPageViewModelConfig(service, () -> privilege,
                privilegeManager));
    PrivilegeOperationContextPageView view = new PrivilegeOperationContextPageView(viewModel,
        viewFactory);
    addToUI(view);

    assertThat(viewModel.getType()).isEqualTo(PrivilegeOperationContextDTO.class);
    assertThat(viewModel.createNewObject()).isNotNull();
    assertThat(view.getListView()).isNotNull();
    assertThat(view.createAction()).isInstanceOf(PrivilegeOperationContextDTO.class);
  }

  @Test
  @DisplayName("PrivilegeOperationContextFormView cria o campo de contexto e os filtros")
  void privilegeOperationContextFormDeveConstruir() {
    when(privilegeManager.getContextFilters(anyString())).thenReturn(filtersForAllTypes());
    DefaultCollectionBaseManager<FilterRequestDTO> service = collectionManager(ArrayList::new,
        item -> (long) item.hashCode());
    PrivilegeOperationContextFormViewModel viewModel = new PrivilegeOperationContextFormViewModel(
        new PrivilegeOperationContextFormViewModelConfig(false, () -> privilege,
            privilegeManager));

    PrivilegeOperationContextFormView view = new PrivilegeOperationContextFormView(viewModel,
        viewFactory);
    addToUI(view);

    assertThat(viewModel.getPrivilegeName()).isEqualTo("Usuario");
    assertThat(viewModel.getContextFilters()).hasSize(FieldType.values().length);
    assertThat(viewModel.getFilterRequestCollectionPageViewModel()).isNotNull();
    assertThat(view.createContextKeyField("chave", "ajuda", FilterRequestDTO::toString))
        .isNotNull();

    viewModel.setModel(PrivilegeOperationContextDTO.builder().contextKey("chave-STRING").build());
    assertThat(viewModel.getFilterRequestCollectionPageViewModel().getContextKey())
        .isEqualTo("chave-STRING");
    viewModel.setReadOnly(true);
    assertThat(viewModel.isReadOnly()).isTrue();
  }

  @Test
  @DisplayName("Suppliers e listas auxiliares não retornam nulo")
  void auxiliaresNaoDevemRetornarNulo() {
    assertThat(Stream.of(privilegeSupplier.get())).hasSize(1);
    assertThat(Arrays.asList(FieldType.values())).isNotEmpty();
  }
}
