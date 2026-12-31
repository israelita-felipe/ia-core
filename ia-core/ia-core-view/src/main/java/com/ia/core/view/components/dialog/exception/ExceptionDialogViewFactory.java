package com.ia.core.view.components.dialog.exception;

import com.ia.core.model.exception.DomainException;
import com.ia.core.service.exception.ServiceException;
import com.ia.core.service.translator.CoreApplicationTranslator;
import com.ia.core.view.components.dialog.DialogHeaderBar;
import com.ia.core.view.components.properties.HasTranslator;
import com.ia.core.view.components.properties.HasViewVariants;
import com.ia.core.view.components.properties.ViewVariant;
import com.ia.core.view.theme.DesignSystemApplier;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.server.VaadinService;
import org.springframework.stereotype.Component;
import lombok.NoArgsConstructor;

/**
 * Fábrica para diálogos de exceção com detalhes expansíveis.
 *
 * <p>Este diálogo exibe:
 * <ul>
 *   <li>Título "Erro" no cabeçalho nativo do diálogo</li>
 *   <li>Mensagem curta no corpo do diálogo</li>
 *   <li>Lista de erros quando a exceção contém múltiplas mensagens</li>
 *   <li>Seção colapsável de detalhes técnicos (código do erro, correlation ID, tipo da exceção, stack trace)</li>
 *   <li>Botão OK com estilo de erro (vermelho)</li>
 * </ul>
 *
 * @author Israel Araújo
 */
@Component
@NoArgsConstructor
public class ExceptionDialogViewFactory
    implements HasTranslator, HasViewVariants {

    /**
     * Exibe o diálogo de exceção.
     *
     * <p>Extrai código de erro e mensagem da exceção, exibindo-os
     * em um diálogo com detalhes colapsíveis se disponíveis.
     *
     * @param throwable exceção a ser exibida
     */
    public void show(Throwable throwable) {
        showDialog(throwable);
    }

    /**
     * Exibe o diálogo de exceção com mensagem personalizada.
     *
     * @param throwable exceção original
     * @param message   mensagem personalizada a ser exibida
     */
    public void show(Throwable throwable, String message) {
        showDialog(throwable, message);
    }

    /**
     * Exibe o diálogo de exceção com mensagem e detalhes personalizados.
     *
     * @param throwable exceção original
     * @param message   mensagem curta a ser exibida
     * @param details   detalhes completos a serem exibidos no accordion
     */
    public void show(Throwable throwable, String message, String details) {
        showDialog(throwable, message, details);
    }

    /**
     * Cria e exibe o diálogo de exceção.
     *
     * @param throwable exceção a ser exibida
     */
    private void showDialog(Throwable throwable) {
        String errorCode = extractErrorCode(throwable);
        String correlationId = extractCorrelationId(throwable);
        String message = extractMessage(throwable);
        String details = extractDetails(throwable);
        String translatedExceptionType = getTranslatedExceptionType(throwable);

        showDialogInternal(errorCode, correlationId, message, details, translatedExceptionType);
    }

    /**
     * Cria e exibe o diálogo de exceção com mensagem personalizada.
     *
     * @param throwable exceção original
     * @param message   mensagem personalizada a ser exibida
     */
    private void showDialog(Throwable throwable, String message) {
        String errorCode = extractErrorCode(throwable);
        String correlationId = extractCorrelationId(throwable);
        String details = extractDetails(throwable);
        String translatedExceptionType = getTranslatedExceptionType(throwable);

        showDialogInternal(errorCode, correlationId, message, details.isEmpty() ? message : details, translatedExceptionType);
    }

    /**
     * Cria e exibe o diálogo de exceção com mensagem e detalhes personalizados.
     *
     * @param throwable exceção original
     * @param message   mensagem curta
     * @param details   detalhes completos
     */
    private void showDialog(Throwable throwable, String message, String details) {
        String errorCode = extractErrorCode(throwable);
        String correlationId = extractCorrelationId(throwable);
        String translatedExceptionType = getTranslatedExceptionType(throwable);

        showDialogInternal(errorCode, correlationId, message, details, translatedExceptionType);
    }

    /**
     * Exibe o diálogo com os parâmetros informados.
     *
     * @param errorCode           código de erro a ser exibido
     * @param correlationId       correlation ID / trace-ID para rastreamento
     * @param message             mensagem curta a ser exibida
     * @param details             detalhes a serem exibidos no accordion
     * @param translatedExceptionType tipo de exceção traduzido
     */
    private void showDialogInternal(String errorCode, String correlationId, String message, String details, String translatedExceptionType) {
        Dialog dialog = new Dialog();
        dialog.addClassName("dialog-size-m");
        DesignSystemApplier.applyToPage(dialog);
        dialog.setCloseOnEsc(true);

        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setSpacing(false);
        layout.setWidthFull();

        dialog.setHeaderTitle($(CoreApplicationTranslator.TITLE.ERROR));
        DialogHeaderBar.addTo(dialog);

        Div contentDiv = new Div();
        contentDiv.addClassName("error-dialog-content");

        if (message != null && !message.isEmpty()) {
            Div messageDiv = new Div();
            messageDiv.add(new Span(message));
            messageDiv.addClassName("error-dialog-message");
            contentDiv.add(messageDiv);
        }

        if (details != null && !details.isEmpty()) {
            Div detailsContent = new Div();
            detailsContent.addClassName("error-details-content");

            // Adiciona o cabeçalho do erro (código + correlation ID) nos detalhes
            String errorHeader = formatErrorHeader(errorCode, correlationId);
            if (!errorHeader.isEmpty()) {
                Div headerDiv = new Div();
                headerDiv.addClassName("error-dialog-header");
                headerDiv.add(new Span(errorHeader));
                detailsContent.add(headerDiv);
            }

            // Adiciona o tipo de exceção traduzido
            if (translatedExceptionType != null && !translatedExceptionType.isEmpty()) {
                Div typeDiv = new Div();
                typeDiv.add(new Span($(CoreApplicationTranslator.EXCEPTION.TYPE, translatedExceptionType)));
                typeDiv.addClassName("error-dialog-type");
                detailsContent.add(typeDiv);
            }

            if (details != null && !details.isEmpty()) {
                detailsContent.add(new Span(details));
            }

            Details detailsComponent = new Details($(CoreApplicationTranslator.LABEL.DETALHAR), detailsContent);
            detailsComponent.setOpened(false);

            contentDiv.add(detailsComponent);
        }

        Button closeButton = new Button($(CoreApplicationTranslator.ACTION.OK),
            click -> dialog.close());
        applyViewVariant(closeButton, ViewVariant.ERROR);

        dialog.getFooter().add(closeButton);
        dialog.add(contentDiv);
        dialog.open();
    }

    /**
     * Extrai o código de erro da exceção.
     *
     * @param throwable exceção
     * @return código de erro ou string vazia
     */
    private String extractErrorCode(Throwable throwable) {
        if (throwable instanceof DomainException domainException) {
            String errorCode = domainException.getErrorCode();
            if (errorCode != null && !errorCode.isEmpty()) {
                return errorCode;
            }
        }
        return "";
    }

    /**
     * Extrai o correlation ID da exceção.
     *
     * <p>O FeignErrorDecoder anexa o correlation ID como exceção suprimida
     * com a mensagem "correlationId:VALUE".
     *
     * @param throwable exceção
     * @return correlation ID ou string vazia
     */
    private String extractCorrelationId(Throwable throwable) {
        if (throwable == null) {
            return "";
        }

        for (Throwable suppressed : throwable.getSuppressed()) {
            if (suppressed != null && suppressed.getMessage() != null) {
                String message = suppressed.getMessage();
                if (message.startsWith("correlationId:")) {
                    return message.substring("correlationId:".length());
                }
            }
        }

        return "";
    }

    /**
     * Extrai a mensagem curta da exceção.
     *
     * <p>Para {@link ServiceException}, converte as múltiplas mensagens
     * em uma lista numerada para facilitar a leitura.
     *
     * @param throwable exceção
     * @return mensagem formatada da exceção
     */
    private String extractMessage(Throwable throwable) {
        if (throwable == null) {
            return "";
        }

        Throwable current = unwrapCompletionException(throwable);
        if (current instanceof ServiceException serviceException) {
            return formatServiceExceptionMessage(serviceException);
        }

        if (current.getMessage() != null && !current.getMessage().isEmpty()) {
            return current.getMessage();
        }
        if (current.getLocalizedMessage() != null && !current.getLocalizedMessage().isEmpty()) {
            return current.getLocalizedMessage();
        }
        return throwable.getClass().getSimpleName();
    }

    /**
     * Formata a mensagem de {@link ServiceException} como texto simples.
     *
     * <p>Cada erro de validação é exibido em linha separada, sem tags HTML,
     * para que o componente {@link Span} do Vaadin renderize o texto de forma
     * legível para o usuário final (BUG-001 / TC-CDU085-009).
     *
     * @param serviceException exceção de serviço
     * @return mensagem formatada como texto simples, um erro por linha
     */
    private String formatServiceExceptionMessage(ServiceException serviceException) {
        StringBuilder sb = new StringBuilder();

        boolean primeiro = true;
        for (String error : serviceException.getErrors().toArray(String[]::new)) {
            if (error != null && !error.isBlank()) {
                if (!primeiro) {
                    sb.append("\n");
                }
                sb.append("• ").append(error.trim());
                primeiro = false;
            }
        }

        return sb.toString();
    }

    /**
     * Formata o cabeçalho de erro com codigo de erro e correlation ID.
     *
     * <p>Exibe o {@code errorCode} e o {@code correlationId} de forma visível
     * no diálogo de exceção, para que o usuário tenha informações suficientes
     * para print de tela e investigação de suporte (BUG-002 / TC-CDU085-010).
     *
     * @param errorCode      código de erro da exceção
     * @param correlationId  correlation ID / trace-ID para rastreamento
     * @return texto formatado do cabeçalho de erro, ou string vazia se nenhum
     */
    private String formatErrorHeader(String errorCode, String correlationId) {
        StringBuilder sb = new StringBuilder();

        if (errorCode != null && !errorCode.isBlank()) {
            sb.append(translateOrValue(CoreApplicationTranslator.EXCEPTION.ERROR_CODE, errorCode));
        }
        if (correlationId != null && !correlationId.isBlank()) {
            if (sb.length() > 0) {
                sb.append("\n");
            }
            sb.append(translateOrValue(CoreApplicationTranslator.EXCEPTION.TRACE_ID, correlationId));
        }

        return sb.toString();
    }

    /**
     * Traduz a chave com o valor informado.
     *
     * <p>Sem um {@link VaadinService} ativo (por exemplo, em testes unitários
     * headless) não há {@code I18NProvider}; nesse caso retorna o valor bruto.
     *
     * @param key   chave de tradução
     * @param value valor a ser formatado na tradução
     * @return tradução formatada ou o valor bruto quando não há contexto Vaadin
     */
    private String translateOrValue(String key, String value) {
        if (VaadinService.getCurrent() == null) {
            return value;
        }
        return $(key, value);
    }

    /**
     * Extrai os detalhes completos da exceção.
     *
     * <p>Não repete a mensagem do corpo. Inclui apenas informações técnicas:
     * <ul>
     *   <li>Correlation ID para suporte (se disponível)</li>
     *   <li>Stack trace resumida</li>
     *   <li>Causas encadeadas</li>
     * </ul>
     *
     * @param throwable exceção
     * @return detalhes formatados
     */
    private String extractDetails(Throwable throwable) {
        if (throwable == null) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        Throwable current = unwrapCompletionException(throwable);

        // Correlation ID para suporte
        String correlationId = extractCorrelationId(throwable);
        if (!correlationId.isEmpty()) {
            sb.append("Correlation ID: ").append(correlationId).append("\n\n");
        }

        return sb.toString();
    }

    /**
     * Traduz o nome da classe da exceção para um termo amigável.
     *
     * @param throwable exceção
     * @return tipo de exceção traduzido ou nome da classe se não houver tradução
     */
    private String getTranslatedExceptionType(Throwable throwable) {
        if (throwable == null) {
            return "";
        }

        Throwable current = unwrapCompletionException(throwable);
        String className = current.getClass().getName();

        // Mapeamento de exceções conhecidas para nomes amigáveis
        return switch (className) {
            case "com.ia.core.view.exception.ValidationException" -> $(CoreApplicationTranslator.EXCEPTION.VALIDATION);
            case "com.ia.core.service.exception.ServiceException" -> $(CoreApplicationTranslator.EXCEPTION.SERVICE);
            case "com.ia.core.model.exception.DomainException" -> $(CoreApplicationTranslator.EXCEPTION.BUSINESS);
            case "com.ia.core.view.exception.BusinessException" -> $(CoreApplicationTranslator.EXCEPTION.BUSINESS);
            case "java.lang.IllegalArgumentException" -> $(CoreApplicationTranslator.EXCEPTION.ILLEGAL_ARGUMENT);
            case "java.lang.IllegalStateException" -> $(CoreApplicationTranslator.EXCEPTION.ILLEGAL_STATE);
            case "java.lang.NullPointerException" -> $(CoreApplicationTranslator.EXCEPTION.NULL_POINTER);
            default -> className.substring(className.lastIndexOf('.') + 1);
        };
    }

    /**
     * Unwraps CompletionException to get the actual cause.
     *
     * <p>CompletionException.getLocalizedMessage() already includes the cause's message,
     * so we need to skip it to prevent duplicate messages in error dialogs.
     *
     * @param throwable exceção a ser desembrulhada
     * @return exceção desembrulhada
     */
    private Throwable unwrapCompletionException(Throwable throwable) {
        if (throwable instanceof java.util.concurrent.CompletionException) {
            Throwable cause = throwable.getCause();
            if (cause != null) {
                return cause;
            }
        }
        return throwable;
    }
}
