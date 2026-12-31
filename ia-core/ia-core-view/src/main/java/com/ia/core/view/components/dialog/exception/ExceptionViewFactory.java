package com.ia.core.view.components.dialog.exception;

import com.vaadin.flow.server.ErrorEvent;
import com.vaadin.flow.server.VaadinSession;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
/**
 * Fábrica para visualização de exceções.
 * <p>
 * Delega para {@link ExceptionDialogViewFactory} que possui a implementação
 * completa com código de erro e detalhes colapsíveis.
 *
 * @author Israel Araújo
 */
@Slf4j
@RequiredArgsConstructor
public class ExceptionViewFactory {
    private final ExceptionDialogViewFactory exceptionDialogViewFactory;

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
