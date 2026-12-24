package com.ia.core.view.components.form;

import com.ia.core.view.components.configuracao.page.ConfigurationPageView;
import com.ia.core.view.components.configuracao.page.MapFormView;
import com.ia.core.view.components.form.viewModel.FormViewModel;
import com.ia.core.view.components.form.viewModel.FormViewModelConfig;
import com.ia.core.view.usecase.UseCase;
import com.vaadin.flow.component.formlayout.FormLayout.ResponsiveStep;
import com.vaadin.flow.i18n.I18NProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Passos responsivos de {@link FormView}: escala progressiva 1/2/4/6/6 nos
 * breakpoints canônicos, sem override de etapa única em subclasses de
 * configuração.
 *
 * @author Israel Araújo
 */
@DisplayName("FormView - passos responsivos")
class FormViewResponsiveStepsTest {

  /** Tradutor de identidade (retorna a própria chave). */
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
  @UseCase(id = "UC-085", scenario = "Formulário em 640px",
    businessRules = {"VIW_003", "VIW_021"})
  @DisplayName("escala progressiva 1/2/4/6/6 nos breakpoints canônicos")
  void escalaProgressiva() {
    FormView<String> form = new FormView<>(new TestFormViewModel(), null) {
    };

    List<ResponsiveStep> steps = form.getResponsiveSteps();

    assertThat(steps).extracting(step -> step.toJson().get("minWidth").asText())
      .containsExactly("0px", "640px", "768px", "1024px", "1440px");
    assertThat(steps).extracting(step -> step.toJson().get("columns").asInt())
      .containsExactly(1, 2, 4, 6, 6);
  }

  @Test
  @DisplayName("MapFormView herda a escala em vez de forçar uma coluna")
  void mapFormViewNaoSobrescreve() {
    assertThatThrownBy(() -> MapFormView.class.getDeclaredMethod("createResponsiveSteps"))
      .isInstanceOf(NoSuchMethodException.class);
  }

  @Test
  @DisplayName("ConfigurationPageView herda a escala em vez de forçar uma coluna")
  void configurationPageViewNaoSobrescreve() {
    assertThatThrownBy(
      () -> ConfigurationPageView.class.getDeclaredMethod("createResponsiveSteps"))
      .isInstanceOf(NoSuchMethodException.class);
  }

  /** View model mínimo de {@link FormView} para o teste. */
  private static class TestFormViewModel extends FormViewModel<String> {
    TestFormViewModel() {
      super(FormViewModelConfig.of(true));
    }

    @Override
    public I18NProvider getI18NProvider() {
      return TRANSLATOR;
    }

    @Override
    public Locale getLocale() {
      return Locale.ENGLISH;
    }
  }
}
