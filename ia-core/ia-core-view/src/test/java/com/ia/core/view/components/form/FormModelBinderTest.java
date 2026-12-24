package com.ia.core.view.components.form;

import com.ia.core.view.components.form.viewModel.FormViewModel;
import com.ia.core.view.components.form.viewModel.FormViewModelConfig;
import com.ia.core.view.components.form.viewModel.IFormViewModel;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.i18n.I18NProvider;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.Serializable;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes de {@link FormModelBinder}: as anotações Bean Validation do DTO do
 * modelo viram obrigatoriedade ({@code asRequired}) e validação nos bindings
 * {@code model.<propriedade>} do {@link FormView}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("FormModelBinder")
class FormModelBinderTest {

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

  private ItemFormViewModel viewModel;
  private ItemFormView view;
  private Binder<IFormViewModel<ItemDTO>> binder;

  @BeforeEach
  @SuppressWarnings("unchecked")
  void setUp() {
    viewModel = new ItemFormViewModel();
    viewModel.setModel(new ItemDTO());
    view = new ItemFormView(viewModel);
    binder = (Binder<IFormViewModel<ItemDTO>>) (Binder<?>) view.getBinder();
  }

  @Test
  @DisplayName("campos com @NotNull/@NotEmpty/@Size(min) são obrigatórios")
  void requiredFromDtoAnnotations() {
    assertThat(binding("model.nome").isAsRequiredEnabled()).as("nome @NotNull/@NotEmpty").isTrue();
    assertThat(binding("model.quantidade").isAsRequiredEnabled()).as("quantidade @NotNull").isTrue();
    assertThat(binding("model.ativo").isAsRequiredEnabled()).as("ativo @NotNull").isTrue();
    assertThat(binding("model.codigo").isAsRequiredEnabled()).as("codigo só @Size(max)").isFalse();
    assertThat(binding("model.observacao").isAsRequiredEnabled()).as("observacao sem anotação").isFalse();
  }

  @Test
  @DisplayName("campo obrigatório vazio bloqueia o writeBean")
  void requiredEmptyRejectsWrite() {
    view.nome.setValue("");

    assertThatThrownBy(() -> binder.writeBean(viewModel))
      .isInstanceOf(ValidationException.class);
    assertThat(view.nome.isInvalid()).isTrue();
  }

  @Test
  @DisplayName("campo obrigatório com conversor vazio bloqueia o writeBean")
  void requiredConvertedFieldEmptyRejectsWrite() {
    view.quantidade.setValue("");

    assertThatThrownBy(() -> binder.writeBean(viewModel))
      .isInstanceOf(ValidationException.class);
  }

  @Test
  @DisplayName("@Size(max) do DTO valida o campo")
  void sizeMaxIsValidated() {
    view.codigo.setValue("123456");

    assertThatThrownBy(() -> binder.writeBean(viewModel))
      .isInstanceOf(ValidationException.class);
    assertThat(view.codigo.isInvalid()).isTrue();
  }

  @Test
  @DisplayName("valores válidos são gravados no DTO")
  void validValuesAreWritten() throws ValidationException {
    view.nome.setValue("Novo nome");
    view.codigo.setValue("12345");
    view.quantidade.setValue("7");
    view.observacao.setValue("observação");

    binder.writeBean(viewModel);

    assertThat(viewModel.getModel().getNome()).isEqualTo("Novo nome");
    assertThat(viewModel.getModel().getCodigo()).isEqualTo("12345");
    assertThat(viewModel.getModel().getQuantidade()).isEqualTo(7);
    assertThat(viewModel.getModel().getObservacao()).isEqualTo("observação");
  }

  private Binder.Binding<IFormViewModel<ItemDTO>, ?> binding(String property) {
    return binder.getBinding(property)
      .orElseThrow(() -> new AssertionError("binding ausente: " + property));
  }

  /**
   * DTO do modelo com as restrições que o binder deve aplicar.
   */
  public static class ItemDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotNull(message = "nome.required")
    @NotEmpty(message = "nome.required")
    private String nome = "inicial";

    @Size(max = 5, message = "codigo.size")
    private String codigo = "cod";

    @NotNull(message = "quantidade.required")
    private Integer quantidade = 1;

    @NotNull(message = "ativo.required")
    private Boolean ativo = Boolean.TRUE;

    private String observacao = "obs";

    public String getNome() {
      return nome;
    }

    public void setNome(String nome) {
      this.nome = nome;
    }

    public String getCodigo() {
      return codigo;
    }

    public void setCodigo(String codigo) {
      this.codigo = codigo;
    }

    public Integer getQuantidade() {
      return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
      this.quantidade = quantidade;
    }

    public Boolean getAtivo() {
      return ativo;
    }

    public void setAtivo(Boolean ativo) {
      this.ativo = ativo;
    }

    public String getObservacao() {
      return observacao;
    }

    public void setObservacao(String observacao) {
      this.observacao = observacao;
    }
  }

  /**
   * View model concreto do DTO.
   */
  public static class ItemFormViewModel extends FormViewModel<ItemDTO> {
    private static final long serialVersionUID = 1L;

    public ItemFormViewModel() {
      super(FormViewModelConfig.of(false));
    }

    @Override
    public I18NProvider getI18NProvider() {
      return TRANSLATOR;
    }
  }

  /**
   * Formulário que vincula campos às propriedades do DTO.
   */
  public static class ItemFormView extends FormView<ItemDTO> {
    private static final long serialVersionUID = 1L;

    TextField nome;
    TextField codigo;
    TextField quantidade;
    TextField observacao;
    com.vaadin.flow.component.checkbox.Checkbox ativo;

    public ItemFormView(ItemFormViewModel viewModel) {
      super(viewModel, null);
    }

    @Override
    public void createLayout() {
      nome = new TextField("nome");
      codigo = new TextField("codigo");
      quantidade = new TextField("quantidade");
      observacao = new TextField("observacao");
      ativo = new com.vaadin.flow.component.checkbox.Checkbox("ativo");
      add(nome, 1);
      add(codigo, 1);
      add(quantidade, 1);
      add(observacao, 1);
      add(ativo, 1);
      bind("nome", nome);
      bind("codigo", codigo);
      bindInteger("quantidade", quantidade);
      bind("observacao", observacao);
      bind("ativo", ativo);
    }

    @Override
    public I18NProvider getI18NProvider() {
      return TRANSLATOR;
    }
  }
}
