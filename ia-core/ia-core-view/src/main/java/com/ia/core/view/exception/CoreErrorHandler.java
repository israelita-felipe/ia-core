package com.ia.core.view.exception;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.ErrorEvent;
import com.vaadin.flow.server.ErrorHandler;
/**
 * Classe que representa o manipulador de core error.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a CoreErrorHandler
 * dentro do sistema.
 *
 * @since 1.0
 */
public abstract class CoreErrorHandler
  implements ErrorHandler {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CoreErrorHandler.class);

  /** Serial UID */

private static final long serialVersionUID = 3665080427109738331L;

  @Override
  public void error(ErrorEvent event) {
    try {
      handleError(UI.getCurrent(), event.getThrowable());
    } catch (Throwable e) {
      log.error(e.getLocalizedMessage(), e);
    }
  }

  /**
   * Método abstrato para tratamento de erros customizado.
   *
   * @param ui        Componente UI onde ocorreu o erro
   * @param exception Exceção thrown
   * @throws Throwable erro tratado
   */
  public abstract void handleError(UI ui, Throwable exception)
    throws Throwable;

}
