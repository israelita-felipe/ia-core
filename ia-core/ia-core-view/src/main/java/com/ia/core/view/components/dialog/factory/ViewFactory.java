package com.ia.core.view.components.dialog.factory;

import com.ia.core.view.components.dialog.confirm.ConfirmDialogViewFactory;
import com.ia.core.view.components.dialog.exception.ExceptionDialogViewFactory;
import com.ia.core.view.components.dialog.frame.FrameDialogViewFactory;
import com.ia.core.view.components.dialog.information.InformationDialogViewFactory;
import com.ia.core.view.help.dialog.HelpDialogViewFactory;
import com.ia.core.view.utils.ReportUtils;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Fábrica genérica que encapsula todas as Dialog Factories do sistema.
 * <p>
 * Fornece um único ponto de injeção para todas as factories de diálogo,
 * evitando a necessidade de injetar múltiplas dependências separadamente.
 * Cada método delega para a factory correspondente.
 * <p>
 * Null safety (BUG-004 / TC-CDU085-012): as dependências obrigatórias são
 * validadas no construtor via {@link Objects#requireNonNull(Object, String)} e
 * {@link #help()} nunca retorna {@code null}, usando um fallback no-op quando
 * a fábrica de ajuda não é injetada.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class ViewFactory {

    /**
     * Fallback no-op para a fábrica de ajuda, garantindo que {@link #help()}
     * nunca retorne {@code null} (BUG-004 / TC-CDU085-012).
     */
    private static final HelpDialogViewFactory NO_OP_HELP_FACTORY = new HelpDialogViewFactory() {
        @Override
        public void show(String title, String htmlContent) {
            // fallback no-op: evita NullPointerException quando a ajuda não está disponível
        }
    };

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
     * @param helpDialogViewFactory        fábrica de diálogos de ajuda (fallback no-op se nulo)
     * @param reportUtils                  utilitário de relatório
     * @throws NullPointerException se alguma dependência obrigatória for nula
     */
    public ViewFactory(InformationDialogViewFactory informationDialogViewFactory,
                       FrameDialogViewFactory frameDialogViewFactory,
                       ExceptionDialogViewFactory exceptionDialogViewFactory,
                       ConfirmDialogViewFactory confirmDialogViewFactory,
                       HelpDialogViewFactory helpDialogViewFactory,
                       ReportUtils reportUtils) {
        this.informationDialogViewFactory = Objects.requireNonNull(
            informationDialogViewFactory, "informationDialogViewFactory não pode ser nulo");
        this.frameDialogViewFactory = Objects.requireNonNull(
            frameDialogViewFactory, "frameDialogViewFactory não pode ser nulo");
        this.exceptionDialogViewFactory = Objects.requireNonNull(
            exceptionDialogViewFactory, "exceptionDialogViewFactory não pode ser nulo");
        this.confirmDialogViewFactory = Objects.requireNonNull(
            confirmDialogViewFactory, "confirmDialogViewFactory não pode ser nulo");
        this.helpDialogViewFactory = helpDialogViewFactory != null
            ? helpDialogViewFactory : NO_OP_HELP_FACTORY;
        this.reportUtils = Objects.requireNonNull(
            reportUtils, "reportUtils não pode ser nulo");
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
