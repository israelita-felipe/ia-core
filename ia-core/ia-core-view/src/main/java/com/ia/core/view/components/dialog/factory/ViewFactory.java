package com.ia.core.view.components.dialog.factory;

import com.ia.core.view.components.dialog.confirm.ConfirmDialogViewFactory;
import com.ia.core.view.components.dialog.exception.ExceptionDialogViewFactory;
import com.ia.core.view.components.dialog.frame.FrameDialogViewFactory;
import com.ia.core.view.components.dialog.information.InformationDialogViewFactory;
import com.ia.core.view.help.dialog.HelpDialogViewFactory;
import com.ia.core.view.utils.ReportUtils;
import org.springframework.stereotype.Component;

/**
 * Fábrica genérica que encapsula todas as Dialog Factories do sistema.
 * <p>
 * Fornece um único ponto de injeção para todas as factories de diálogo,
 * evitando a necessidade de injetar múltiplas dependências separadamente.
 * Cada método delega para a factory correspondente.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class ViewFactory {

    private final InformationDialogViewFactory informationDialogViewFactory;
    private final FrameDialogViewFactory frameDialogViewFactory;
    private final ExceptionDialogViewFactory exceptionDialogViewFactory;
    private final ConfirmDialogViewFactory confirmDialogViewFactory;
    private final HelpDialogViewFactory helpDialogViewFactory;
    private final ReportUtils reportUtils;

    /**
     * Cria uma nova ViewFactory com todas as dialog factories injetadas.
     *
     * @param informationDialogViewFactory fábrica de diálogos de informação
     * @param frameDialogViewFactory       fábrica de diálogos de frame
     * @param exceptionDialogViewFactory   fábrica de diálogos de exceção
     * @param confirmDialogViewFactory     fábrica de diálogos de confirmação
     * @param helpDialogViewFactory        fábrica de diálogos de ajuda
     * @param reportUtils                  utilitário de relatório
     */
    public ViewFactory(InformationDialogViewFactory informationDialogViewFactory,
                       FrameDialogViewFactory frameDialogViewFactory,
                       ExceptionDialogViewFactory exceptionDialogViewFactory,
                       ConfirmDialogViewFactory confirmDialogViewFactory,
                       HelpDialogViewFactory helpDialogViewFactory,
                       ReportUtils reportUtils) {
        this.informationDialogViewFactory = informationDialogViewFactory;
        this.frameDialogViewFactory = frameDialogViewFactory;
        this.exceptionDialogViewFactory = exceptionDialogViewFactory;
        this.confirmDialogViewFactory = confirmDialogViewFactory;
        this.helpDialogViewFactory = helpDialogViewFactory;
        this.reportUtils = reportUtils;
    }

    /**
     * Retorna a fábrica de diálogos de informação.
     *
     * @return InformationDialogViewFactory
     */
    public InformationDialogViewFactory information() {
        return informationDialogViewFactory;
    }

    /**
     * Retorna a fábrica de diálogos de frame.
     *
     * @return FrameDialogViewFactory
     */
    public FrameDialogViewFactory frame() {
        return frameDialogViewFactory;
    }

    /**
     * Retorna a fábrica de diálogos de exceção.
     *
     * @return ExceptionDialogViewFactory
     */
    public ExceptionDialogViewFactory exception() {
        return exceptionDialogViewFactory;
    }

    /**
     * Retorna a fábrica de diálogos de confirmação.
     *
     * @return ConfirmDialogViewFactory
     */
    public ConfirmDialogViewFactory confirm() {
        return confirmDialogViewFactory;
    }

    /**
     * Retorna a fábrica de diálogos de ajuda.
     *
     * @return HelpDialogViewFactory
     */
    public HelpDialogViewFactory help() {
        return helpDialogViewFactory;
    }

    /**
     * Retorna o utilitário de relatório.
     *
     * @return ReportUtils
     */
    public ReportUtils reportUtils() {
        return reportUtils;
    }
}
