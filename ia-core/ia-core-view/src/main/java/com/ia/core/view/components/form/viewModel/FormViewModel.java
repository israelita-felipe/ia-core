package com.ia.core.view.components.form.viewModel;

import com.ia.core.service.dto.properties.HasPropertyChangeSupport;
import lombok.Getter;
import java.beans.PropertyChangeSupport;
import java.io.Serializable;

/**
 * Implementação padrão de um view model para formulário.
 *
 * @author Israel Araújo
 * @param <T> Tipo do dado do formulário
 */
public abstract class FormViewModel<T extends Serializable>
  implements IFormViewModel<T>, HasPropertyChangeSupport {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FormViewModel.class);


  /** Indicativo de somente leitura */
  private boolean readOnly;
  /** Modelo do viewModel */
  private T model;
  /** Suporte a mudança de propriedade */
  private final PropertyChangeSupport propertyChangeSupport = new PropertyChangeSupport(this);
  private FormViewModelConfig<T> config;

  /** Constantes de campos */
  public static final String CAMPO_MODEL = "model";
  public static final String CAMPO_READ_ONLY = "readOnly";

  /**
   * @param readOnly Indicativo de somente leitura
   */
  public FormViewModel(FormViewModelConfig<T> config) {
    this.readOnly = config.isReadOnly();
    this.config = config;
  }

  public boolean isReadOnly() {
    return readOnly;
  }

  public T getModel() {
    return model;
  }

  public FormViewModelConfig<T> getConfig() {
    return config;
  }

  @Override
  public PropertyChangeSupport getPropertyChangeSupport() {
    return propertyChangeSupport;
  }

  @Override
  public void setModel(T model) {
    T oldModel = this.model;
    // O estado é atualizado antes do evento: listeners (ex.: refreshFields do
    // FormView) releem o modelo atual e devem enxergar o novo valor.
    this.model = model;
    firePropertyChange(CAMPO_MODEL, oldModel, model);
  }

  /**
   * @param readOnly atualiza {@link #readOnly}.
   */
  @Override
  public void setReadOnly(boolean readOnly) {
    boolean oldReadOnly = this.readOnly;
    this.readOnly = readOnly;
    firePropertyChange(CAMPO_READ_ONLY, oldReadOnly, readOnly);
  }
}
