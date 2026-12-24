package com.ia.core.view.components.page;

import com.ia.core.view.components.form.IFormView;
import com.ia.core.view.components.form.viewModel.IFormViewModel;
import com.ia.core.view.components.list.IListView;
import com.ia.core.view.components.list.viewModel.IListViewModel;
import com.ia.core.view.components.page.viewModel.IPageViewModel.PageAction;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.i18n.I18NProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de {@code PageView.createActionButton}: botões somente-ícone
 * recebem nome acessível ({@code aria-label}) e tooltip; botões com rótulo
 * usam o próprio rótulo.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("PageView - botões de ação")
class PageViewActionButtonTest {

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

  @Test
  @DisplayName("ação somente-ícone tem aria-label e tooltip")
  void iconOnlyActionHasAccessibleName() {
    PageView<String> page = new TestPageView();
    PageAction<String> action = PageAction.<String>builder()
      .icon(VaadinIcon.PLUS)
      .helpDescription("Criar registro")
      .build();

    Button button = page.createActionButton(action);

    assertThat(button.getText()).isEmpty();
    assertThat(button.getAriaLabel()).contains("Criar registro");
    assertThat(button.getTooltip().getText()).isEqualTo("Criar registro");
  }

  @Test
  @DisplayName("ação com label usa o label como texto e tooltip")
  void labelledActionUsesLabel() {
    PageView<String> page = new TestPageView();
    PageAction<String> action = PageAction.<String>builder()
      .icon(VaadinIcon.PLUS)
      .label("Novo")
      .build();

    Button button = page.createActionButton(action);

    assertThat(button.getText()).isEqualTo("Novo");
    assertThat(button.getAriaLabel()).isEmpty();
    assertThat(button.getTooltip().getText()).isEqualTo("Novo");
  }

  @Test
  @DisplayName("ação sem label nem ajuda usa o nome padrão de ação")
  void actionWithoutNameUsesDefault() {
    PageView<String> page = new TestPageView();
    PageAction<String> action = PageAction.<String>builder()
      .icon(VaadinIcon.PLUS)
      .build();

    Button button = page.createActionButton(action);

    assertThat(button.getAriaLabel()).contains("action.default");
    assertThat(button.getTooltip().getText()).isEqualTo("action.default");
  }

  /**
   * Página mínima para exercitar apenas a criação de botões.
   */
  private static class TestPageView extends PageView<String> {
    private static final long serialVersionUID = 1L;

    TestPageView() {
      super(null, null);
    }

    @Override
    protected void createLayout() {
    }

    @Override
    public IListView<String> createListView(IListViewModel<String> listViewModel) {
      return null;
    }

    @Override
    public IFormView<String> createFormView(IFormViewModel<String> formViewModel) {
      return null;
    }

    @Override
    public I18NProvider getI18NProvider() {
      return TRANSLATOR;
    }
  }
}
