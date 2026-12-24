package com.ia.core.view.components.form;

import com.ia.core.view.components.IView;
import com.ia.core.view.components.form.viewModel.IFormViewModel;
import com.ia.core.view.components.properties.HasBinder;
import com.ia.core.view.components.properties.HasCheckBoxCreator;
import com.ia.core.view.components.properties.HasComboBoxCreator;
import com.ia.core.view.components.properties.HasDateTimeCreator;
import com.ia.core.view.components.properties.HasId;
import com.ia.core.view.components.properties.HasPasswordCreator;
import com.ia.core.view.components.properties.HasTextAreaCreator;
import com.ia.core.view.components.properties.HasTextFieldCreator;
import com.ia.core.view.components.properties.HasUploaderCreator;
import com.ia.core.view.properties.AutoCastable;
import com.ia.core.view.properties.HasTabSheetCreator;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasComponents;
import com.vaadin.flow.component.Unit;
import com.vaadin.flow.component.formlayout.FormLayout.ResponsiveStep;

import java.io.Serializable;

/**
 * Contrato que define o comportamento de um formulário
 *
 * @author Israel Araújo
 * @param <T> Tipo do objeto do formulário
 */
public interface IFormView<T extends Serializable>
  extends AutoCastable, HasComponents, HasDateTimeCreator,
  HasComboBoxCreator, HasTextFieldCreator, HasTextAreaCreator,
  HasCheckBoxCreator, HasId, HasPasswordCreator, HasUploaderCreator,
  HasTabSheetCreator, HasBinder<IFormViewModel<T>>, IView<T> {

  /**
   * Enum que representa os tamanhos de tela.
   * <p>
   * Os valores são os breakpoints canônicos do Lumo/Vaadin e a fonte única de
   * breakpoints da camada view: {@code XSM} é o passo base (abaixo de 640px),
   * {@code SM} 640px, {@code MD} 768px, {@code LG} 1024px e {@code XLG}
   * 1440px. A documentação em {@code docs/design-system/} referencia este enum
   * em vez de repetir valores próprios.
   */
  public static enum ScreenSize {
    /** Extra pequeno - passo base, abaixo de 640px */
    XSM(0, Unit.PIXELS),
    /** Pequeno - a partir de 640px */
    SM(640, Unit.PIXELS),
    /** Médio - a partir de 768px */
    MD(768, Unit.PIXELS),
    /** Largo - a partir de 1024px */
    LG(1024, Unit.PIXELS),
    /** Extra largo - a partir de 1440px */
    XLG(1440, Unit.PIXELS);

    /** Largura */
    private final int width;
    /** Unidade de menida */
    private final Unit unit;

    /**
     * @param width largura
     * @param unit  unidade de menida
     */
    private ScreenSize(int width, Unit unit) {
      this.width = width;
      this.unit = unit;
    }

    /**
     * @return largura em pixels do breakpoint. O passo base ({@code XSM}) é
     *         zero, pois vale de 0px até o próximo breakpoint.
     */
    public int getWidth() {
      return width;
    }

    /**
     * @return String contendo {width}{unit}. Onde {width} é a largura, e {unit}
     *         é a unidade de medida do tamanho.
     */
    public String getWidthValue() {
      return String.format("%s%s", width, unit.getSymbol());
    }
  }

  @Override
  default IFormViewModel<T> getViewModel() {
    return getBinder().getBean();
  }

  /**
   * @return Número máximo de colunas
   */
  default int maxColumnSize() {
    return 12;
  }

  /**
   * Atualiza os campos
   */
  default void refreshFields() {
    getBinder().refreshFields();
  }

  /**
   * Atualiza o campo
   *
   * @param property propriedade a ser atualizada
   */
  default void refreshField(String property) {
    getBinder().getBinding(parseProperty(property)).ifPresent(binding -> {
      binding.read(getViewModel());
    });
  }

  /**
   * Atribui a visibilidade de forma segura
   *
   * @param component {@link Component}, pode ser <code>null</code>
   * @param visible   indicativo de visibilidade
   */
  default void setVisible(Component component, boolean visible) {
    if (component != null) {
      component.setVisible(visible);
    }
  }

  /**
   * Cria uma {@link ResponsiveStep}
   *
   * @param size {@link ScreenSize}
   * @param qtd  quantidade de colunas
   * @return {@link ResponsiveStep}
   */
  default ResponsiveStep step(ScreenSize size, int qtd) {
    return new ResponsiveStep(size.getWidthValue(), qtd);
  }

}
