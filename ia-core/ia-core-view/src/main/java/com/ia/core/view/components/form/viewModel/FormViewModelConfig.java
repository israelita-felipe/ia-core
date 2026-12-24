package com.ia.core.view.components.form.viewModel;

import com.ia.core.view.properties.AutoCastable;

import java.io.Serializable;

/**
 * Configuração base para FormViewModel.
 *
 * @author Israel Araújo
 */
public class FormViewModelConfig<T extends Serializable>
  implements AutoCastable {

  private final boolean readOnly;

  public FormViewModelConfig() {
    this.readOnly = false;
  }

  public FormViewModelConfig(boolean readOnly) {
    this.readOnly = readOnly;
  }

  /**
   * Cria uma configuração padrão.
   *
   * @param readOnly Indicativo de somente leitura
   * @return Nova instância de FormViewModelConfig
   */
  public static <T extends Serializable> FormViewModelConfig<T> of(boolean readOnly) {
    return new FormViewModelConfig<>(readOnly);
  }

  public boolean isReadOnly() {
    return readOnly;
  }
}
