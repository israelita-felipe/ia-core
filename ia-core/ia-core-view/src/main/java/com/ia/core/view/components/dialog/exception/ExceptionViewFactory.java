package com.ia.core.view.components.dialog.exception;

import com.vaadin.flow.server.ErrorEvent;
import com.vaadin.flow.server.VaadinSession;
/**
 * Fábrica para visualização de exceções.
 * <p>
 * Delega para {@link ExceptionDialogViewFactory} que possui a implementação
 * completa com código de erro e detalhes colapsíveis.
 *
 * @author Israel Araújo
 */
public class ExceptionViewFactory {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ExceptionViewFactory.class);
    private final ExceptionDialogViewFactory exceptionDialogViewFactory;

    /**
     * Construtor com injeção de fábrica de diálogo de exceção.
     *
     * @param exceptionDialogViewFactory fábrica de diálogo de exceção
     */
    public ExceptionViewFactory(ExceptionDialogViewFactory exceptionDialogViewFactory) {
        this.exceptionDialogViewFactory = exceptionDialogViewFactory;
    }

    /**
     * Manipula a exceção delegando para o error handler do Vaadin.
     *
     * @param erro exceção a ser manipulada
     */
    public static void handle(Throwable erro) {
        log.error("Erro ao mostrar exceção", erro);
        VaadinSession.getCurrent().getErrorHandler()
            .error(new ErrorEvent(erro));
    }

    /**
     * Exibe o diálogo de exceção usando {@link ExceptionDialogViewFactory}.
     *
     * @param erro exceção a ser exibida no diálogo
     */
    public void show(Throwable erro) {
        exceptionDialogViewFactory.show(erro);
    }
}
